package TravelGuide.dto.api;

public record AuthResponse(
        String token,
        String tip,
        Integer idUtilizator,
        String nume,
        String email
) {
}