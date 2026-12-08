
package TravelGuide.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "favorit",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"id_utilizator", "id_atractie"}
        )
)
public class Favorit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_favorit")
    private Integer idFavorit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilizator", nullable = false)
    private Utilizator utilizator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_atractie", nullable = false)
    private Atractie atractie;

    @Column(name = "data_adaugarii")
    private LocalDateTime dataAdaugarii = LocalDateTime.now();

    public Favorit() {
    }

    public Integer getIdFavorit() {
        return idFavorit;
    }

    public void setIdFavorit(Integer idFavorit) {
        this.idFavorit = idFavorit;
    }

    public Utilizator getUtilizator() {
        return utilizator;
    }

    public void setUtilizator(Utilizator utilizator) {
        this.utilizator = utilizator;
    }

    public Atractie getAtractie() {
        return atractie;
    }

    public void setAtractie(Atractie atractie) {
        this.atractie = atractie;
    }

    public LocalDateTime getDataAdaugarii() {
        return dataAdaugarii;
    }

    public void setDataAdaugarii(LocalDateTime dataAdaugarii) {
        this.dataAdaugarii = dataAdaugarii;
    }
}
