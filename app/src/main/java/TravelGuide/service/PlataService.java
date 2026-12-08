
package TravelGuide.service;

import TravelGuide.entity.Bilet;
import TravelGuide.entity.Plata;
import TravelGuide.entity.ProdusBilet;
import TravelGuide.entity.Utilizator;
import TravelGuide.repository.PlataRepository;
import TravelGuide.repository.ProdusBiletRepository;
import TravelGuide.repository.UtilizatorRepository;
import com.stripe.model.checkout.Session;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PlataService {

    private final PlataRepository plataRepository;
    private final UtilizatorRepository utilizatorRepository;
    private final ProdusBiletRepository produsRepository;
    private final BiletService biletService;

    public PlataService(
            PlataRepository plataRepository,
            UtilizatorRepository utilizatorRepository,
            ProdusBiletRepository produsRepository,
            BiletService biletService) {

        this.plataRepository = plataRepository;
        this.utilizatorRepository = utilizatorRepository;
        this.produsRepository = produsRepository;
        this.biletService = biletService;
    }

    @Transactional
    public Plata creeazaPlata(String email, Integer idProdus) {

        if (idProdus == null) {
            throw new IllegalArgumentException(
                    "Selectează un produs din catalog."
            );
        }

        Utilizator utilizator = utilizatorRepository
                .findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizatorul nu există."
                ));

        ProdusBilet produs = produsRepository.findById(idProdus)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Produsul selectat nu există."
                ));

        if (!produs.isActiv()
                || !produs.getOperator().isActiv()) {
            throw new IllegalArgumentException(
                    "Acest produs nu mai este disponibil."
            );
        }

        Plata plata = new Plata();
        plata.setUtilizator(utilizator);
        plata.setProdusBilet(produs);
        plata.setTipBilet(produs.getCategorie());
        plata.setSuma(produs.getPret());
        plata.setMoneda(produs.getMoneda());
        plata.setStatus("IN_ASTEPTARE");

        return plataRepository.save(plata);
    }

    @Transactional
    public void asociazaSesiunea(Integer idPlata, String sessionId) {

        Plata plata = plataRepository.findById(idPlata)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Plata nu există."
                ));

        plata.setStripeSessionId(sessionId);
        plataRepository.save(plata);
    }

    @Transactional
    public void confirmaPlata(Session session) {

        if (!"paid".equals(session.getPaymentStatus())) {
            throw new IllegalStateException(
                    "Plata nu este confirmată de Stripe."
            );
        }

        String plataIdText = session.getMetadata() == null
                ? null
                : session.getMetadata().get("plataId");

        if (plataIdText == null) {
            throw new IllegalArgumentException(
                    "Lipsește identificatorul plății."
            );
        }

        Integer plataId = Integer.valueOf(plataIdText);

        Plata plata = plataRepository.findById(plataId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Înregistrarea plății nu există."
                ));

        if (!session.getId().equals(plata.getStripeSessionId())) {
            throw new IllegalArgumentException(
                    "Sesiunea Stripe nu corespunde plății."
            );
        }

        if ("CONFIRMATA".equals(plata.getStatus())) {
            return;
        }

        long sumaAsteptata = plata.getSuma()
                .movePointRight(2)
                .longValueExact();

        if (session.getAmountTotal() == null
                || session.getAmountTotal() != sumaAsteptata
                || !plata.getMoneda().equalsIgnoreCase(session.getCurrency())) {
            throw new IllegalArgumentException(
                    "Suma sau moneda plății nu corespunde."
            );
        }

        ProdusBilet produs = plata.getProdusBilet();

        if (produs == null) {
            throw new IllegalStateException(
                    "Produsul asociat plății nu mai există."
            );
        }

        if (session.getPaymentIntent() != null) {
            plata.setStripePaymentIntentId(session.getPaymentIntent());
        }

        Bilet bilet = biletService.genereazaBilet(
                plata.getUtilizator().getEmail(),
                produs.getCategorie(),
                plata.getSuma(),
                produs.getDurataMinute(),
                produs.getNumarCalatorii(),
                produs
        );

        plata.setBilet(bilet);
        plata.setStatus("CONFIRMATA");
        plata.setDataConfirmarii(LocalDateTime.now());

        plataRepository.save(plata);
    }

    @Transactional
    public void marcheazaAnulata(String sessionId) {

        plataRepository.findByStripeSessionId(sessionId)
                .ifPresent(plata -> {
                    if ("IN_ASTEPTARE".equals(plata.getStatus())) {
                        plata.setStatus("ANULATA");
                        plataRepository.save(plata);
                    }
                });
    }

    @Transactional(readOnly = true)
    public Plata getPlata(String sessionId, String email) {

        Plata plata = plataRepository
                .findByStripeSessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Plata nu a fost găsită."
                ));

        if (!plata.getUtilizator().getEmail().equals(email)) {
            throw new SecurityException(
                    "Nu ai acces la această plată."
            );
        }

        return plata;
    }
}
