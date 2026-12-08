
package TravelGuide.service;

import TravelGuide.dto.MeteoDTO;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MeteoService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private final ConcurrentHashMap<String, CacheEntry> cache =
            new ConcurrentHashMap<>();

    private static final long CACHE_DURATION_MS = 10 * 60 * 1000;

    public MeteoService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        this.objectMapper = new ObjectMapper();
    }

    public MeteoDTO getMeteo(double latitudine, double longitudine) {

        String cacheKey = latitudine + "," + longitudine;

        CacheEntry cached = cache.get(cacheKey);

        if (cached != null &&
                System.currentTimeMillis() - cached.timestamp < CACHE_DURATION_MS) {
            return cached.meteo;
        }

        try {
            String url = "https://api.open-meteo.com/v1/forecast"
                    + "?latitude=" + latitudine
                    + "&longitude=" + longitudine
                    + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m"
                    + "&daily=weather_code,temperature_2m_max,temperature_2m_min"
                    + "&timezone=auto"
                    + "&forecast_days=3";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                        "Serviciul meteo a returnat codul HTTP "
                                + response.statusCode()
                );
            }

            JsonNode root = objectMapper.readTree(response.body());

            JsonNode current = root.path("current");

            if (current.isMissingNode() || current.isEmpty()) {
                throw new IllegalStateException(
                        "Nu au fost primite datele meteo actuale."
                );
            }

            MeteoDTO meteo = new MeteoDTO();

            meteo.setTemperatura(
                    current.path("temperature_2m").asDouble()
            );

            meteo.setTemperaturaResimtita(
                    current.path("apparent_temperature").asDouble()
            );

            meteo.setUmiditate(
                    current.path("relative_humidity_2m").asInt()
            );

            meteo.setVitezaVant(
                    current.path("wind_speed_10m").asDouble()
            );

            int codVreme = current.path("weather_code").asInt();

            meteo.setConditii(getDescriereVreme(codVreme));
            meteo.setPictograma(getPictograma(codVreme));

            List<MeteoDTO.ZiPrognoza> prognoza = new ArrayList<>();

            JsonNode daily = root.path("daily");

            JsonNode date = daily.path("time");
            JsonNode temperaturiMaxime = daily.path("temperature_2m_max");
            JsonNode temperaturiMinime = daily.path("temperature_2m_min");
            JsonNode coduriVreme = daily.path("weather_code");

            for (int i = 0; i < date.size(); i++) {

                MeteoDTO.ZiPrognoza zi = new MeteoDTO.ZiPrognoza();

                int cod = coduriVreme.get(i).asInt();

                zi.setData(date.get(i).asString());
                zi.setTemperaturaMaxima(temperaturiMaxime.get(i).asDouble());
                zi.setTemperaturaMinima(temperaturiMinime.get(i).asDouble());
                zi.setConditii(getDescriereVreme(cod));
                zi.setPictograma(getPictograma(cod));

                prognoza.add(zi);
            }

            meteo.setPrognoza(prognoza);

            cache.put(cacheKey, new CacheEntry(
                    meteo,
                    System.currentTimeMillis()
            ));

            return meteo;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Solicitarea meteo a fost întreruptă."
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Nu s-au putut obține datele meteo: " + e.getMessage(),
                    e
            );
        }
    }

    private String getDescriereVreme(int cod) {

        return switch (cod) {
            case 0 -> "Cer senin";
            case 1 -> "Predominant senin";
            case 2 -> "Parțial noros";
            case 3 -> "Noros";
            case 45, 48 -> "Ceață";
            case 51, 53, 55 -> "Burniță";
            case 56, 57 -> "Burniță înghețată";
            case 61, 63, 65 -> "Ploaie";
            case 66, 67 -> "Ploaie înghețată";
            case 71, 73, 75 -> "Ninsoare";
            case 77 -> "Fulgi de zăpadă";
            case 80, 81, 82 -> "Averse de ploaie";
            case 85, 86 -> "Averse de ninsoare";
            case 95 -> "Furtună";
            case 96, 99 -> "Furtună cu grindină";
            default -> "Condiții meteo variabile";
        };
    }

    private String getPictograma(int cod) {

        return switch (cod) {
            case 0 -> "☀️";
            case 1 -> "🌤️";
            case 2 -> "⛅";
            case 3 -> "☁️";
            case 45, 48 -> "🌫️";
            case 51, 53, 55, 56, 57 -> "🌦️";
            case 61, 63, 65, 66, 67 -> "🌧️";
            case 71, 73, 75, 77, 85, 86 -> "❄️";
            case 80, 81, 82 -> "🌧️";
            case 95, 96, 99 -> "⛈️";
            default -> "🌡️";
        };
    }

    private static class CacheEntry {
        private final MeteoDTO meteo;
        private final long timestamp;

        private CacheEntry(MeteoDTO meteo, long timestamp) {
            this.meteo = meteo;
            this.timestamp = timestamp;
        }
    }
}
