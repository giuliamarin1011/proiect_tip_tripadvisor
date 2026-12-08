
package TravelGuide.controller;

import TravelGuide.entity.FotografieRecenzie;
import TravelGuide.entity.Utilizator;
import TravelGuide.service.FotografieRecenzieService;
import TravelGuide.service.StocareFotografiiService;
import TravelGuide.service.UtilizatorService;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Controller
@RequestMapping("/fotografii-recenzie")
public class FotografieRecenzieController {

    private final FotografieRecenzieService fotografieService;
    private final StocareFotografiiService stocareService;
    private final UtilizatorService utilizatorService;

    public FotografieRecenzieController(
            FotografieRecenzieService fotografieService,
            StocareFotografiiService stocareService,
            UtilizatorService utilizatorService) {
        this.fotografieService = fotografieService;
        this.stocareService = stocareService;
        this.utilizatorService = utilizatorService;
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Resource> afiseazaFotografie(@PathVariable Integer id)
            throws IOException {

        FotografieRecenzie fotografie =
                fotografieService.getFotografie(id);

        Path cale = stocareService.obtineCale(
                fotografie.getNumeFisier()
        );

        Resource resource = new UrlResource(cale.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        MediaType mediaType = MediaType.parseMediaType(
                fotografie.getTipMime()
        );

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + fotografie.getNumeFisier() + "\""
                )
                .body(resource);
    }

    @PostMapping("/sterge/{id}")
    public String stergeFotografie(
            @PathVariable Integer id,
            Authentication authentication) throws IOException {

        FotografieRecenzie fotografie =
                fotografieService.getFotografie(id);

        Utilizator utilizatorCurent = utilizatorService
                .getUtilizatorByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizator inexistent."
                ));

        boolean esteAdmin = "ADMIN".equals(utilizatorCurent.getRol());

        boolean esteAutor = fotografie.getRecenzie()
                .getUtilizator()
                .getIdUtilizator()
                .equals(utilizatorCurent.getIdUtilizator());

        if (!esteAdmin && !esteAutor) {
            throw new AccessDeniedException(
                    "Nu ai dreptul să ștergi această fotografie."
            );
        }

        Integer idAtractie = fotografie.getRecenzie()
                .getAtractie()
                .getIdAtractie();

        fotografieService.stergeFotografie(id);

        return "redirect:/atractii/detalii/" + idAtractie;
    }
}
