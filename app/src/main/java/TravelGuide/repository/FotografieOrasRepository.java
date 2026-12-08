package TravelGuide.repository;

import TravelGuide.entity.FotografieOras;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FotografieOrasRepository
        extends JpaRepository<FotografieOras, Integer> {

    List<FotografieOras> findByOras_IdOrasOrderByDataAdaugariiDesc(
            Integer idOras
    );

    List<FotografieOras> findByOras_IdOras(Integer idOras);
}