
package TravelGuide.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "itinerariu")
public class Itinerariu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_itinerariu")
    private Integer idItinerariu;

    @Column(name = "nume", nullable = false, length = 150)
    private String nume;

    @Column(name = "descriere", columnDefinition = "TEXT")
    private String descriere;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilizator", nullable = false)
    private Utilizator utilizator;

    @Column(name = "data_crearii",
            insertable = false,
            updatable = false)
    private LocalDateTime dataCrearii;

    public Itinerariu() {
    }

    public Integer getIdItinerariu() {
        return idItinerariu;
    }

    public void setIdItinerariu(Integer idItinerariu) {
        this.idItinerariu = idItinerariu;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    public Utilizator getUtilizator() {
        return utilizator;
    }

    public void setUtilizator(Utilizator utilizator) {
        this.utilizator = utilizator;
    }

    public LocalDateTime getDataCrearii() {
        return dataCrearii;
    }

    public void setDataCrearii(LocalDateTime dataCrearii) {
        this.dataCrearii = dataCrearii;
    }
}
