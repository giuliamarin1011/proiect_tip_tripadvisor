
package TravelGuide.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "fotografie_recenzie")
public class FotografieRecenzie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fotografie")
    private Integer idFotografie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_recenzie", nullable = false)
    private Recenzie recenzie;

    @Column(name = "nume_fisier", nullable = false, unique = true)
    private String numeFisier;

    @Column(name = "nume_original")
    private String numeOriginal;

    @Column(name = "tip_mime", nullable = false)
    private String tipMime;

    @Column(name = "dimensiune", nullable = false)
    private Long dimensiune;

    @Column(name = "data_incarcarii",
            insertable = false,
            updatable = false)
    private LocalDateTime dataIncarcarii;

    public FotografieRecenzie() {
    }

    public Integer getIdFotografie() {
        return idFotografie;
    }

    public void setIdFotografie(Integer idFotografie) {
        this.idFotografie = idFotografie;
    }

    public Recenzie getRecenzie() {
        return recenzie;
    }

    public void setRecenzie(Recenzie recenzie) {
        this.recenzie = recenzie;
    }

    public String getNumeFisier() {
        return numeFisier;
    }

    public void setNumeFisier(String numeFisier) {
        this.numeFisier = numeFisier;
    }

    public String getNumeOriginal() {
        return numeOriginal;
    }

    public void setNumeOriginal(String numeOriginal) {
        this.numeOriginal = numeOriginal;
    }

    public String getTipMime() {
        return tipMime;
    }

    public void setTipMime(String tipMime) {
        this.tipMime = tipMime;
    }

    public Long getDimensiune() {
        return dimensiune;
    }

    public void setDimensiune(Long dimensiune) {
        this.dimensiune = dimensiune;
    }

    public LocalDateTime getDataIncarcarii() {
        return dataIncarcarii;
    }

    public void setDataIncarcarii(LocalDateTime dataIncarcarii) {
        this.dataIncarcarii = dataIncarcarii;
    }
}
