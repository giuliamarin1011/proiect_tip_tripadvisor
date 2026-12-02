
package TravelGuide.controller;

import TravelGuide.entity.Atractie;
import TravelGuide.service.AtractieService;
import TravelGuide.service.OrasService;
import TravelGuide.service.RecenzieService;
import TravelGuide.service.GeocodingService;
import TravelGuide.service.SugestieCalatorService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/atractii")
public class AtractieController {

    private final AtractieService atractieService;
    private final OrasService orasService;
    private final RecenzieService recenzieService;
    private final GeocodingService geocodingService;
    private final SugestieCalatorService sugestieCalatorService;

    public AtractieController(
            AtractieService atractieService,
            OrasService orasService,
            RecenzieService recenzieService,
            GeocodingService geocodingService,
            SugestieCalatorService sugestieCalatorService) {

        this.atractieService = atractieService;
        this.orasService = orasService;
        this.recenzieService = recenzieService;
        this.geocodingService = geocodingService;
        this.sugestieCalatorService = sugestieCalatorService;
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

    // DETALII ATRACȚIE + RECENZII + SUGESTII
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

        // SUGESTII ȘI AVERTIZĂRI
        model.addAttribute(
                "sugestii",
                sugestieCalatorService.getSugestiiByAtractie(id)
        );

        // VERIFICĂM DACĂ UTILIZATORUL ESTE AUTENTIFICAT
        boolean autentificat =
                authentication != null
                        && authentication.isAuthenticated()
                        && !"anonymousUser".equals(authentication.getPrincipal());

        model.addAttribute("esteAutentificat", autentificat);

        if (autentificat) {

            model.addAttribute(
                    "emailAutentificat",
                    authentication.getName()
            );

            boolean administrator = authentication.getAuthorities()
                    .stream()
                    .anyMatch(a ->
                            a.getAuthority().equals("ROLE_ADMIN"));

            model.addAttribute(
                    "esteAdministrator",
                    administrator
            );

        } else {

            model.addAttribute("esteAdministrator", false);

        }

        return "atractii/detalii";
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
