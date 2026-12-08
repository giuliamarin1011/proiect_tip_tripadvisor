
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
import java.util.ArrayList;
import java.util.List;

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

        double[] coordinates = searchCoordinates(query);

        if (coordinates == null) {
            return false;
        }

        atractie.setLatitudine(coordinates[0]);
        atractie.setLongitudine(coordinates[1]);

        return true;
    }

    public boolean completeCoordinates(Oras oras) {

        if (oras == null ||
                oras.getNume() == null ||
                oras.getNume().isBlank()) {
            return false;
        }

        String judet = oras.getJudet() == null
                ? ""
                : oras.getJudet();

        String tara = oras.getTara() == null ||
                oras.getTara().isBlank()
                ? "Romania"
                : oras.getTara();

        List<String> parts = new ArrayList<>();
        parts.add(oras.getNume());

        if (!judet.isBlank()) {
            parts.add(judet);
        }

        parts.add(tara);

        double[] coordinates =
                searchCoordinates(String.join(", ", parts));

        if (coordinates == null) {
            return false;
        }

        oras.setLatitudine(coordinates[0]);
        oras.setLongitudine(coordinates[1]);

        return true;
    }

    // METODĂ NOUĂ: GEOCODAREA UNEI ADRESE INTRODUSE DE UTILIZATOR

    public double[] geocodeAddress(String address) {

        if (address == null || address.isBlank()) {
            return null;
        }

        return searchCoordinates(address.trim());
    }

    private double[] searchCoordinates(String query) {

        try {
            String encodedQuery = URLEncoder.encode(
                    query,
                    StandardCharsets.UTF_8
            );

            String url =
                    "https://nominatim.openstreetmap.org/search"
                            + "?format=jsonv2&limit=1&q="
                            + encodedQuery;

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
                return null;
            }

            JsonNode results =
                    objectMapper.readTree(response.body());

            if (results == null ||
                    !results.isArray() ||
                    results.isEmpty()) {
                return null;
            }

            JsonNode location = results.get(0);

            if (!location.hasNonNull("lat") ||
                    !location.hasNonNull("lon")) {
                return null;
            }

            double latitude = location.get("lat").asDouble();
            double longitude = location.get("lon").asDouble();

            if (latitude < -90 || latitude > 90 ||
                    longitude < -180 || longitude > 180) {
                return null;
            }

            return new double[]{latitude, longitude};

        } catch (Exception e) {

            System.err.println(
                    "Eroare la geocodare: " + e.getMessage()
            );

            return null;
        }
    }
}
