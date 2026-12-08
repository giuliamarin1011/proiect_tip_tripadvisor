
package TravelGuide.dto;

import java.util.ArrayList;
import java.util.List;

public class RutaTransportDTO {

    private String durata;
    private String distanta;
    private String plecare;
    private String sosire;
    private List<String> pasi = new ArrayList<>();
    private List<String> mijloaceTransport = new ArrayList<>();
    private List<PunctRutaDTO> geometrie = new ArrayList<>();
    private List<PunctRutaDTO> statii = new ArrayList<>();

    public RutaTransportDTO() {
    }

    public String getDurata() { return durata; }
    public void setDurata(String durata) { this.durata = durata; }
    public String getDistanta() { return distanta; }
    public void setDistanta(String distanta) { this.distanta = distanta; }
    public String getPlecare() { return plecare; }
    public void setPlecare(String plecare) { this.plecare = plecare; }
    public String getSosire() { return sosire; }
    public void setSosire(String sosire) { this.sosire = sosire; }
    public List<String> getPasi() { return pasi; }
    public void setPasi(List<String> pasi) { this.pasi = pasi; }
    public List<String> getMijloaceTransport() { return mijloaceTransport; }
    public void setMijloaceTransport(List<String> mijloaceTransport) { this.mijloaceTransport = mijloaceTransport; }
    public List<PunctRutaDTO> getGeometrie() { return geometrie; }
    public void setGeometrie(List<PunctRutaDTO> geometrie) { this.geometrie = geometrie; }
    public List<PunctRutaDTO> getStatii() { return statii; }
    public void setStatii(List<PunctRutaDTO> statii) { this.statii = statii; }

    public static class PunctRutaDTO {
        private double latitudine;
        private double longitudine;
        private String nume;

        public PunctRutaDTO() {
        }

        public PunctRutaDTO(double latitudine, double longitudine, String nume) {
            this.latitudine = latitudine;
            this.longitudine = longitudine;
            this.nume = nume;
        }

        public double getLatitudine() { return latitudine; }
        public void setLatitudine(double latitudine) { this.latitudine = latitudine; }
        public double getLongitudine() { return longitudine; }
        public void setLongitudine(double longitudine) { this.longitudine = longitudine; }
        public String getNume() { return nume; }
        public void setNume(String nume) { this.nume = nume; }
    }
}
