
package TravelGuide.repository;

import TravelGuide.entity.ItinerariuAtractie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItinerariuAtractieRepository
        extends JpaRepository<ItinerariuAtractie, Integer> {

    List<ItinerariuAtractie>
    findByItinerariu_IdItinerariuOrderByPozitieAsc(
            Integer idItinerariu
    );

    Optional<ItinerariuAtractie>
    findByItinerariu_IdItinerariuAndAtractie_IdAtractie(
            Integer idItinerariu,
            Integer idAtractie
    );

    void deleteByItinerariu_IdItinerariuAndAtractie_IdAtractie(
            Integer idItinerariu,
            Integer idAtractie
    );

    void deleteByItinerariu_IdItinerariu(Integer idItinerariu);
}
