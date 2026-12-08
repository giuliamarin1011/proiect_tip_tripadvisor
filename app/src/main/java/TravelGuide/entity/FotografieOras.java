package TravelGuide.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "fotografie_oras")
public class FotografieOras {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fotografie")
    private Integer idFotografie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_oras", nullable = false)
    private Oras oras;

    @Column(name = "nume_fisier", nullable = false, length = 255)
    private String numeFisier;

    @Column(name = "cale_fisier", nullable = false, length = 500)
    private String caleFisier;

    @Column(name = "tip_continut", nullable = false, length = 100)
    private String tipContinut;

    @Column(name = "data_adaugarii", nullable = false)
    private LocalDateTime dataAdaugarii = LocalDateTime.now();

    public FotografieOras() {
    }

    public Integer getIdFotografie() {
        return idFotografie;
    }

    public void setIdFotografie(Integer idFotografie) {
        this.idFotografie = idFotografie;
    }

    public Oras getOras() {
        return oras;
    }

    public void setOras(Oras oras) {
        this.oras = oras;
    }

    public String getNumeFisier() {
        return numeFisier;
    }

    public void setNumeFisier(String numeFisier) {
        this.numeFisier = numeFisier;
    }

    public String getCaleFisier() {
        return caleFisier;
    }

    public void setCaleFisier(String caleFisier) {
        this.caleFisier = caleFisier;
    }

    public String getTipContinut() {
        return tipContinut;
    }

    public void setTipContinut(String tipContinut) {
        this.tipContinut = tipContinut;
    }

    public LocalDateTime getDataAdaugarii() {
        return dataAdaugarii;
    }

    public void setDataAdaugarii(LocalDateTime dataAdaugarii) {
        this.dataAdaugarii = dataAdaugarii;
    }
}