
package TravelGuide.controller;

import TravelGuide.dto.RutaTransportDTO;
import TravelGuide.service.GeocodingService;
import TravelGuide.service.TransportPublicService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/transport-public")
public class PlanificatorTransportController {

    private final GeocodingService geocodingService;
    private final TransportPublicService transportPublicService;

    public PlanificatorTransportController(
            GeocodingService geocodingService,
            TransportPublicService transportPublicService) {

        this.geocodingService = geocodingService;
        this.transportPublicService = transportPublicService;
    }

    // PAGINA PRINCIPALA A PLANIFICATORULUI
    @GetMapping
    public String paginaPlanificator(Model model) {

        model.addAttribute("plecare", "");
        model.addAttribute("destinatie", "");

        return "transport-public";
    }

    // CAUTARE RUTE
    @PostMapping("/cauta")
    public String cautaRute(
            @RequestParam String plecare,
            @RequestParam String destinatie,
            Model model) {

        model.addAttribute("plecare", plecare);
        model.addAttribute("destinatie", destinatie);

        if (plecare == null || plecare.isBlank()
                || destinatie == null || destinatie.isBlank()) {

            model.addAttribute(
                    "eroare",
                    "Completează atât punctul de plecare, cât și destinația."
            );

            return "transport-public";
        }

        if (plecare.trim().equalsIgnoreCase(destinatie.trim())) {

            model.addAttribute(
                    "eroare",
                    "Punctul de plecare și destinația trebuie să fie diferite."
            );

            return "transport-public";
        }

        try {

            // IDENTIFICĂM COORDONATELE PUNCTULUI DE PLECARE
            double[] coordonatePlecare =
                    geocodingService.geocodeAddress(plecare);

            if (coordonatePlecare == null) {

                model.addAttribute(
                        "eroare",
                        "Nu am putut identifica punctul de plecare. " +
                                "Introdu o adresă mai exactă și orașul."
                );

                return "transport-public";
            }

            // IDENTIFICĂM COORDONATELE DESTINAȚIEI
            double[] coordonateDestinatie =
                    geocodingService.geocodeAddress(destinatie);

            if (coordonateDestinatie == null) {

                model.addAttribute(
                        "eroare",
                        "Nu am putut identifica destinația. " +
                                "Introdu o adresă mai exactă și orașul."
                );

                return "transport-public";
            }

            // CĂUTĂM VARIANTELE DE TRANSPORT PUBLIC
            List<RutaTransportDTO> rute =
                    transportPublicService.cautaRute(
                            coordonatePlecare[0],
                            coordonatePlecare[1],
                            coordonateDestinatie[0],
                            coordonateDestinatie[1]
                    );

            model.addAttribute("rute", rute);

            model.addAttribute("latPlecare", coordonatePlecare[0]);
            model.addAttribute("lonPlecare", coordonatePlecare[1]);

            model.addAttribute(
                    "latDestinatie",
                    coordonateDestinatie[0]
            );

            model.addAttribute(
                    "lonDestinatie",
                    coordonateDestinatie[1]
            );

            if (rute.isEmpty()) {

                model.addAttribute(
                        "mesaj",
                        "Nu am găsit variante de transport public " +
                                "pentru această călătorie."
                );
            }

        } catch (Exception e) {

            System.err.println(
                    "Eroare planificator transport: " + e.getMessage()
            );

            model.addAttribute(
                    "eroare",
                    "Serviciul de transport public nu este momentan disponibil. " +
                            "Încearcă din nou mai târziu."
            );
        }

        return "transport-public";
    }
}
