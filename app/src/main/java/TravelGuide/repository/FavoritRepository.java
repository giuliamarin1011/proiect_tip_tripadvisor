
package TravelGuide.repository;

import TravelGuide.entity.Favorit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoritRepository extends JpaRepository<Favorit, Integer> {

    List<Favorit> findByUtilizator_EmailOrderByDataAdaugariiDesc(String email);

    Optional<Favorit> findByUtilizator_EmailAndAtractie_IdAtractie(
            String email, Integer idAtractie);

    boolean existsByUtilizator_EmailAndAtractie_IdAtractie(
            String email, Integer idAtractie);

    void deleteByUtilizator_EmailAndAtractie_IdAtractie(
            String email, Integer idAtractie);
}
