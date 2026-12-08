
package TravelGuide.service;

import TravelGuide.entity.OperatorTransport;
import TravelGuide.entity.Oras;
import TravelGuide.entity.ProdusBilet;
import TravelGuide.repository.OperatorTransportRepository;
import TravelGuide.repository.OrasRepository;
import TravelGuide.repository.ProdusBiletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CatalogTransportService {

    private final OperatorTransportRepository operatorRepository;
    private final ProdusBiletRepository produsRepository;
    private final OrasRepository orasRepository;

    public CatalogTransportService(
            OperatorTransportRepository operatorRepository,
            ProdusBiletRepository produsRepository,
            OrasRepository orasRepository) {

        this.operatorRepository = operatorRepository;
        this.produsRepository = produsRepository;
        this.orasRepository = orasRepository;
    }

    @Transactional(readOnly = true)
    public List<ProdusBilet> getProduseActive() {
        return produsRepository
                .findByActivTrueOrderByOperator_Oras_NumeAscDenumireAsc();
    }

    @Transactional(readOnly = true)
    public List<ProdusBilet> getToateProdusele() {
        return produsRepository
                .findAllByOrderByOperator_Oras_NumeAscDenumireAsc();
    }

    @Transactional(readOnly = true)
    public List<OperatorTransport> getOperatori() {
        return operatorRepository.findAllByOrderByOras_NumeAscNumeAsc();
    }

    @Transactional(readOnly = true)
    public List<Oras> getOrase() {
        return orasRepository.findAll();
    }

    @Transactional
    public OperatorTransport adaugaOperator(
            Integer idOras,
            String nume,
            String siteWeb,
            String descriere) {

        if (idOras == null || nume == null || nume.isBlank()) {
            throw new IllegalArgumentException(
                    "Orașul și numele operatorului sunt obligatorii."
            );
        }

        Oras oras = orasRepository.findById(idOras)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Orașul selectat nu există."
                ));

        OperatorTransport operator = new OperatorTransport();
        operator.setOras(oras);
        operator.setNume(nume.trim());
        operator.setSiteWeb(siteWeb);
        operator.setDescriere(descriere);
        operator.setActiv(true);

        return operatorRepository.save(operator);
    }

    @Transactional
    public ProdusBilet adaugaProdus(
            Integer idOperator,
            String denumire,
            String tipMijloc,
            String categorie,
            String descriere,
            BigDecimal pret,
            String moneda,
            Integer durataMinute,
            Integer numarCalatorii) {

        if (idOperator == null) {
            throw new IllegalArgumentException(
                    "Selectează operatorul."
            );
        }

        if (denumire == null || denumire.isBlank()) {
            throw new IllegalArgumentException(
                    "Denumirea produsului este obligatorie."
            );
        }

        if (categorie == null || categorie.isBlank()) {
            throw new IllegalArgumentException(
                    "Categoria biletului este obligatorie."
            );
        }

        if (pret == null || pret.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Prețul trebuie să fie mai mare decât zero."
            );
        }

        if (durataMinute == null || durataMinute <= 0) {
            throw new IllegalArgumentException(
                    "Durata trebuie să fie mai mare decât zero."
            );
        }

        if (numarCalatorii == null || numarCalatorii <= 0) {
            throw new IllegalArgumentException(
                    "Numărul de călătorii trebuie să fie mai mare decât zero."
            );
        }

        OperatorTransport operator = operatorRepository
                .findById(idOperator)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Operatorul selectat nu există."
                ));

        ProdusBilet produs = new ProdusBilet();
        produs.setOperator(operator);
        produs.setDenumire(denumire.trim());
        produs.setTipMijloc(tipMijloc);
        produs.setCategorie(categorie.trim());
        produs.setDescriere(descriere);
        produs.setPret(pret);
        produs.setMoneda(
                moneda == null || moneda.isBlank()
                        ? "RON"
                        : moneda.trim().toUpperCase()
        );
        produs.setDurataMinute(durataMinute);
        produs.setNumarCalatorii(numarCalatorii);
        produs.setActiv(true);

        return produsRepository.save(produs);
    }

    @Transactional
    public void schimbaDisponibilitatea(Integer idProdus) {
        ProdusBilet produs = produsRepository.findById(idProdus)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Produsul nu există."
                ));

        produs.setActiv(!produs.isActiv());
        produsRepository.save(produs);
    }
}
