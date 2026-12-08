
package TravelGuide.controller;

import TravelGuide.entity.Recenzie;
import TravelGuide.entity.Utilizator;
import TravelGuide.service.RecenzieService;
import TravelGuide.service.UtilizatorService;
import TravelGuide.service.AtractieService;
import TravelGuide.service.FotografieRecenzieService;
import TravelGuide.service.StocareFotografiiService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/recenzii")
public class RecenzieController {

    private final RecenzieService recenzieService;
    private final UtilizatorService utilizatorService;
    private final AtractieService atractieService;
    private final FotografieRecenzieService fotografieService;
    private final StocareFotografiiService stocareService;

    public RecenzieController(
            RecenzieService recenzieService,
            UtilizatorService utilizatorService,
            AtractieService atractieService,
            FotografieRecenzieService fotografieService,
            StocareFotografiiService stocareService) {

        this.recenzieService = recenzieService;
        this.utilizatorService = utilizatorService;
        this.atractieService = atractieService;
        this.fotografieService = fotografieService;
        this.stocareService = stocareService;
    }

    @GetMapping
    public String getAllRecenzii(Model model, Authentication authentication) {
        boolean autentificat = authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal());

        boolean esteAdmin = autentificat && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean esteUser = autentificat && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

        if (esteAdmin || !autentificat) {
            model.addAttribute("recenzii", recenzieService.getAllRecenzii());
        } else if (esteUser) {
            Utilizator utilizatorCurent = utilizatorService
                    .getUtilizatorByEmail(authentication.getName())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Utilizator inexistent"
                    ));

            model.addAttribute("recenzii",
                    recenzieService.getRecenziiByUtilizator(
                            utilizatorCurent.getIdUtilizator()
                    ));
        }

        model.addAttribute("isAdmin", esteAdmin);
        model.addAttribute("isUser", esteUser);
        return "recenzii/list";
    }

    @GetMapping("/nou")
    public String showAddForm(Model model) {
        model.addAttribute("recenzie", new Recenzie());
        model.addAttribute("atractii", atractieService.getAllAtractii());
        return "recenzii/form";
    }

    @PostMapping("/salveaza")
    public String saveRecenzie(
            @ModelAttribute Recenzie recenzie,
            @RequestParam(name = "fotografii", required = false)
            MultipartFile[] fotografii,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        Utilizator utilizatorCurent = utilizatorService
                .getUtilizatorByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizator inexistent"
                ));

        if (recenzie.getIdRecenzie() != null) {
            Recenzie existenta = recenzieService
                    .getRecenzieById(recenzie.getIdRecenzie())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Recenzie inexistenta"
                    ));

            verificaAcces(existenta, utilizatorCurent);
            recenzie.setUtilizator(existenta.getUtilizator());
        } else {
            recenzie.setUtilizator(utilizatorCurent);
        }

        Recenzie recenzieSalvata = recenzieService.saveRecenzie(recenzie);

        if (fotografii != null) {
            try {
                for (MultipartFile fisier : fotografii) {
                    if (fisier == null || fisier.isEmpty()) {
                        continue;
                    }

                    StocareFotografiiService.FotografieStocata stocata =
                            stocareService.salveaza(fisier);

                    try {
                        fotografieService.adaugaFotografie(
                                recenzieSalvata,
                                stocata
                        );
                    } catch (RuntimeException e) {
                        stocareService.sterge(stocata.numeFisier());
                        throw e;
                    }
                }
            } catch (IOException | IllegalArgumentException e) {
                redirectAttributes.addFlashAttribute(
                        "mesajEroare",
                        "Recenzia a fost salvată, dar fotografiile nu au putut fi încărcate: "
                                + e.getMessage()
                );

                return "redirect:/atractii/detalii/"
                        + recenzieSalvata.getAtractie().getIdAtractie();
            }
        }

        redirectAttributes.addFlashAttribute(
                "mesajSucces",
                "Recenzia a fost salvată cu succes!"
        );

        return "redirect:/atractii/detalii/"
                + recenzieSalvata.getAtractie().getIdAtractie();
    }

    @GetMapping("/editeaza/{id}")
    public String showEditForm(
            @PathVariable Integer id,
            Model model,
            Authentication authentication) {

        Recenzie recenzie = recenzieService.getRecenzieById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Recenzie inexistenta"
                ));

        Utilizator utilizatorCurent = utilizatorService
                .getUtilizatorByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizator inexistent"
                ));

        verificaAcces(recenzie, utilizatorCurent);

        model.addAttribute("recenzie", recenzie);
        model.addAttribute("atractii", atractieService.getAllAtractii());

        return "recenzii/form";
    }

    @PostMapping("/sterge/{id}")
    public String deleteRecenzie(
            @PathVariable Integer id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) throws IOException {

        Recenzie recenzie = recenzieService.getRecenzieById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Recenzie inexistenta"
                ));

        Utilizator utilizatorCurent = utilizatorService
                .getUtilizatorByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizator inexistent"
                ));

        verificaAcces(recenzie, utilizatorCurent);

        Integer idAtractie = recenzie.getAtractie().getIdAtractie();

        fotografieService.stergeToatePentruRecenzie(id);
        recenzieService.deleteRecenzie(id);

        redirectAttributes.addFlashAttribute(
                "mesajSucces",
                "Recenzia a fost ștearsă."
        );

        return "redirect:/atractii/detalii/" + idAtractie;
    }

    private void verificaAcces(
            Recenzie recenzie,
            Utilizator utilizator) {

        if (!"ADMIN".equals(utilizator.getRol())) {
            throw new AccessDeniedException(
                    "Nu ai permisiunea de a modifica sau sterge recenzii."
            );
        }
    }
}
