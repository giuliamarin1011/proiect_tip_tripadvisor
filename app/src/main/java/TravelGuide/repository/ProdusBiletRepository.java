
package TravelGuide.repository;

import TravelGuide.entity.ProdusBilet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProdusBiletRepository
        extends JpaRepository<ProdusBilet, Integer> {

    List<ProdusBilet> findByActivTrueOrderByOperator_Oras_NumeAscDenumireAsc();

    List<ProdusBilet> findAllByOrderByOperator_Oras_NumeAscDenumireAsc();

    List<ProdusBilet> findByOperator_IdOperatorAndActivTrue(Integer idOperator);
}
