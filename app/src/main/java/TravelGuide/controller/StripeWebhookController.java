
package TravelGuide.controller;

import TravelGuide.service.PlataService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/plati")
public class StripeWebhookController {

    private static final Logger logger =
            LoggerFactory.getLogger(StripeWebhookController.class);

    private final PlataService plataService;

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    public StripeWebhookController(PlataService plataService) {
        this.plataService = plataService;
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> webhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String signature) {

        Event event;

        // Verificarea semnaturii Stripe
        try {
            event = Webhook.constructEvent(
                    payload,
                    signature,
                    webhookSecret
            );

        } catch (SignatureVerificationException e) {
            logger.error("Semnatura Stripe invalida.", e);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Semnatura Stripe invalida.");
        } catch (Exception e) {
            logger.error("Eveniment Stripe invalid.", e);

            return ResponseEntity.badRequest()
                    .body("Eveniment invalid.");
        }

        // Procesam confirmarea platii
        if ("checkout.session.completed".equals(event.getType())) {

            StripeObject stripeObject;

            try {
                stripeObject = event.getDataObjectDeserializer()
                        .deserializeUnsafe();

            } catch (Exception e) {
                logger.error("Nu s-a putut deserializa sesiunea Stripe.", e);

                return ResponseEntity.badRequest()
                        .body("Datele sesiunii nu au putut fi citite.");
            }

            if (!(stripeObject instanceof Session)) {
                logger.error("Obiectul primit nu este o sesiune Checkout.");

                return ResponseEntity.badRequest()
                        .body("Obiectul primit nu este o sesiune Checkout.");
            }

            try {
                Session session = (Session) stripeObject;

                plataService.confirmaPlata(session);

                logger.info("Plata Stripe confirmata. Session ID: {}",
                        session.getId());

            } catch (Exception e) {
                logger.error("Eroare la procesarea platii Stripe.", e);

                return ResponseEntity.status(
                        HttpStatus.INTERNAL_SERVER_ERROR
                ).body("Plata nu a putut fi procesata.");
            }
        }

        return ResponseEntity.ok("Eveniment procesat.");
    }
}
