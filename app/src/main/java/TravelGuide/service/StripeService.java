
package TravelGuide.service;

import TravelGuide.entity.Plata;
import TravelGuide.entity.ProdusBilet;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StripeService {

    @Value("${stripe.secret-key}")
    private String secretKey;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public Session creeazaSesiunePlata(Plata plata)
            throws StripeException {

        Stripe.apiKey = secretKey;

        long sumaInBani = plata.getSuma()
                .movePointRight(2)
                .longValueExact();

        ProdusBilet produs = plata.getProdusBilet();

        if (produs == null) {
            throw new IllegalStateException(
                    "Plata nu are un produs asociat."
            );
        }

        String denumire = produs.getDenumire();

        String descriere = produs.getOperator().getNume()
                + " - "
                + produs.getOperator().getOras().getNume()
                + " - "
                + produs.getNumarCalatorii()
                + " călătorii";

        Map<String, Object> productData = Map.of(
                "name", denumire,
                "description", descriere
        );

        Map<String, Object> priceData = Map.of(
                "currency", plata.getMoneda().toLowerCase(),
                "unit_amount", sumaInBani,
                "product_data", productData
        );

        Map<String, Object> lineItem = Map.of(
                "price_data", priceData,
                "quantity", 1
        );

        Map<String, String> metadata = Map.of(
                "plataId", plata.getIdPlata().toString(),
                "tipBilet", plata.getTipBilet(),
                "produsId", produs.getIdProdus().toString()
        );

        Map<String, Object> params = Map.of(
                "mode", "payment",
                "allowed_payment_method_types", List.of("card"),
                "line_items", List.of(lineItem),
                "client_reference_id", plata.getIdPlata().toString(),
                "metadata", metadata,
                "success_url", baseUrl
                        + "/plati/succes?session_id={CHECKOUT_SESSION_ID}",
                "cancel_url", baseUrl + "/plati/anulata"
        );

        return Session.create(params);
    }
}
