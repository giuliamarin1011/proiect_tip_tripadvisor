package TravelGuide.controller.api;

import TravelGuide.dto.api.AtractieResponseDTO;
import TravelGuide.dto.api.OrasResponseDTO;
import TravelGuide.service.AtractieService;
import TravelGuide.service.OrasService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class TravelGuideApiController {

    private final OrasService orasService;
    private final AtractieService atractieService;

    public TravelGuideApiController(
            OrasService orasService,
            AtractieService atractieService
    ) {
        this.orasService = orasService;
        this.atractieService = atractieService;
    }

    // GET http://localhost:8080/api/orase
    @GetMapping("/orase")
    public List<OrasResponseDTO> getOrase() {
        return orasService.getAllOrase()
                .stream()
                .map(OrasResponseDTO::from)
                .toList();
    }

    // GET http://localhost:8080/api/orase/1
    @GetMapping("/orase/{id}")
    public ResponseEntity<?> getOras(@PathVariable Integer id) {
        return orasService.getOrasById(id)
                .<ResponseEntity<?>>map(oras -> ResponseEntity.ok(OrasResponseDTO.from(oras)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("eroare", "Orașul nu a fost găsit.")));
    }

    // GET /api/atractii sau /api/atractii?oras=1 sau /api/atractii?q=m muzeu
    @GetMapping("/atractii")
    public List<AtractieResponseDTO> getAtractii(
            @RequestParam(required = false) Integer oras,
            @RequestParam(required = false) String q
    ) {
        List<TravelGuide.entity.Atractie> rezultate;

        if (q != null && !q.isBlank()) {
            rezultate = atractieService.searchAtractiiByName(q.trim());
        } else if (oras != null) {
            rezultate = atractieService.getAtractiiByOras(oras);
        } else {
            rezultate = atractieService.getAllAtractii();
        }

        return rezultate.stream()
                .map(AtractieResponseDTO::from)
                .toList();
    }

    // GET http://localhost:8080/api/atractii/1
    @GetMapping("/atractii/{id}")
    public ResponseEntity<?> getAtractie(@PathVariable Integer id) {
        return atractieService.getAtractieById(id)
                .<ResponseEntity<?>>map(atractie -> ResponseEntity.ok(AtractieResponseDTO.from(atractie)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("eroare", "Atracția nu a fost găsită.")));
    }
}
