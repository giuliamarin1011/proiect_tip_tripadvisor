
package TravelGuide.repository;

import TravelGuide.entity.FotografieRecenzie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FotografieRecenzieRepository
        extends JpaRepository<FotografieRecenzie, Integer> {

    List<FotografieRecenzie>
    findByRecenzie_IdRecenzieOrderByDataIncarcariiAsc(
            Integer idRecenzie
    );

    List<FotografieRecenzie>
    findByRecenzie_Atractie_IdAtractieOrderByDataIncarcariiDesc(
            Integer idAtractie
    );

    long countByRecenzie_IdRecenzie(Integer idRecenzie);
}
