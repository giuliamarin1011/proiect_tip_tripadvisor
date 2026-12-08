
package TravelGuide.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bilet")
public class Bilet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bilet")
    private Integer idBilet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilizator", nullable = false)
    private Utilizator utilizator;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_produs")
    private ProdusBilet produsBilet;

    public ProdusBilet getProdusBilet() {
        return produsBilet;
    }

    public void setProdusBilet(ProdusBilet produsBilet) {
        this.produsBilet = produsBilet;
    }

    @Column(name = "cod_unic", nullable = false, unique = true, length = 100)
    private String codUnic;

    @Column(name = "tip_bilet", nullable = false, length = 50)
    private String tipBilet;

    @Column(name = "pret", nullable = false, precision = 10, scale = 2)
    private BigDecimal pret;

    @Column(name = "durata_minute", nullable = false)
    private Integer durataMinute;

    @Column(name = "numar_calatorii_total", nullable = false)
    private Integer numarCalatoriiTotal;

    @Column(name = "calatorii_ramase", nullable = false)
    private Integer calatoriiRamase;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "GENERAT";

    // Data cumpărării biletului
    @Column(name = "data_crearii", nullable = false, updatable = false)
    private LocalDateTime dataCrearii;

    // Data primei scanări
    @Column(name = "data_activarii")
    private LocalDateTime dataActivarii;

    // Expirarea celor 90 de minute
    @Column(name = "data_expirarii")
    private LocalDateTime dataExpirarii;

    // Ultima validare
    @Column(name = "data_validarii")
    private LocalDateTime dataValidarii;

    // Ultima scanare
    @Column(name = "data_ultimei_scanari")
    private LocalDateTime dataUltimeiScanari;

    public Bilet() {
    }

    @PrePersist
    public void laSalvare() {
        if (dataCrearii == null) {
            dataCrearii = LocalDateTime.now();
        }
    }

    public Integer getIdBilet() {
        return idBilet;
    }

    public void setIdBilet(Integer idBilet) {
        this.idBilet = idBilet;
    }

    public Utilizator getUtilizator() {
        return utilizator;
    }

    public void setUtilizator(Utilizator utilizator) {
        this.utilizator = utilizator;
    }

    public String getCodUnic() {
        return codUnic;
    }

    public void setCodUnic(String codUnic) {
        this.codUnic = codUnic;
    }

    public String getTipBilet() {
        return tipBilet;
    }

    public void setTipBilet(String tipBilet) {
        this.tipBilet = tipBilet;
    }

    public BigDecimal getPret() {
        return pret;
    }

    public void setPret(BigDecimal pret) {
        this.pret = pret;
    }

    public Integer getDurataMinute() {
        return durataMinute;
    }

    public void setDurataMinute(Integer durataMinute) {
        this.durataMinute = durataMinute;
    }

    public Integer getNumarCalatoriiTotal() {
        return numarCalatoriiTotal;
    }

    public void setNumarCalatoriiTotal(Integer numarCalatoriiTotal) {
        this.numarCalatoriiTotal = numarCalatoriiTotal;
    }

    public Integer getCalatoriiRamase() {
        return calatoriiRamase;
    }

    public void setCalatoriiRamase(Integer calatoriiRamase) {
        this.calatoriiRamase = calatoriiRamase;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getDataCrearii() {
        return dataCrearii;
    }

    public void setDataCrearii(LocalDateTime dataCrearii) {
        this.dataCrearii = dataCrearii;
    }

    public LocalDateTime getDataActivarii() {
        return dataActivarii;
    }

    public void setDataActivarii(LocalDateTime dataActivarii) {
        this.dataActivarii = dataActivarii;
    }

    public LocalDateTime getDataExpirarii() {
        return dataExpirarii;
    }

    public void setDataExpirarii(LocalDateTime dataExpirarii) {
        this.dataExpirarii = dataExpirarii;
    }

    public LocalDateTime getDataValidarii() {
        return dataValidarii;
    }

    public void setDataValidarii(LocalDateTime dataValidarii) {
        this.dataValidarii = dataValidarii;
    }

    public LocalDateTime getDataUltimeiScanari() {
        return dataUltimeiScanari;
    }

    public void setDataUltimeiScanari(LocalDateTime dataUltimeiScanari) {
        this.dataUltimeiScanari = dataUltimeiScanari;
    }
}
