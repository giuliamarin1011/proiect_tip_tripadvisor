
package TravelGuide.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produs_bilet")
public class ProdusBilet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_produs")
    private Integer idProdus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_operator", nullable = false)
    private OperatorTransport operator;

    @Column(name = "denumire", nullable = false, length = 150)
    private String denumire;

    @Column(name = "tip_mijloc", length = 80)
    private String tipMijloc;

    @Column(name = "categorie", nullable = false, length = 80)
    private String categorie;

    @Column(name = "descriere", length = 1000)
    private String descriere;

    @Column(name = "pret", nullable = false, precision = 10, scale = 2)
    private BigDecimal pret;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda = "RON";

    @Column(name = "durata_minute", nullable = false)
    private Integer durataMinute = 90;

    @Column(name = "numar_calatorii", nullable = false)
    private Integer numarCalatorii = 1;

    @Column(name = "activ", nullable = false)
    private boolean activ = true;

    public ProdusBilet() {
    }

    public Integer getIdProdus() {
        return idProdus;
    }

    public void setIdProdus(Integer idProdus) {
        this.idProdus = idProdus;
    }

    public OperatorTransport getOperator() {
        return operator;
    }

    public void setOperator(OperatorTransport operator) {
        this.operator = operator;
    }

    public String getDenumire() {
        return denumire;
    }

    public void setDenumire(String denumire) {
        this.denumire = denumire;
    }

    public String getTipMijloc() {
        return tipMijloc;
    }

    public void setTipMijloc(String tipMijloc) {
        this.tipMijloc = tipMijloc;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    public BigDecimal getPret() {
        return pret;
    }

    public void setPret(BigDecimal pret) {
        this.pret = pret;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    public Integer getDurataMinute() {
        return durataMinute;
    }

    public void setDurataMinute(Integer durataMinute) {
        this.durataMinute = durataMinute;
    }

    public Integer getNumarCalatorii() {
        return numarCalatorii;
    }

    public void setNumarCalatorii(Integer numarCalatorii) {
        this.numarCalatorii = numarCalatorii;
    }

    public boolean isActiv() {
        return activ;
    }

    public void setActiv(boolean activ) {
        this.activ = activ;
    }
}
