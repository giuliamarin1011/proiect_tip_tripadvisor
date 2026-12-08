
package TravelGuide.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "operator_transport")
public class OperatorTransport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_operator")
    private Integer idOperator;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_oras", nullable = false)
    private Oras oras;

    @Column(name = "nume", nullable = false, length = 150)
    private String nume;

    @Column(name = "site_web", length = 500)
    private String siteWeb;

    @Column(name = "descriere", length = 1000)
    private String descriere;

    @Column(name = "activ", nullable = false)
    private boolean activ = true;

    public OperatorTransport() {
    }

    public Integer getIdOperator() {
        return idOperator;
    }

    public void setIdOperator(Integer idOperator) {
        this.idOperator = idOperator;
    }

    public Oras getOras() {
        return oras;
    }

    public void setOras(Oras oras) {
        this.oras = oras;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getSiteWeb() {
        return siteWeb;
    }

    public void setSiteWeb(String siteWeb) {
        this.siteWeb = siteWeb;
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    public boolean isActiv() {
        return activ;
    }

    public void setActiv(boolean activ) {
        this.activ = activ;
    }
}
