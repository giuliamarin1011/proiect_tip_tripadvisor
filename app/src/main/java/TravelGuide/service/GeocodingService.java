
package TravelGuide.service;

import TravelGuide.entity.Atractie;
import TravelGuide.entity.Oras;

import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
public class GeocodingService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GeocodingService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        this.objectMapper = new ObjectMapper();
    }

    public boolean completeCoordinates(Atractie atractie) {

        if (atractie.getAdresa() == null ||
                atractie.getAdresa().isBlank() ||
                atractie.getOras() == null) {
            return false;
        }

        Oras oras = atractie.getOras();

        String tara = oras.getTara() == null
                ? "Romania"
                : oras.getTara();

        String judet = oras.getJudet() == null
                ? ""
                : oras.getJudet();

        String query = String.join(", ",
                atractie.getAdresa(),
                oras.getNume(),
                judet,
                tara
        );

        try {
            String encodedQuery = URLEncoder.encode(
                    query,
                    StandardCharsets.UTF_8
            );

            String url = "https://nominatim.openstreetmap.org/search"
                    + "?format=jsonv2&limit=1&q=" + encodedQuery;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("User-Agent", "TravelGuide/1.0")
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                return false;
            }

            JsonNode results = objectMapper.readTree(response.body());

            if (results == null ||
                    !results.isArray() ||
                    results.isEmpty()) {
                return false;
            }

            JsonNode location = results.get(0);

            if (!location.hasNonNull("lat") ||
                    !location.hasNonNull("lon")) {
                return false;
            }

            double latitude = location.get("lat").asDouble();
            double longitude = location.get("lon").asDouble();

            if (latitude < -90 || latitude > 90 ||
                    longitude < -180 || longitude > 180) {
                return false;
            }

            atractie.setLatitudine(latitude);
            atractie.setLongitudine(longitude);

            return true;

        } catch (Exception e) {
            System.err.println(
                    "Eroare la identificarea adresei: "
                            + e.getMessage()
            );

            return false;
        }
    }
}
