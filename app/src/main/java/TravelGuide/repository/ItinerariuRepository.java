
package TravelGuide.repository;

import TravelGuide.entity.Itinerariu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItinerariuRepository
        extends JpaRepository<Itinerariu, Integer> {

    List<Itinerariu> findByUtilizator_EmailOrderByDataCreariiDesc(
            String email
    );
}
