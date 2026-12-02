
package TravelGuide.service;

import TravelGuide.entity.Atractie;
import TravelGuide.entity.SugestieCalator;
import TravelGuide.entity.Utilizator;
import TravelGuide.repository.SugestieCalatorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SugestieCalatorService {

    private final SugestieCalatorRepository sugestieRepository;
    private final AtractieService atractieService;
    private final UtilizatorService utilizatorService;

    public SugestieCalatorService(
            SugestieCalatorRepository sugestieRepository,
            AtractieService atractieService,
            UtilizatorService utilizatorService) {

        this.sugestieRepository = sugestieRepository;
        this.atractieService = atractieService;
        this.utilizatorService = utilizatorService;
    }

    // Afiseaza sugestiile unei atractii
    @Transactional(readOnly = true)
    public List<SugestieCalator> getSugestiiByAtractie(Integer idAtractie) {

        return sugestieRepository
                .findByAtractie_IdAtractieOrderByDataPublicariiDesc(idAtractie);
    }

    // Adauga o sugestie sau avertizare
    @Transactional
    public SugestieCalator adaugaSugestie(
            Integer idAtractie,
            String email,
            String tip,
            String titlu,
            String continut) {

        if (!"SUGESTIE".equals(tip) && !"AVERTIZARE".equals(tip)) {
            throw new IllegalArgumentException("Tip de mesaj invalid.");
        }

        if (titlu == null || titlu.isBlank() || titlu.length() > 150) {
            throw new IllegalArgumentException("Titlul este obligatoriu și trebuie să aibă maximum 150 de caractere.");
        }

        if (continut == null || continut.isBlank()) {
            throw new IllegalArgumentException("Descrierea este obligatorie.");
        }

        Atractie atractie = atractieService.getAtractieById(idAtractie)
                .orElseThrow(() ->
                        new IllegalArgumentException("Atracția nu există."));

        Utilizator utilizator = utilizatorService
                .getUtilizatorByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Utilizatorul nu există."));

        SugestieCalator sugestie = new SugestieCalator();

        sugestie.setAtractie(atractie);
        sugestie.setUtilizator(utilizator);
        sugestie.setTip(tip);
        sugestie.setTitlu(titlu.trim());
        sugestie.setContinut(continut.trim());

        return sugestieRepository.save(sugestie);
    }

    // Sterge o sugestie
    @Transactional
    public void stergeSugestie(
            Integer idSugestie,
            String email,
            boolean administrator) {

        SugestieCalator sugestie = sugestieRepository.findById(idSugestie)
                .orElseThrow(() ->
                        new IllegalArgumentException("Sugestia nu există."));

        boolean esteAutorul =
                sugestie.getUtilizator().getEmail().equals(email);

        if (!administrator && !esteAutorul) {
            throw new SecurityException(
                    "Nu poți șterge sugestia altui utilizator."
            );
        }

        sugestieRepository.delete(sugestie);
    }
}
