
package TravelGuide.service;

import TravelGuide.dto.RutaTransportDTO;
import TravelGuide.dto.RutaTransportDTO.PunctRutaDTO;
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
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class TransportPublicService {

    private static final String API_URL =
            "https://api.transitous.org/api/v6/plan";

    private static final ZoneId ZONA_ROMANIA =
            ZoneId.of("Europe/Bucharest");

    private static final DateTimeFormatter FORMAT_ORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final DateTimeFormatter FORMAT_DATA =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public TransportPublicService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        this.objectMapper = new ObjectMapper();
    }

    public List<RutaTransportDTO> cautaRute(
            double latPlecare,
            double lonPlecare,
            double latDestinatie,
            double lonDestinatie) throws Exception {

        valideazaCoordonate(latPlecare, lonPlecare);
        valideazaCoordonate(latDestinatie, lonDestinatie);

        String plecare = latPlecare + "," + lonPlecare;
        String destinatie = latDestinatie + "," + lonDestinatie;

        String url = API_URL
                + "?fromPlace=" + encode(plecare)
                + "&toPlace=" + encode(destinatie)
                + "&transitModes=TRANSIT"
                + "&directModes=WALK"
                + "&numItineraries=5"
                + "&maxItineraries=5"
                + "&detailedLegs=true"
                + "&detailedTransfers=true"
                + "&language=ro";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .header("User-Agent", "TravelGuide/1.0")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Eroare Transitous. Cod HTTP: "
                            + response.statusCode()
            );
        }

        JsonNode root = objectMapper.readTree(response.body());
        JsonNode itineraries = root.path("itineraries");

        List<RutaTransportDTO> rezultate = new ArrayList<>();

        if (!itineraries.isArray()) {
            return rezultate;
        }

        for (JsonNode itinerary : itineraries) {

            RutaTransportDTO ruta = new RutaTransportDTO();

            int durataSecunde =
                    itinerary.path("duration").asInt(0);

            ruta.setDurata(formateazaDurata(durataSecunde));

            ruta.setPlecare(
                    formateazaDataOra(
                            itinerary.path("startTime").asString("")
                    )
            );

            ruta.setSosire(
                    formateazaDataOra(
                            itinerary.path("endTime").asString("")
                    )
            );

            List<String> pasi = new ArrayList<>();
            List<String> mijloace = new ArrayList<>();

            List<PunctRutaDTO> geometrie = new ArrayList<>();
            List<PunctRutaDTO> statii = new ArrayList<>();

            double distantaTotalaMetri = 0;
            boolean toateSegmenteleAuDistanta = true;
            boolean existaSegmente = false;

            JsonNode legs = itinerary.path("legs");

            if (legs.isArray()) {

                for (JsonNode leg : legs) {

                    existaSegmente = true;

                    String mod = leg.path("mode").asString("");

                    String numeLinie =
                            leg.path("displayName").asString("");

                    if (numeLinie.isBlank()) {
                        numeLinie =
                                leg.path("routeShortName").asString("");
                    }

                    if (numeLinie.isBlank()) {
                        numeLinie =
                                leg.path("routeLongName").asString("");
                    }

                    JsonNode from = leg.path("from");
                    JsonNode to = leg.path("to");

                    String statiePlecare =
                            from.path("name").asString("Punct de plecare");

                    String statieSosire =
                            to.path("name").asString("Punct de sosire");

                    int durataSegmentSecunde =
                            leg.path("duration").asInt(0);

                    String durataSegment =
                            formateazaDurata(durataSegmentSecunde);

                    String descriere;

                    if ("WALK".equalsIgnoreCase(mod)
                            || "FOOT".equalsIgnoreCase(mod)) {

                        descriere = "Mers pe jos: "
                                + statiePlecare
                                + " → "
                                + statieSosire;

                    } else {

                        String mijloc = numeLinie.isBlank()
                                ? traduceMijloc(mod)
                                : numeLinie;

                        descriere = mijloc
                                + ": "
                                + statiePlecare
                                + " → "
                                + statieSosire;

                        if (!mijloace.contains(mijloc)) {
                            mijloace.add(mijloc);
                        }
                    }

                    pasi.add(
                            descriere + " · " + durataSegment
                    );

                    adaugaStatie(statii, from);
                    adaugaStatie(statii, to);

                    adaugaStatiiIntermediare(
                            statii,
                            leg.path("intermediateStops")
                    );

                    // Extragem coordonatele segmentului.
                    double latStart = citesteCoordonata(from, "lat");
                    double lonStart = citesteCoordonata(from, "lon");

                    double latEnd = citesteCoordonata(to, "lat");
                    double lonEnd = citesteCoordonata(to, "lon");

                    // Decodăm geometria folosind coordonatele
                    // de plecare și sosire pentru verificare.
                    List<PunctRutaDTO> geometrieSegment =
                            decodeGeometrie(
                                    leg.path("legGeometry"),
                                    latStart,
                                    lonStart,
                                    latEnd,
                                    lonEnd
                            );

                    geometrie.addAll(geometrieSegment);

                    // Încercăm mai întâi distanța furnizată de API.
                    double distantaSegment =
                            citesteDistantaApi(leg.path("distance"));

                    // Dacă API-ul nu furnizează distanța,
                    // o calculăm pe baza geometriei.
                    if (distantaSegment <= 0) {

                        distantaSegment =
                                calculeazaDistanta(geometrieSegment);
                    }

                    if (distantaSegment > 0) {

                        distantaTotalaMetri += distantaSegment;

                    } else {

                        toateSegmenteleAuDistanta = false;
                    }
                }
            }

            ruta.setPasi(pasi);
            ruta.setMijloaceTransport(mijloace);
            ruta.setGeometrie(geometrie);
            ruta.setStatii(statii);

            if (existaSegmente
                    && toateSegmenteleAuDistanta
                    && distantaTotalaMetri > 0) {

                ruta.setDistanta(
                        String.format(
                                Locale.forLanguageTag("ro-RO"),
                                "%.1f km",
                                distantaTotalaMetri / 1000.0
                        )
                );

            } else {

                ruta.setDistanta("Parțial indisponibilă");
            }

            rezultate.add(ruta);
        }

        return rezultate;
    }

    // --------------------------------------------------
    // FORMATARE DURATA
    // --------------------------------------------------

    private String formateazaDurata(int secunde) {

        if (secunde <= 0) {
            return "Durată indisponibilă";
        }

        int minuteTotale =
                (int) Math.ceil(secunde / 60.0);

        int ore = minuteTotale / 60;
        int minute = minuteTotale % 60;

        if (ore > 0 && minute > 0) {
            return ore + " h "
                    + String.format("%02d", minute)
                    + " min";
        }

        if (ore > 0) {
            return ore + " h";
        }

        return minute + " min";
    }

    // --------------------------------------------------
    // FORMATARE DATA SI ORA
    // --------------------------------------------------

    private String formateazaDataOra(String valoare) {

        if (valoare == null || valoare.isBlank()) {
            return "Indisponibilă";
        }

        try {

            Instant instant = Instant.parse(valoare);

            var dataLocala =
                    instant.atZone(ZONA_ROMANIA);

            return dataLocala.format(FORMAT_ORA)
                    + " · "
                    + dataLocala.format(FORMAT_DATA);

        } catch (Exception e) {
            return valoare;
        }
    }

    // --------------------------------------------------
    // TRADUCERE MIJLOACE DE TRANSPORT
    // --------------------------------------------------

    private String traduceMijloc(String mod) {

        if (mod == null || mod.isBlank()) {
            return "Transport public";
        }

        return switch (mod.toUpperCase(Locale.ROOT)) {

            case "BUS" -> "Autobuz";
            case "RAIL" -> "Tren";
            case "SUBWAY" -> "Metrou";
            case "TRAM" -> "Tramvai";
            case "FERRY" -> "Feribot";
            case "WALK", "FOOT" -> "Mers pe jos";

            default -> mod;
        };
    }

    // --------------------------------------------------
    // DISTANTA FURNIZATA DE API
    // --------------------------------------------------

    private double citesteDistantaApi(JsonNode nod) {

        if (nod == null || nod.isMissingNode()
                || nod.isNull() || !nod.isNumber()) {
            return 0;
        }

        double distanta = nod.asDouble(0);

        if (!Double.isFinite(distanta) || distanta <= 0) {
            return 0;
        }

        // Câmpul distance din răspunsul Transitous
        // este interpretat în metri.
        return distanta;
    }

    // --------------------------------------------------
    // STATII
    // --------------------------------------------------

    private void adaugaStatie(
            List<PunctRutaDTO> statii,
            JsonNode statie) {

        if (statie == null || statie.isMissingNode()) {
            return;
        }

        double lat = citesteCoordonata(statie, "lat");
        double lon = citesteCoordonata(statie, "lon");

        if (!coordonateValide(lat, lon)) {
            return;
        }

        String nume =
                statie.path("name").asString("Stație");

        statii.add(
                new PunctRutaDTO(lat, lon, nume)
        );
    }

    private void adaugaStatiiIntermediare(
            List<PunctRutaDTO> statii,
            JsonNode nod) {

        if (nod == null || !nod.isArray()) {
            return;
        }

        for (JsonNode statie : nod) {
            adaugaStatie(statii, statie);
        }
    }

    private double citesteCoordonata(
            JsonNode nod,
            String camp) {

        if (nod == null || nod.isMissingNode()) {
            return Double.NaN;
        }

        JsonNode valoare = nod.path(camp);

        if (!valoare.isNumber()) {
            return Double.NaN;
        }

        return valoare.asDouble();
    }

    // --------------------------------------------------
    // DECODARE GEOMETRIE
    // --------------------------------------------------

    private List<PunctRutaDTO> decodeGeometrie(
            JsonNode legGeometry,
            double latStart,
            double lonStart,
            double latEnd,
            double lonEnd) {

        List<PunctRutaDTO> rezultat = new ArrayList<>();

        if (legGeometry == null || legGeometry.isMissingNode()) {
            return rezultat;
        }

        String encoded =
                legGeometry.path("points").asString("");

        if (encoded.isBlank()) {
            return rezultat;
        }

        // Dacă API-ul furnizează precizia explicit,
        // o folosim. Altfel verificăm variantele 5 și 6.
        int precision =
                legGeometry.path("precision").asInt(0);

        if (precision == 5 || precision == 6) {

            rezultat = decodePolyline(encoded, precision);

        } else {

            List<PunctRutaDTO> varianta5 =
                    decodePolyline(encoded, 5);

            List<PunctRutaDTO> varianta6 =
                    decodePolyline(encoded, 6);

            double eroare5 = calculeazaEroareCapete(
                    varianta5,
                    latStart,
                    lonStart,
                    latEnd,
                    lonEnd
            );

            double eroare6 = calculeazaEroareCapete(
                    varianta6,
                    latStart,
                    lonStart,
                    latEnd,
                    lonEnd
            );

            rezultat = eroare5 <= eroare6
                    ? varianta5
                    : varianta6;
        }

        // Nu folosim o geometrie care nu se potrivește
        // cu punctele de plecare și sosire.
        double eroare = calculeazaEroareCapete(
                rezultat,
                latStart,
                lonStart,
                latEnd,
                lonEnd
        );

        if (!Double.isFinite(eroare) || eroare > 10000) {
            return new ArrayList<>();
        }

        return rezultat;
    }

    private List<PunctRutaDTO> decodePolyline(
            String encoded,
            int precision) {

        List<PunctRutaDTO> puncte = new ArrayList<>();

        try {

            int index = 0;
            int lat = 0;
            int lon = 0;

            double factor = Math.pow(10, precision);

            while (index < encoded.length()) {

                int[] latResult =
                        decodeValue(encoded, index);

                lat += latResult[0];
                index = latResult[1];

                int[] lonResult =
                        decodeValue(encoded, index);

                lon += lonResult[0];
                index = lonResult[1];

                double latitude = lat / factor;
                double longitude = lon / factor;

                if (!coordonateValide(latitude, longitude)) {
                    return new ArrayList<>();
                }

                puncte.add(
                        new PunctRutaDTO(
                                latitude,
                                longitude,
                                null
                        )
                );
            }

        } catch (Exception e) {
            return new ArrayList<>();
        }

        return puncte;
    }

    private int[] decodeValue(
            String encoded,
            int index) {

        int result = 0;
        int shift = 0;
        int b;

        do {

            if (index >= encoded.length()) {
                throw new IllegalArgumentException(
                        "Geometrie polyline invalidă."
                );
            }

            b = encoded.charAt(index++) - 63;

            result |= (b & 0x1f) << shift;

            shift += 5;

            if (shift > 30) {
                throw new IllegalArgumentException(
                        "Valoare polyline invalidă."
                );
            }

        } while (b >= 0x20);

        int value = (result & 1) != 0
                ? ~(result >> 1)
                : (result >> 1);

        return new int[]{value, index};
    }

    // --------------------------------------------------
    // VERIFICARE PRECIZIE GEOMETRIE
    // --------------------------------------------------

    private double calculeazaEroareCapete(
            List<PunctRutaDTO> puncte,
            double latStart,
            double lonStart,
            double latEnd,
            double lonEnd) {

        if (puncte == null || puncte.size() < 2
                || !coordonateValide(latStart, lonStart)
                || !coordonateValide(latEnd, lonEnd)) {

            return Double.MAX_VALUE;
        }

        PunctRutaDTO primul = puncte.get(0);
        PunctRutaDTO ultimul =
                puncte.get(puncte.size() - 1);

        double eroareStart = distantaIntrePuncte(
                latStart,
                lonStart,
                primul.getLatitudine(),
                primul.getLongitudine()
        );

        double eroareEnd = distantaIntrePuncte(
                latEnd,
                lonEnd,
                ultimul.getLatitudine(),
                ultimul.getLongitudine()
        );

        // Verificăm și orientarea inversă a geometriei.
        double eroareStartInvers = distantaIntrePuncte(
                latStart,
                lonStart,
                ultimul.getLatitudine(),
                ultimul.getLongitudine()
        );

        double eroareEndInvers = distantaIntrePuncte(
                latEnd,
                lonEnd,
                primul.getLatitudine(),
                primul.getLongitudine()
        );

        return Math.min(
                eroareStart + eroareEnd,
                eroareStartInvers + eroareEndInvers
        );
    }

    // --------------------------------------------------
    // CALCUL DISTANTA GEOMETRIE
    // --------------------------------------------------

    private double calculeazaDistanta(
            List<PunctRutaDTO> puncte) {

        if (puncte == null || puncte.size() < 2) {
            return 0;
        }

        double total = 0;

        for (int i = 1; i < puncte.size(); i++) {

            PunctRutaDTO p1 = puncte.get(i - 1);
            PunctRutaDTO p2 = puncte.get(i);

            total += distantaIntrePuncte(
                    p1.getLatitudine(),
                    p1.getLongitudine(),
                    p2.getLatitudine(),
                    p2.getLongitudine()
            );
        }

        return total;
    }

    private double distantaIntrePuncte(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        final double R = 6371000;

        double latRad1 = Math.toRadians(lat1);
        double latRad2 = Math.toRadians(lat2);

        double diferentaLat =
                Math.toRadians(lat2 - lat1);

        double diferentaLon =
                Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(diferentaLat / 2)
                        * Math.sin(diferentaLat / 2)
                        + Math.cos(latRad1)
                        * Math.cos(latRad2)
                        * Math.sin(diferentaLon / 2)
                        * Math.sin(diferentaLon / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return R * c;
    }

    // --------------------------------------------------
    // VALIDARE COORDONATE
    // --------------------------------------------------

    private boolean coordonateValide(
            double latitudine,
            double longitudine) {

        return Double.isFinite(latitudine)
                && Double.isFinite(longitudine)
                && latitudine >= -90
                && latitudine <= 90
                && longitudine >= -180
                && longitudine <= 180;
    }

    private void valideazaCoordonate(
            double latitudine,
            double longitudine) {

        if (!coordonateValide(latitudine, longitudine)) {
            throw new IllegalArgumentException(
                    "Coordonate GPS invalide."
            );
        }
    }

    private String encode(String valoare) {

        return URLEncoder.encode(
                valoare,
                StandardCharsets.UTF_8
        );
    }
}
