package TravelGuide.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class StocareFotografiiOrasService {

    private static final long DIMENSIUNE_MAXIMA =
            10L * 1024 * 1024;

    private final Path directorFotografii;

    public StocareFotografiiOrasService(
            @Value("${app.upload.orase-dir:uploads/orase}")
            String director) {

        this.directorFotografii =
                Paths.get(director).toAbsolutePath().normalize();

        try {
            Files.createDirectories(directorFotografii);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Nu s-a putut crea directorul pentru fotografiile orașelor.",
                    e
            );
        }
    }

    public DateFisier salveaza(MultipartFile fisier) {

        if (fisier == null || fisier.isEmpty()) {
            throw new IllegalArgumentException(
                    "A fost selectată o fotografie goală."
            );
        }

        if (fisier.getSize() > DIMENSIUNE_MAXIMA) {
            throw new IllegalArgumentException(
                    "Fiecare fotografie trebuie să aibă maximum 10 MB."
            );
        }

        try {
            byte[] continut = fisier.getBytes();

            String extensie = detecteazaExtensie(continut);

            if (extensie == null) {
                throw new IllegalArgumentException(
                        "Format neacceptat. Folosește JPEG, PNG, GIF sau WEBP."
                );
            }

            String numeGenerat =
                    UUID.randomUUID() + "." + extensie;

            Path destinatie =
                    directorFotografii.resolve(numeGenerat).normalize();

            if (!destinatie.startsWith(directorFotografii)) {
                throw new IllegalStateException(
                        "Calea fișierului nu este validă."
                );
            }

            Files.write(
                    destinatie,
                    continut,
                    StandardOpenOption.CREATE_NEW
            );

            String tipContinut = switch (extensie) {
                case "jpg" -> "image/jpeg";
                case "png" -> "image/png";
                case "gif" -> "image/gif";
                case "webp" -> "image/webp";
                default -> throw new IllegalStateException(
                        "Format de imagine neașteptat."
                );
            };

            return new DateFisier(
                    numeGenerat,
                    destinatie.toString(),
                    tipContinut
            );

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Nu s-a putut salva fotografia.",
                    e
            );
        }
    }

    private String detecteazaExtensie(byte[] date) {

        if (date.length >= 3
                && (date[0] & 0xFF) == 0xFF
                && (date[1] & 0xFF) == 0xD8
                && (date[2] & 0xFF) == 0xFF) {
            return "jpg";
        }

        if (date.length >= 8
                && (date[0] & 0xFF) == 0x89
                && date[1] == 0x50
                && date[2] == 0x4E
                && date[3] == 0x47
                && date[4] == 0x0D
                && date[5] == 0x0A
                && date[6] == 0x1A
                && date[7] == 0x0A) {
            return "png";
        }

        if (date.length >= 6) {
            String semnatura =
                    new String(date, 0, 6,
                            java.nio.charset.StandardCharsets.US_ASCII);

            if (semnatura.equals("GIF87a")
                    || semnatura.equals("GIF89a")) {
                return "gif";
            }
        }

        if (date.length >= 12) {
            String riff =
                    new String(date, 0, 4,
                            java.nio.charset.StandardCharsets.US_ASCII);

            String webp =
                    new String(date, 8, 4,
                            java.nio.charset.StandardCharsets.US_ASCII);

            if (riff.equals("RIFF") && webp.equals("WEBP")) {
                return "webp";
            }
        }

        return null;
    }

    public byte[] citeste(String caleFisier) {

        try {
            Path cale = Paths.get(caleFisier)
                    .toAbsolutePath()
                    .normalize();

            if (!cale.startsWith(directorFotografii)) {
                throw new SecurityException(
                        "Calea fotografiei nu este validă."
                );
            }

            return Files.readAllBytes(cale);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Fotografia nu a putut fi citită.",
                    e
            );
        }
    }

    public void sterge(String caleFisier) {

        try {
            Path cale = Paths.get(caleFisier)
                    .toAbsolutePath()
                    .normalize();

            if (!cale.startsWith(directorFotografii)) {
                throw new SecurityException(
                        "Calea fotografiei nu este validă."
                );
            }

            Files.deleteIfExists(cale);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Fotografia nu a putut fi ștearsă.",
                    e
            );
        }
    }

    public record DateFisier(
            String numeFisier,
            String caleFisier,
            String tipContinut
    ) {
    }
}