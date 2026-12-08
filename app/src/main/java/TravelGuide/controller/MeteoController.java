
package TravelGuide.controller;

import TravelGuide.dto.MeteoDTO;
import TravelGuide.entity.Oras;
import TravelGuide.service.MeteoService;
import TravelGuide.service.OrasService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/meteo")
public class MeteoController {

    private final MeteoService meteoService;
    private final OrasService orasService;

    public MeteoController(
            MeteoService meteoService,
            OrasService orasService
    ) {
        this.meteoService = meteoService;
        this.orasService = orasService;
    }

    @GetMapping("/orase/{id}")
    public ResponseEntity<MeteoDTO> getMeteoOras(
            @PathVariable Integer id
    ) {

        Oras oras = orasService.getOrasById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Orașul nu a fost găsit."
                ));

        if (oras.getLatitudine() == null ||
                oras.getLongitudine() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Orașul nu are coordonate geografice."
            );
        }

        try {
            MeteoDTO meteo = meteoService.getMeteo(
                    oras.getLatitudine(),
                    oras.getLongitudine()
            );

            return ResponseEntity.ok(meteo);

        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    e.getMessage()
            );
        }
    }
}
