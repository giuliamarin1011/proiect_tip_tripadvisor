
package TravelGuide.dto;

import java.util.ArrayList;
import java.util.List;

public class SegmentTransportDTO {

    private String mod;
    private String denumire;
    private String statiePlecare;
    private String statieSosire;
    private String durata;
    private String distanta;

    private Double latPlecare;
    private Double lonPlecare;
    private Double latSosire;
    private Double lonSosire;

    // Fiecare punct conține [latitudine, longitudine]
    private List<List<Double>> coordonate = new ArrayList<>();

    public SegmentTransportDTO() {
    }

    public String getMod() {
        return mod;
    }

    public void setMod(String mod) {
        this.mod = mod;
    }

    public String getDenumire() {
        return denumire;
    }

    public void setDenumire(String denumire) {
        this.denumire = denumire;
    }

    public String getStatiePlecare() {
        return statiePlecare;
    }

    public void setStatiePlecare(String statiePlecare) {
        this.statiePlecare = statiePlecare;
    }

    public String getStatieSosire() {
        return statieSosire;
    }

    public void setStatieSosire(String statieSosire) {
        this.statieSosire = statieSosire;
    }

    public String getDurata() {
        return durata;
    }

    public void setDurata(String durata) {
        this.durata = durata;
    }

    public String getDistanta() {
        return distanta;
    }

    public void setDistanta(String distanta) {
        this.distanta = distanta;
    }

    public Double getLatPlecare() {
        return latPlecare;
    }

    public void setLatPlecare(Double latPlecare) {
        this.latPlecare = latPlecare;
    }

    public Double getLonPlecare() {
        return lonPlecare;
    }

    public void setLonPlecare(Double lonPlecare) {
        this.lonPlecare = lonPlecare;
    }

    public Double getLatSosire() {
        return latSosire;
    }

    public void setLatSosire(Double latSosire) {
        this.latSosire = latSosire;
    }

    public Double getLonSosire() {
        return lonSosire;
    }

    public void setLonSosire(Double lonSosire) {
        this.lonSosire = lonSosire;
    }

    public List<List<Double>> getCoordonate() {
        return coordonate;
    }

    public void setCoordonate(List<List<Double>> coordonate) {
        this.coordonate = coordonate;
    }
}
