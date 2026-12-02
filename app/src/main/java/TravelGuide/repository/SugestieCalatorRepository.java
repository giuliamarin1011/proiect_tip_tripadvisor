
package TravelGuide.repository;

import TravelGuide.entity.SugestieCalator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SugestieCalatorRepository
        extends JpaRepository<SugestieCalator, Integer> {

    List<SugestieCalator>
    findByAtractie_IdAtractieOrderByDataPublicariiDesc(Integer idAtractie);

}
