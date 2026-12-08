
package TravelGuide.service;

import TravelGuide.entity.Atractie;
import TravelGuide.entity.Favorit;
import TravelGuide.entity.Utilizator;
import TravelGuide.repository.AtractieRepository;
import TravelGuide.repository.FavoritRepository;
import TravelGuide.repository.UtilizatorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoritService {

    private final FavoritRepository favoritRepository;
    private final UtilizatorRepository utilizatorRepository;
    private final AtractieRepository atractieRepository;

    public FavoritService(
            FavoritRepository favoritRepository,
            UtilizatorRepository utilizatorRepository,
            AtractieRepository atractieRepository) {
        this.favoritRepository = favoritRepository;
        this.utilizatorRepository = utilizatorRepository;
        this.atractieRepository = atractieRepository;
    }

    @Transactional
    public void adaugaFavorit(String email, Integer idAtractie) {

        if (favoritRepository.existsByUtilizator_EmailAndAtractie_IdAtractie(
                email, idAtractie)) {
            return;
        }

        Utilizator utilizator = utilizatorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilizatorul nu există."));

        Atractie atractie = atractieRepository.findById(idAtractie)
                .orElseThrow(() -> new RuntimeException("Atracția nu există."));

        Favorit favorit = new Favorit();
        favorit.setUtilizator(utilizator);
        favorit.setAtractie(atractie);

        favoritRepository.save(favorit);
    }

    @Transactional
    public void eliminaFavorit(String email, Integer idAtractie) {
        favoritRepository.deleteByUtilizator_EmailAndAtractie_IdAtractie(
                email, idAtractie);
    }

    @Transactional(readOnly = true)
    public List<Favorit> getFavorite(String email) {
        return favoritRepository
                .findByUtilizator_EmailOrderByDataAdaugariiDesc(email);
    }

    @Transactional(readOnly = true)
    public boolean esteFavorit(String email, Integer idAtractie) {
        return favoritRepository
                .existsByUtilizator_EmailAndAtractie_IdAtractie(
                        email, idAtractie);
    }
}
