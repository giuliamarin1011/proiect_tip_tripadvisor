
package TravelGuide.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sugestie_calator")
public class SugestieCalator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sugestie")
    private Integer idSugestie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_atractie", nullable = false)
    private Atractie atractie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilizator", nullable = false)
    private Utilizator utilizator;

    @Column(name = "tip", nullable = false, length = 20)
    private String tip;

    @Column(name = "titlu", nullable = false, length = 150)
    private String titlu;

    @Column(name = "continut", nullable = false, columnDefinition = "TEXT")
    private String continut;

    @Column(name = "data_publicarii",
            insertable = false,
            updatable = false)
    private LocalDateTime dataPublicarii;

    public SugestieCalator() {
    }

    public Integer getIdSugestie() {
        return idSugestie;
    }

    public void setIdSugestie(Integer idSugestie) {
        this.idSugestie = idSugestie;
    }

    public Atractie getAtractie() {
        return atractie;
    }

    public void setAtractie(Atractie atractie) {
        this.atractie = atractie;
    }

    public Utilizator getUtilizator() {
        return utilizator;
    }

    public void setUtilizator(Utilizator utilizator) {
        this.utilizator = utilizator;
    }

    public String getTip() {
        return tip;
    }

    public void setTip(String tip) {
        this.tip = tip;
    }

    public String getTitlu() {
        return titlu;
    }

    public void setTitlu(String titlu) {
        this.titlu = titlu;
    }

    public String getContinut() {
        return continut;
    }

    public void setContinut(String continut) {
        this.continut = continut;
    }

    public LocalDateTime getDataPublicarii() {
        return dataPublicarii;
    }

    public void setDataPublicarii(LocalDateTime dataPublicarii) {
        this.dataPublicarii = dataPublicarii;
    }
}
