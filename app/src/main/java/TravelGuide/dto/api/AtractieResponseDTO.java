package TravelGuide.dto.api;

import TravelGuide.entity.Atractie;
import java.math.BigDecimal;

public record AtractieResponseDTO(
        Integer id,
        String nume,
        String descriere,
        String adresa,
        Integer idOras,
        String numeOras,
        String program,
        Double latitudine,
        Double longitudine,
        BigDecimal pretIntrare
) {
    public static AtractieResponseDTO from(Atractie atractie) {
        Integer idOras = null;
        String numeOras = null;

        if (atractie.getOras() != null) {
            idOras = atractie.getOras().getIdOras();
            numeOras = atractie.getOras().getNume();
        }

        return new AtractieResponseDTO(
                atractie.getIdAtractie(),
                atractie.getNume(),
                atractie.getDescriere(),
                atractie.getAdresa(),
                idOras,
                numeOras,
                atractie.getProgram(),
                atractie.getLatitudine(),
                atractie.getLongitudine(),
                atractie.getPretIntrare()
        );
    }
}