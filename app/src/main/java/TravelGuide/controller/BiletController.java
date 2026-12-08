
package TravelGuide.controller;

import TravelGuide.entity.Bilet;
import TravelGuide.service.BiletService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

import TravelGuide.service.CatalogTransportService;

@Controller
@RequestMapping("/bilete")
public class BiletController {


    private final BiletService biletService;
    private final CatalogTransportService catalogTransportService;

    public BiletController(
            BiletService biletService,
            CatalogTransportService catalogTransportService) {

        this.biletService = biletService;
        this.catalogTransportService = catalogTransportService;
    }


    @GetMapping({"", "/"})
    public String paginaPrincipalaBilete() {
        return "redirect:/bilete/mele";
    }


    @GetMapping("/mele")
    public String bileteleMele(
            Authentication authentication,
            Model model) {

        model.addAttribute(
                "bilete",
                biletService.getBileteUtilizator(authentication.getName())
        );

        model.addAttribute(
                "produse",
                catalogTransportService.getProduseActive()
        );

        return "biletele-mele";
    }


    // CUMPĂRAREA SE FACE PRIN STRIPE
    @PostMapping("/cumpara")
    public String cumparaBilet(
            @RequestParam String tipBilet,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute(
                "mesajEroare",
                "Pentru cumpărarea biletelor folosește plata securizată."
        );

        return "redirect:/bilete/mele";
    }

    @GetMapping("/{id}")
    public String detaliiBilet(
            @PathVariable Integer id,
            Authentication authentication,
            Model model) {

        boolean administrator = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        Bilet bilet = biletService.getBilet(
                id,
                authentication.getName(),
                administrator
        );

        model.addAttribute("bilet", bilet);
        model.addAttribute("esteAdministrator", administrator);

        return "bilet-detalii";
    }

    // PĂSTRAT PENTRU COMPATIBILITATE CU VECHIUL LINK.
    // Activarea nu se mai face prin butonul utilizatorului.
    @PostMapping("/{id}/activeaza")
    public String activeazaBilet(
            @PathVariable Integer id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute(
                "mesajEroare",
                "Biletul se activează automat la prima scanare a codului QR."
        );

        return "redirect:/bilete/" + id;
    }

    @GetMapping("/verificare")
    public String paginaVerificare() {
        return "validare-bilete";
    }

    // INFORMAȚII DESPRE BILET
    @PostMapping("/verificare/cauta")
    @ResponseBody
    public ResponseEntity<?> cautaBilet(
            @RequestParam String codUnic) {

        try {
            Bilet bilet = biletService.verificaBilet(codUnic);

            return ResponseEntity.ok(dateBilet(bilet));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("eroare", e.getMessage()));
        }
    }

    // SCANAREA QR ACTIVEAZĂ SAU CONSUMĂ O CĂLĂTORIE
    @PostMapping("/verificare/valideaza")
    @ResponseBody
    public ResponseEntity<?> valideazaBilet(
            @RequestParam String codUnic) {

        try {
            Bilet bilet = biletService.valideazaBilet(codUnic);

            Map<String, Object> rezultat = dateBilet(bilet);

            if ("EXPIRAT".equals(bilet.getStatus())) {
                rezultat.put(
                        "mesaj",
                        "Bilet expirat. Nu mai poate fi utilizat."
                );

                return ResponseEntity.badRequest().body(rezultat);
            }

            if ("EPUIZAT".equals(bilet.getStatus())
                    && bilet.getCalatoriiRamase() == null) {

                rezultat.put("mesaj", "Biletul nu mai poate fi utilizat.");
                return ResponseEntity.badRequest().body(rezultat);
            }

            if ("EPUIZAT".equals(bilet.getStatus())
                    && bilet.getDataValidarii() == null) {

                rezultat.put("mesaj", "Biletul nu mai poate fi utilizat.");
                return ResponseEntity.badRequest().body(rezultat);
            }

            if ("EPUIZAT".equals(bilet.getStatus())
                    && bilet.getCalatoriiRamase() == 0
                    && bilet.getDataUltimeiScanari() == null) {

                rezultat.put("mesaj", "Biletul a fost deja epuizat.");
                return ResponseEntity.badRequest().body(rezultat);
            }

            if ("ACTIV".equals(bilet.getStatus())) {
                rezultat.put(
                        "mesaj",
                        "Scanare acceptată! Biletul este activ."
                );
            } else if ("EPUIZAT".equals(bilet.getStatus())) {
                rezultat.put(
                        "mesaj",
                        "Scanare acceptată! Aceasta a fost ultima călătorie."
                );
            } else {
                rezultat.put(
                        "mesaj",
                        "Biletul nu poate fi utilizat. Status: "
                                + bilet.getStatus()
                );

                return ResponseEntity.badRequest().body(rezultat);
            }

            return ResponseEntity.ok(rezultat);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("eroare", e.getMessage()));
        }
    }

    private Map<String, Object> dateBilet(Bilet bilet) {

        Map<String, Object> rezultat = new LinkedHashMap<>();

        rezultat.put("idBilet", bilet.getIdBilet());
        rezultat.put("codUnic", bilet.getCodUnic());
        rezultat.put("tipBilet", bilet.getTipBilet());
        rezultat.put("status", bilet.getStatus());
        rezultat.put("utilizator", bilet.getUtilizator().getNume());
        rezultat.put("pret", bilet.getPret());
        rezultat.put("numarCalatoriiTotal", bilet.getNumarCalatoriiTotal());
        rezultat.put("calatoriiRamase", bilet.getCalatoriiRamase());

        rezultat.put(
                "dataCumpararii",
                bilet.getDataCrearii() == null
                        ? "Nespecificată"
                        : bilet.getDataCrearii().toString()
        );

        rezultat.put(
                "termenActivare",
                bilet.getDataCrearii() == null
                        ? "Nespecificat"
                        : bilet.getDataCrearii().plusMonths(3).toString()
        );

        rezultat.put(
                "dataActivarii",
                bilet.getDataActivarii() == null
                        ? "Neactivat"
                        : bilet.getDataActivarii().toString()
        );

        rezultat.put(
                "dataExpirarii",
                bilet.getDataExpirarii() == null
                        ? "Nespecificată"
                        : bilet.getDataExpirarii().toString()
        );

        rezultat.put(
                "dataValidarii",
                bilet.getDataValidarii() == null
                        ? "Nespecificată"
                        : bilet.getDataValidarii().toString()
        );

        return rezultat;
    }
}
