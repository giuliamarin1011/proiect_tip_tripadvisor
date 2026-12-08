
package TravelGuide.service;

import TravelGuide.entity.Oras;
import TravelGuide.repository.OrasRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class OrasService {

    private final OrasRepository orasRepository;
    private final GeocodingService geocodingService;

    public OrasService(
            OrasRepository orasRepository,
            GeocodingService geocodingService) {

        this.orasRepository = orasRepository;
        this.geocodingService = geocodingService;
    }

    public List<Oras> getAllOrase() {
        return orasRepository.findAll();
    }

    public Optional<Oras> getOrasById(Integer id) {
        return orasRepository.findById(id);
    }

    public Oras saveOras(Oras oras) {

        boolean coordonateGasite =
                geocodingService.completeCoordinates(oras);

        if (!coordonateGasite &&
                (oras.getLatitudine() == null ||
                        oras.getLongitudine() == null)) {

            throw new IllegalStateException(
                    "Nu am putut identifica automat coordonatele orașului. "
                            + "Verifică numele, județul și țara."
            );
        }

        return orasRepository.save(oras);
    }

    public void deleteOras(Integer id) {
        orasRepository.deleteById(id);
    }

    // Completează automat coordonatele orașelor existente

    @Transactional
    public String completeazaCoordonateOrase() {

        List<Oras> orase = orasRepository.findAll();

        int completate = 0;
        int esuate = 0;

        for (Oras oras : orase) {

            if (oras.getLatitudine() != null &&
                    oras.getLongitudine() != null) {
                continue;
            }

            boolean gasit =
                    geocodingService.completeCoordinates(oras);

            if (gasit) {
                orasRepository.save(oras);
                completate++;
            } else {
                esuate++;
            }

            // Respectăm limita de utilizare Nominatim:
            // maximum aproximativ o cerere pe secundă.

            try {
                Thread.sleep(1100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        return "Coordonate completate pentru "
                + completate
                + " orașe. Orașe neidentificate: "
                + esuate + ".";
    }
}
