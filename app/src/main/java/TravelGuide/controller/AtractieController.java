
package TravelGuide.controller;

import TravelGuide.entity.Atractie;
import TravelGuide.dto.RutaTransportDTO;
import TravelGuide.service.AtractieService;
import TravelGuide.service.OrasService;
import TravelGuide.service.RecenzieService;
import TravelGuide.service.GeocodingService;
import TravelGuide.service.SugestieCalatorService;
import TravelGuide.service.TransportPublicService;
import TravelGuide.service.FavoritService;
import TravelGuide.service.FotografieRecenzieService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/atractii")
public class AtractieController {

    private final AtractieService atractieService;
    private final OrasService orasService;
    private final RecenzieService recenzieService;
    private final GeocodingService geocodingService;
    private final SugestieCalatorService sugestieCalatorService;
    private final TransportPublicService transportPublicService;
    private final FavoritService favoritService;
    private final FotografieRecenzieService fotografieRecenzieService;

    public AtractieController(
            AtractieService atractieService,
            OrasService orasService,
            RecenzieService recenzieService,
            GeocodingService geocodingService,
            SugestieCalatorService sugestieCalatorService,
            TransportPublicService transportPublicService,
            FavoritService favoritService,
            FotografieRecenzieService fotografieRecenzieService) {

        this.atractieService = atractieService;
        this.orasService = orasService;
        this.recenzieService = recenzieService;
        this.geocodingService = geocodingService;
        this.sugestieCalatorService = sugestieCalatorService;
        this.transportPublicService = transportPublicService;
        this.favoritService = favoritService;
        this.fotografieRecenzieService = fotografieRecenzieService;
    }

    // AFIȘARE ATRACȚII
    @GetMapping
    public String getAllAtractii(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer oras,
            Model model) {

        var rezultate = (q != null && !q.isBlank())
                ? atractieService.searchAtractiiByName(q.trim())
                : (oras != null
                ? atractieService.getAtractiiByOras(oras)
                : atractieService.getAllAtractii());

        model.addAttribute("atractii", rezultate);
        model.addAttribute("orase", orasService.getAllOrase());
        model.addAttribute("q", q);
        model.addAttribute("orasSelectat", oras);

        return "atractii/list";
    }

    // DETALII ATRACȚIE + RECENZII + SUGESTII + FAVORITE + GALERIE FOTO
    @GetMapping("/detalii/{id}")
    public String detalii(
            @PathVariable Integer id,
            Model model,
            Authentication authentication) {

        Atractie atractie = atractieService.getAtractieById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Atracție inexistentă: " + id));

        model.addAttribute("atractie", atractie);

        // RECENZII
        var recenzii = recenzieService.getRecenziiByAtractie(id);

        double ratingMediu = recenzii.stream()
                .filter(r -> r.getNota() != null)
                .mapToInt(r -> r.getNota())
                .average()
                .orElse(0.0);

        model.addAttribute("recenzii", recenzii);
        model.addAttribute("ratingMediu", ratingMediu);
        model.addAttribute("numarRecenzii", recenzii.size());

        // GALERIE FOTOGRAFII DIN RECENZII
        model.addAttribute(
                "fotografiiAtractie",
                fotografieRecenzieService.getFotografiiAtractie(id)
        );

        // SUGESTII ȘI AVERTIZĂRI
        model.addAttribute(
                "sugestii",
                sugestieCalatorService.getSugestiiByAtractie(id)
        );

        // AUTENTIFICARE
        boolean autentificat =
                authentication != null
                        && authentication.isAuthenticated()
                        && !"anonymousUser".equals(authentication.getName());

        model.addAttribute("esteAutentificat", autentificat);

        // VERIFICARE FAVORITE
        if (autentificat) {

            model.addAttribute(
                    "esteFavorit",
                    favoritService.esteFavorit(
                            authentication.getName(),
                            id
                    )
            );

            model.addAttribute(
                    "emailAutentificat",
                    authentication.getName()
            );

            boolean administrator = authentication.getAuthorities()
                    .stream()
                    .anyMatch(a ->
                            a.getAuthority().equals("ROLE_ADMIN"));

            model.addAttribute("esteAdministrator", administrator);

        } else {

            model.addAttribute("esteFavorit", false);
            model.addAttribute("esteAdministrator", false);
        }

        return "atractii/detalii";
    }

