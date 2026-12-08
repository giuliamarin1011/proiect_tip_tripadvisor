
package TravelGuide.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Service
public class StocareFotografiiService {

    private final Path director;

    public StocareFotografiiService(
            @Value("${app.upload.dir:uploads}") String director) {
        this.director = Path.of(director).toAbsolutePath().normalize();
    }

    public FotografieStocata salveaza(MultipartFile fisier) throws IOException {
        if (fisier == null || fisier.isEmpty()) {
            throw new IllegalArgumentException("Fișierul este gol.");
        }

        if (fisier.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Fiecare fotografie poate avea maximum 10 MB."
            );
        }

        byte[] continut = fisier.getBytes();
        String mime = detecteazaTip(continut);

        if (mime == null) {
            throw new IllegalArgumentException(
                    "Format invalid. Sunt acceptate JPEG, PNG, GIF și WEBP."
            );
        }

        String extensie = switch (mime) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/gif" -> ".gif";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException("Format neacceptat.");
        };

        Files.createDirectories(director);

        String numeFisier = UUID.randomUUID() + extensie;
        Path destinatie = director.resolve(numeFisier).normalize();

        if (!destinatie.startsWith(director)) {
            throw new IOException("Cale de fișier invalidă.");
        }

        Files.write(
                destinatie,
                continut,
                StandardOpenOption.CREATE_NEW
        );

        return new FotografieStocata(
                numeFisier,
                fisier.getOriginalFilename(),
                mime,
                continut.length
        );
    }

    public Path obtineCale(String numeFisier) {
        Path cale = director.resolve(numeFisier).normalize();

        if (!cale.startsWith(director)) {
            throw new IllegalArgumentException("Nume de fișier invalid.");
        }

        return cale;
    }

    public void sterge(String numeFisier) throws IOException {
        Files.deleteIfExists(obtineCale(numeFisier));
    }

    private String detecteazaTip(byte[] b) {
        if (b.length >= 3
                && (b[0] & 0xFF) == 0xFF
                && (b[1] & 0xFF) == 0xD8
                && (b[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }

        if (b.length >= 8
                && (b[0] & 0xFF) == 0x89
                && b[1] == 0x50
                && b[2] == 0x4E
                && b[3] == 0x47
                && b[4] == 0x0D
                && b[5] == 0x0A
                && b[6] == 0x1A
                && b[7] == 0x0A) {
            return "image/png";
        }

        if (b.length >= 6) {
            String semnatura = new String(b, 0, 6);
            if (semnatura.equals("GIF87a") || semnatura.equals("GIF89a")) {
                return "image/gif";
            }
        }

        if (b.length >= 12
                && new String(b, 0, 4).equals("RIFF")
                && new String(b, 8, 4).equals("WEBP")) {
            return "image/webp";
        }

        return null;
    }

    public record FotografieStocata(
            String numeFisier,
            String numeOriginal,
            String tipMime,
            long dimensiune
    ) {}
}
