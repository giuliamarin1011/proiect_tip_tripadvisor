package TravelGuide.dto.api;

import TravelGuide.entity.Oras;

public record OrasResponseDTO(
        Integer id,
        String nume,
        String judet,
        String tara,
        String descriere,
        Double latitudine,
        Double longitudine
) {
    public static OrasResponseDTO from(Oras oras) {
        return new OrasResponseDTO(
                oras.getIdOras(),
                oras.getNume(),
                oras.getJudet(),
                oras.getTara(),
                oras.getDescriere(),
                oras.getLatitudine(),
                oras.getLongitudine()
        );
    }
}
