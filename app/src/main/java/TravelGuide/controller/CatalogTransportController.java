
package TravelGuide.controller;

import TravelGuide.service.CatalogTransportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin/catalog-transport")
public class CatalogTransportController {

    private final CatalogTransportService catalogService;

    public CatalogTransportController(
            CatalogTransportService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public String paginaCatalog(Model model) {
        model.addAttribute("orase", catalogService.getOrase());
        model.addAttribute("operatori", catalogService.getOperatori());
        model.addAttribute("produse", catalogService.getToateProdusele());

        return "admin-catalog-transport";
    }

    @PostMapping("/operator")
    public String adaugaOperator(
            @RequestParam Integer idOras,
            @RequestParam String nume,
            @RequestParam(required = false) String siteWeb,
            @RequestParam(required = false) String descriere,
            RedirectAttributes redirectAttributes) {

        try {
            catalogService.adaugaOperator(
                    idOras, nume, siteWeb, descriere
            );

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Operatorul a fost adăugat."
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mesajEroare", e.getMessage()
            );
        }

        return "redirect:/admin/catalog-transport";
    }

    @PostMapping("/produs")
    public String adaugaProdus(
            @RequestParam Integer idOperator,
            @RequestParam String denumire,
            @RequestParam(required = false) String tipMijloc,
            @RequestParam String categorie,
            @RequestParam(required = false) String descriere,
            @RequestParam BigDecimal pret,
            @RequestParam(defaultValue = "RON") String moneda,
            @RequestParam Integer durataMinute,
            @RequestParam Integer numarCalatorii,
            RedirectAttributes redirectAttributes) {

        try {
            catalogService.adaugaProdus(
                    idOperator,
                    denumire,
                    tipMijloc,
                    categorie,
                    descriere,
                    pret,
                    moneda,
                    durataMinute,
                    numarCalatorii
            );

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Produsul a fost adăugat."
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mesajEroare", e.getMessage()
            );
        }

        return "redirect:/admin/catalog-transport";
    }

    @PostMapping("/produs/{id}/disponibilitate")
    public String schimbaDisponibilitatea(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        try {
            catalogService.schimbaDisponibilitatea(id);

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Disponibilitatea produsului a fost actualizată."
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mesajEroare", e.getMessage()
            );
        }

        return "redirect:/admin/catalog-transport";
    }
}
