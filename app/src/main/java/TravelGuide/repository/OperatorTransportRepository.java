
package TravelGuide.repository;

import TravelGuide.entity.OperatorTransport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OperatorTransportRepository
        extends JpaRepository<OperatorTransport, Integer> {

    List<OperatorTransport> findAllByOrderByOras_NumeAscNumeAsc();

    List<OperatorTransport> findByActivTrueOrderByOras_NumeAscNumeAsc();
}
