
package TravelGuide.service;

import TravelGuide.entity.Bilet;
import TravelGuide.entity.ProdusBilet;
import TravelGuide.entity.Utilizator;
import TravelGuide.repository.BiletRepository;
import TravelGuide.repository.UtilizatorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BiletService {

    private static final int LUNI_PENTRU_ACTIVARE = 3;

    private final BiletRepository biletRepository;
    private final UtilizatorRepository utilizatorRepository;

    private final SecureRandom random = new SecureRandom();

    public BiletService(
            BiletRepository biletRepository,
            UtilizatorRepository utilizatorRepository) {

        this.biletRepository = biletRepository;
        this.utilizatorRepository = utilizatorRepository;
    }

    @Transactional
    public Bilet genereazaBilet(
            String email,
            String tipBilet,
            BigDecimal pret,
            Integer durataMinute) {

        int calatorii = "STANDARD".equalsIgnoreCase(tipBilet) ? 2 : 1;

        return genereazaBilet(
                email,
                tipBilet,
                pret,
                durataMinute,
                calatorii,
                null
        );
    }

    @Transactional
    public Bilet genereazaBilet(
            String email,
            String tipBilet,
            BigDecimal pret,
            Integer durataMinute,
            Integer numarCalatorii,
            ProdusBilet produs) {

        if (tipBilet == null || tipBilet.isBlank()) {
            throw new IllegalArgumentException(
                    "Tipul biletului este obligatoriu."
            );
        }

        if (pret == null || pret.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Prețul biletului este invalid."
            );
        }

        if (durataMinute == null || durataMinute <= 0) {
            throw new IllegalArgumentException(
                    "Durata biletului este invalidă."
            );
        }

        if (numarCalatorii == null || numarCalatorii <= 0) {
            throw new IllegalArgumentException(
                    "Numărul de călătorii este invalid."
            );
        }

        Utilizator utilizator = utilizatorRepository
                .findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizatorul nu există."
                ));

        Bilet bilet = new Bilet();
        bilet.setUtilizator(utilizator);
        bilet.setTipBilet(tipBilet.trim());
        bilet.setPret(pret);
        bilet.setDurataMinute(durataMinute);
        bilet.setNumarCalatoriiTotal(numarCalatorii);
        bilet.setCalatoriiRamase(numarCalatorii);
        bilet.setCodUnic(genereazaCodUnic());
        bilet.setStatus("GENERAT");
        bilet.setDataCrearii(LocalDateTime.now());
        bilet.setProdusBilet(produs);

        return biletRepository.save(bilet);
    }

    private String genereazaCodUnic() {
        String cod;

        do {
            cod = UUID.randomUUID().toString()
                    + "-"
                    + Long.toHexString(random.nextLong());
        } while (biletRepository.existsByCodUnic(cod));

        return cod;
    }

    @Transactional
    public List<Bilet> getBileteUtilizator(String email) {

        Utilizator utilizator = utilizatorRepository
                .findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizatorul nu există."
                ));

        List<Bilet> bilete =
                biletRepository.findByUtilizator_IdUtilizatorOrderByDataCreariiDesc(
                        utilizator.getIdUtilizator()
                );

        bilete.forEach(this::actualizeazaExpirare);
        return bilete;
    }

    @Transactional
    public Bilet getBilet(
            Integer idBilet,
            String email,
            boolean administrator) {

        Bilet bilet = biletRepository.findById(idBilet)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Biletul nu există."
                ));

        if (!administrator
                && !bilet.getUtilizator().getEmail().equals(email)) {
            throw new SecurityException(
                    "Nu ai dreptul să accesezi acest bilet."
            );
        }

        actualizeazaExpirare(bilet);
        return bilet;
    }

    @Transactional
    public Bilet verificaBilet(String codUnic) {

        Bilet bilet = biletRepository.findByCodUnic(codUnic)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cod QR invalid."
                ));

        actualizeazaExpirare(bilet);
        return bilet;
    }

    @Transactional
    public Bilet valideazaBilet(String codUnic) {

        Bilet bilet = biletRepository.findByCodUnicForUpdate(codUnic)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cod QR invalid."
                ));

        LocalDateTime acum = LocalDateTime.now();
        actualizeazaExpirare(bilet);

        if ("EXPIRAT".equals(bilet.getStatus())
                || "EPUIZAT".equals(bilet.getStatus())
                || "VALIDAT".equals(bilet.getStatus())) {
            return bilet;
        }

        if ("GENERAT".equals(bilet.getStatus())) {

            LocalDateTime termenActivare =
                    bilet.getDataCrearii().plusMonths(LUNI_PENTRU_ACTIVARE);

            if (!acum.isBefore(termenActivare)) {
                bilet.setStatus("EXPIRAT");
                return biletRepository.save(bilet);
            }

            bilet.setDataActivarii(acum);
            bilet.setDataExpirarii(
                    acum.plusMinutes(bilet.getDurataMinute())
            );
            bilet.setStatus("ACTIV");
        }

        if ("ACTIV".equals(bilet.getStatus())) {

            if (bilet.getDataExpirarii() == null
                    || !acum.isBefore(bilet.getDataExpirarii())) {
                bilet.setStatus("EXPIRAT");
                return biletRepository.save(bilet);
            }

            if (bilet.getCalatoriiRamase() == null
                    || bilet.getCalatoriiRamase() <= 0) {
                bilet.setStatus("EPUIZAT");
                return biletRepository.save(bilet);
            }

            bilet.setCalatoriiRamase(
                    bilet.getCalatoriiRamase() - 1
            );

            bilet.setDataUltimeiScanari(acum);
            bilet.setDataValidarii(acum);

            if (bilet.getCalatoriiRamase() == 0) {
                bilet.setStatus("EPUIZAT");
            }
        }

        return biletRepository.save(bilet);
    }

    private void actualizeazaExpirare(Bilet bilet) {

        LocalDateTime acum = LocalDateTime.now();

        if ("GENERAT".equals(bilet.getStatus())) {

            if (bilet.getDataCrearii() == null
                    || !acum.isBefore(
                    bilet.getDataCrearii().plusMonths(LUNI_PENTRU_ACTIVARE)
            )) {
                bilet.setStatus("EXPIRAT");
                biletRepository.save(bilet);
            }
        }

        if ("ACTIV".equals(bilet.getStatus())) {

            if (bilet.getDataExpirarii() == null
                    || !acum.isBefore(bilet.getDataExpirarii())) {
                bilet.setStatus("EXPIRAT");
                biletRepository.save(bilet);
            }
        }
    }

    @Transactional
    public List<Bilet> getToateBiletele() {

        List<Bilet> bilete =
                biletRepository.findAllByOrderByDataCreariiDesc();

        bilete.forEach(this::actualizeazaExpirare);
        return bilete;
    }
}
