
package TravelGuide.controller;

import TravelGuide.entity.Bilet;
import TravelGuide.service.BiletService;
import TravelGuide.service.CodQRService;
import com.google.zxing.WriterException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

@Controller
@RequestMapping("/bilete")
public class BiletQrController {

    private final BiletService biletService;
    private final CodQRService codQRService;

    public BiletQrController(
            BiletService biletService,
            CodQRService codQRService) {
        this.biletService = biletService;
        this.codQRService = codQRService;
    }

    @GetMapping("/{id}/qr")
    public ResponseEntity<byte[]> genereazaQR(
            @PathVariable Integer id,
            Authentication authentication) {

        try {
            boolean administrator = authentication.getAuthorities()
                    .stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            Bilet bilet = biletService.getBilet(
                    id,
                    authentication.getName(),
                    administrator
            );

            byte[] imagineQR = codQRService.genereazaQR(
                    bilet.getCodUnic(),
                    300,
                    300
            );

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .cacheControl(CacheControl.noStore())
                    .body(imagineQR);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Biletul nu există."
            );
        } catch (SecurityException e) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Nu ai dreptul să accesezi acest bilet."
            );
        } catch (WriterException | IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Codul QR nu a putut fi generat."
            );
        }
    }
}
