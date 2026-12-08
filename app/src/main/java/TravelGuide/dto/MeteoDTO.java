
package TravelGuide.dto;

import java.util.List;

public class MeteoDTO {

    private double temperatura;
    private double temperaturaResimtita;
    private int umiditate;
    private double vitezaVant;
    private String conditii;
    private String pictograma;
    private List<ZiPrognoza> prognoza;

    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public double getTemperaturaResimtita() {
        return temperaturaResimtita;
    }

    public void setTemperaturaResimtita(double temperaturaResimtita) {
        this.temperaturaResimtita = temperaturaResimtita;
    }

    public int getUmiditate() {
        return umiditate;
    }

    public void setUmiditate(int umiditate) {
        this.umiditate = umiditate;
    }

    public double getVitezaVant() {
        return vitezaVant;
    }

    public void setVitezaVant(double vitezaVant) {
        this.vitezaVant = vitezaVant;
    }

    public String getConditii() {
        return conditii;
    }

    public void setConditii(String conditii) {
        this.conditii = conditii;
    }

    public String getPictograma() {
        return pictograma;
    }

    public void setPictograma(String pictograma) {
        this.pictograma = pictograma;
    }

    public List<ZiPrognoza> getPrognoza() {
        return prognoza;
    }

    public void setPrognoza(List<ZiPrognoza> prognoza) {
        this.prognoza = prognoza;
    }

    public static class ZiPrognoza {

        private String data;
        private double temperaturaMinima;
        private double temperaturaMaxima;
        private String conditii;
        private String pictograma;

        public String getData() {
            return data;
        }

        public void setData(String data) {
            this.data = data;
        }

        public double getTemperaturaMinima() {
            return temperaturaMinima;
        }

        public void setTemperaturaMinima(double temperaturaMinima) {
            this.temperaturaMinima = temperaturaMinima;
        }

        public double getTemperaturaMaxima() {
            return temperaturaMaxima;
        }

        public void setTemperaturaMaxima(double temperaturaMaxima) {
            this.temperaturaMaxima = temperaturaMaxima;
        }

        public String getConditii() {
            return conditii;
        }

        public void setConditii(String conditii) {
            this.conditii = conditii;
        }

        public String getPictograma() {
            return pictograma;
        }

        public void setPictograma(String pictograma) {
            this.pictograma = pictograma;
        }
    }
}
