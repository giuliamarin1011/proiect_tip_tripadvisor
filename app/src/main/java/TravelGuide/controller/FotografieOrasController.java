package TravelGuide.controller;

import TravelGuide.entity.FotografieOras;
import TravelGuide.service.FotografieOrasService;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.concurrent.TimeUnit;

@Controller
@RequestMapping("/fotografii-oras")
public class FotografieOrasController {

    private final FotografieOrasService fotografieService;

    public FotografieOrasController(
            FotografieOrasService fotografieService) {
        this.fotografieService = fotografieService;
    }

    private boolean esteAdmin(Authentication authentication) {
        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(a ->
                        a.getAuthority().equals("ROLE_ADMIN"));
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<ByteArrayResource> afiseazaFotografie(
            @PathVariable Integer id) {

        FotografieOras fotografie =
                fotografieService.getFotografie(id);

        byte[] continut =
                fotografieService.citesteFotografie(id);

        MediaType mediaType =
                MediaType.parseMediaType(fotografie.getTipContinut());

        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(continut.length)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS)
                        .cachePublic())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" +
                                fotografie.getNumeFisier() + "\""
                )
                .body(new ByteArrayResource(continut));
    }

    @PostMapping("/adauga/{idOras}")
    public String adaugaFotografii(
            @PathVariable Integer idOras,
            @RequestParam("fotografii") MultipartFile[] fotografii,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (!esteAdmin(authentication)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Doar administratorul poate adăuga fotografii."
            );
        }

        try {
            fotografieService.adaugaFotografii(idOras, fotografii);

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Fotografiile au fost adăugate cu succes."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    e.getMessage()
            );
        }

        return "redirect:/orase/" + idOras;
    }

    @PostMapping("/sterge/{idFotografie}")
    public String stergeFotografie(
            @PathVariable Integer idFotografie,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (!esteAdmin(authentication)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Doar administratorul poate șterge fotografii."
            );
        }

        Integer idOras =
                fotografieService.getIdOrasFotografie(idFotografie);
        try {
            fotografieService.stergeFotografie(idFotografie);

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Fotografia a fost ștearsă."
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    "Fotografia nu a putut fi ștearsă."
            );
        }

        return "redirect:/orase/" + idOras;
    }
}