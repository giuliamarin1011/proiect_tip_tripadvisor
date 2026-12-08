
package TravelGuide.repository;

import TravelGuide.entity.Bilet;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BiletRepository extends JpaRepository<Bilet, Integer> {

    List<Bilet> findByUtilizator_IdUtilizatorOrderByDataCreariiDesc(
            Integer idUtilizator
    );

    Optional<Bilet> findByCodUnic(String codUnic);

    boolean existsByCodUnic(String codUnic);

    List<Bilet> findByStatusOrderByDataCreariiDesc(String status);

    List<Bilet> findAllByOrderByDataCreariiDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Bilet b WHERE b.codUnic = :codUnic")
    Optional<Bilet> findByCodUnicForUpdate(
            @Param("codUnic") String codUnic
    );
}
