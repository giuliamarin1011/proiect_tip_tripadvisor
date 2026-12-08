
package TravelGuide.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "itinerariu_atractie",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_itinerariu_atractie",
                        columnNames = {"id_itinerariu", "id_atractie"}
                ),
                @UniqueConstraint(
                        name = "uk_itinerariu_pozitie",
                        columnNames = {"id_itinerariu", "pozitie"}
                )
        }
)
public class ItinerariuAtractie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_itinerariu_atractie")
    private Integer idItinerariuAtractie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_itinerariu", nullable = false)
    private Itinerariu itinerariu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_atractie", nullable = false)
    private Atractie atractie;

    @Column(name = "pozitie", nullable = false)
    private Integer pozitie;

    public ItinerariuAtractie() {
    }

    public Integer getIdItinerariuAtractie() {
        return idItinerariuAtractie;
    }

    public void setIdItinerariuAtractie(Integer idItinerariuAtractie) {
        this.idItinerariuAtractie = idItinerariuAtractie;
    }

    public Itinerariu getItinerariu() {
        return itinerariu;
    }

    public void setItinerariu(Itinerariu itinerariu) {
        this.itinerariu = itinerariu;
    }

    public Atractie getAtractie() {
        return atractie;
    }

    public void setAtractie(Atractie atractie) {
        this.atractie = atractie;
    }

    public Integer getPozitie() {
        return pozitie;
    }

    public void setPozitie(Integer pozitie) {
        this.pozitie = pozitie;
    }
}
