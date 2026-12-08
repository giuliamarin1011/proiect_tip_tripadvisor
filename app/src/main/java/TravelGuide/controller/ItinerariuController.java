
package TravelGuide.controller;

import TravelGuide.entity.Itinerariu;
import TravelGuide.service.AtractieService;
import TravelGuide.service.ItinerariuService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/itinerarii")
public class ItinerariuController {

    private final ItinerariuService itinerariuService;
    private final AtractieService atractieService;

    public ItinerariuController(
            ItinerariuService itinerariuService,
            AtractieService atractieService) {

        this.itinerariuService = itinerariuService;
        this.atractieService = atractieService;
    }

    // LISTA ITINERARIILOR UTILIZATORULUI

    @GetMapping
    public String listaItinerarii(
            Authentication authentication,
            Model model) {

        model.addAttribute(
                "itinerarii",
                itinerariuService.getItinerariiUtilizator(
                        authentication.getName()
                )
        );

        return "itinerarii/lista";
    }

    // PAGINA DE CREARE

    @GetMapping("/nou")
    public String paginaCreare() {
        return "itinerarii/creare";
    }

    // CREARE ITINERARIU

    @PostMapping("/creeaza")
    public String creeazaItinerariu(
            @RequestParam String nume,
            @RequestParam(required = false) String descriere,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            Itinerariu itinerariu =
                    itinerariuService.creeazaItinerariu(
                            authentication.getName(),
                            nume,
                            descriere
                    );

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Itinerariul a fost creat cu succes!"
            );

            return "redirect:/itinerarii/"
                    + itinerariu.getIdItinerariu();

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    e.getMessage()
            );

            return "redirect:/itinerarii/nou";
        }
    }

    // DETALII ITINERARIU

    @GetMapping("/{id}")
    public String detaliiItinerariu(
            @PathVariable Integer id,
            Authentication authentication,
            Model model) {

        boolean administrator = esteAdministrator(authentication);

        Itinerariu itinerariu =
                itinerariuService.getItinerariu(
                        id,
                        authentication.getName(),
                        administrator
                );

        model.addAttribute("itinerariu", itinerariu);

        model.addAttribute(
                "atractiiItinerariu",
                itinerariuService.getAtractiiItinerariu(
                        id,
                        authentication.getName(),
                        administrator
                )
        );

        // Toate atracțiile disponibile pentru adăugare
        model.addAttribute(
                "toateAtractiile",
                atractieService.getAllAtractii()
        );

        return "itinerarii/detalii";
    }

    // ADAUGARE ATRACȚIE

    @PostMapping("/{id}/adauga-atractie")
    public String adaugaAtractie(
            @PathVariable Integer id,
            @RequestParam Integer idAtractie,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            itinerariuService.adaugaAtractie(
                    id,
                    idAtractie,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Atracția a fost adăugată în itinerariu!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    e.getMessage()
            );
        }

        return "redirect:/itinerarii/" + id;
    }

    // ELIMINARE ATRACȚIE

    @PostMapping("/{id}/elimina-atractie")
    public String eliminaAtractie(
            @PathVariable Integer id,
            @RequestParam Integer idAtractie,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            itinerariuService.eliminaAtractie(
                    id,
                    idAtractie,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Atracția a fost eliminată din itinerariu!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    e.getMessage()
            );
        }

        return "redirect:/itinerarii/" + id;
    }

    // REORDONARE ATRACȚII

    @PostMapping("/{id}/reordoneaza")
    public String reordoneazaAtractii(
            @PathVariable Integer id,
            @RequestParam List<Integer> idAtractii,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            itinerariuService.reordoneazaAtractii(
                    id,
                    idAtractii,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Ordinea atracțiilor a fost actualizată!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    e.getMessage()
            );
        }

        return "redirect:/itinerarii/" + id;
    }

    // ȘTERGERE ITINERARIU

    @PostMapping("/{id}/sterge")
    public String stergeItinerariu(
            @PathVariable Integer id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            itinerariuService.stergeItinerariu(
                    id,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Itinerariul a fost șters!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    e.getMessage()
            );
        }

        return "redirect:/itinerarii";
    }

    // VERIFICARE ROL ADMINISTRATOR

    private boolean esteAdministrator(
            Authentication authentication) {

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));
    }
}
