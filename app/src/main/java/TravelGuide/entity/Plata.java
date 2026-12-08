
package TravelGuide.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "plata")
public class Plata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plata")
    private Integer idPlata;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilizator", nullable = false)
    private Utilizator utilizator;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_bilet", unique = true)
    private Bilet bilet;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_produs")
    private ProdusBilet produsBilet;

    public ProdusBilet getProdusBilet() {
        return produsBilet;
    }

    public void setProdusBilet(ProdusBilet produsBilet) {
        this.produsBilet = produsBilet;
    }

    @Column(name = "tip_bilet", nullable = false, length = 20)
    private String tipBilet;

    @Column(name = "suma", nullable = false, precision = 10, scale = 2)
    private BigDecimal suma;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda = "RON";

    @Column(name = "status", nullable = false, length = 20)
    private String status = "IN_ASTEPTARE";

    @Column(name = "stripe_session_id", unique = true, length = 150)
    private String stripeSessionId;

    @Column(name = "stripe_payment_intent_id", length = 150)
    private String stripePaymentIntentId;

    @Column(name = "data_crearii", insertable = false, updatable = false)
    private LocalDateTime dataCrearii;

    @Column(name = "data_confirmarii")
    private LocalDateTime dataConfirmarii;

    public Plata() {
    }

    public Integer getIdPlata() {
        return idPlata;
    }

    public void setIdPlata(Integer idPlata) {
        this.idPlata = idPlata;
    }

    public Utilizator getUtilizator() {
        return utilizator;
    }

    public void setUtilizator(Utilizator utilizator) {
        this.utilizator = utilizator;
    }

    public Bilet getBilet() {
        return bilet;
    }

    public void setBilet(Bilet bilet) {
        this.bilet = bilet;
    }

    public String getTipBilet() {
        return tipBilet;
    }

    public void setTipBilet(String tipBilet) {
        this.tipBilet = tipBilet;
    }

    public BigDecimal getSuma() {
        return suma;
    }

    public void setSuma(BigDecimal suma) {
        this.suma = suma;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStripeSessionId() {
        return stripeSessionId;
    }

    public void setStripeSessionId(String stripeSessionId) {
        this.stripeSessionId = stripeSessionId;
    }

    public String getStripePaymentIntentId() {
        return stripePaymentIntentId;
    }

    public void setStripePaymentIntentId(String stripePaymentIntentId) {
        this.stripePaymentIntentId = stripePaymentIntentId;
    }

    public LocalDateTime getDataCrearii() {
        return dataCrearii;
    }

    public void setDataCrearii(LocalDateTime dataCrearii) {
        this.dataCrearii = dataCrearii;
    }

    public LocalDateTime getDataConfirmarii() {
        return dataConfirmarii;
    }

    public void setDataConfirmarii(LocalDateTime dataConfirmarii) {
        this.dataConfirmarii = dataConfirmarii;
    }
}