    // RUTE CU TRANSPORTUL PUBLIC
    @GetMapping("/detalii/{id}/transport-public")
    @ResponseBody
    public ResponseEntity<?> cautaRuteTransportPublic(
            @PathVariable Integer id,
            @RequestParam Double lat,
            @RequestParam Double lon) {

        try {

            Atractie atractie = atractieService.getAtractieById(id)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Atracția nu există."));

            if (atractie.getLatitudine() == null
                    || atractie.getLongitudine() == null) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "eroare",
                                "Atracția nu are coordonate GPS."
                        ));
            }

            if (!Double.isFinite(lat)
                    || !Double.isFinite(lon)
                    || lat < -90 || lat > 90
                    || lon < -180 || lon > 180) {

                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "eroare",
                                "Coordonatele de plecare sunt invalide."
                        ));
            }

            List<RutaTransportDTO> rute =
                    transportPublicService.cautaRute(
                            lat,
                            lon,
                            atractie.getLatitudine(),
                            atractie.getLongitudine()
                    );

            if (rute.isEmpty()) {
                return ResponseEntity.ok(Map.of(
                        "mesaj",
                        "Nu au fost găsite rute de transport public pentru această călătorie.",
                        "rute",
                        List.of()
                ));
            }

            return ResponseEntity.ok(Map.of("rute", rute));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("eroare", e.getMessage()));

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                            "eroare",
                            "Serviciul de transport public nu este momentan disponibil."
                    ));
        }
    }

    // ADAUGARE ATRACȚIE
    @GetMapping("/nou")
    public String showAddForm(Model model) {

        model.addAttribute("atractie", new Atractie());
        model.addAttribute("orase", orasService.getAllOrase());

        return "atractii/form";
    }

    // SALVARE ATRACȚIE
    @PostMapping("/salveaza")
    public String saveAtractie(
            @ModelAttribute Atractie atractie,
            Model model) {

        boolean locatieGasita =
                geocodingService.completeCoordinates(atractie);

        if (!locatieGasita) {

            model.addAttribute("atractie", atractie);
            model.addAttribute("orase", orasService.getAllOrase());

            model.addAttribute(
                    "eroareLocatie",
                    "Adresa nu a putut fi identificată. " +
                            "Verifică strada, numărul și orașul."
            );

            return "atractii/form";
        }

        atractieService.saveAtractie(atractie);

        return "redirect:/atractii";
    }

    // EDITARE ATRACȚIE
    @GetMapping("/editeaza/{id}")
    public String showEditForm(
            @PathVariable Integer id,
            Model model) {

        Atractie atractie = atractieService.getAtractieById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Atracție invalidă: " + id));

        model.addAttribute("atractie", atractie);
        model.addAttribute("orase", orasService.getAllOrase());

        return "atractii/form";
    }

    // ȘTERGERE ATRACȚIE
    @GetMapping("/sterge/{id}")
    public String deleteAtractie(@PathVariable Integer id) {

        atractieService.deleteAtractie(id);

        return "redirect:/atractii";
    }

    // PUBLICARE SUGESTIE SAU AVERTIZARE
    @PostMapping("/detalii/{id}/sugestii")
    public String adaugaSugestie(
            @PathVariable Integer id,
            @RequestParam String tip,
            @RequestParam String titlu,
            @RequestParam String continut,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            sugestieCalatorService.adaugaSugestie(
                    id,
                    authentication.getName(),
                    tip,
                    titlu,
                    continut
            );

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Mesajul tău a fost publicat cu succes!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    e.getMessage()
            );
        }

        return "redirect:/atractii/detalii/" + id + "#sugestii";
    }

    // ȘTERGERE SUGESTIE SAU AVERTIZARE
    @PostMapping("/sugestii/sterge")
    public String stergeSugestie(
            @RequestParam Integer idSugestie,
            @RequestParam Integer idAtractie,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        boolean administrator = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        try {

            sugestieCalatorService.stergeSugestie(
                    idSugestie,
                    authentication.getName(),
                    administrator
            );

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Mesajul a fost șters."
            );

        } catch (SecurityException | IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    e.getMessage()
            );
        }

        return "redirect:/atractii/detalii/" + idAtractie + "#sugestii";
    }
}
