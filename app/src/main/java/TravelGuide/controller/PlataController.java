
package TravelGuide.controller;

import TravelGuide.entity.Plata;
import TravelGuide.service.PlataService;
import TravelGuide.service.StripeService;
import com.stripe.model.checkout.Session;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/plati")
public class PlataController {

    private final PlataService plataService;
    private final StripeService stripeService;

    public PlataController(
            PlataService plataService,
            StripeService stripeService) {

        this.plataService = plataService;
        this.stripeService = stripeService;
    }

    @PostMapping("/checkout")
    public String checkout(
            @RequestParam Integer idProdus,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            Plata plata = plataService.creeazaPlata(
                    authentication.getName(),
                    idProdus
            );

            Session session =
                    stripeService.creeazaSesiunePlata(plata);

            plataService.asociazaSesiunea(
                    plata.getIdPlata(),
                    session.getId()
            );

            if (session.getUrl() == null || session.getUrl().isBlank()) {
                throw new IllegalStateException(
                        "Stripe nu a returnat adresa paginii de plată."
                );
            }

            return "redirect:" + session.getUrl();

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    e.getMessage()
            );

        } catch (Exception e) {
            e.printStackTrace();

            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    "Nu am putut iniția plata. Verifică serviciul de plată."
            );
        }

        return "redirect:/bilete/mele";
    }

    @GetMapping("/succes")
    public String plataSucces(
            @RequestParam("session_id") String sessionId,
            Authentication authentication,
            Model model) {

        try {
            Plata plata = plataService.getPlata(
                    sessionId,
                    authentication.getName()
            );

            model.addAttribute("plata", plata);
            return "plata-succes";

        } catch (SecurityException e) {
            return "redirect:/access-denied";

        } catch (IllegalArgumentException e) {
            return "redirect:/bilete/mele";
        }
    }

    @GetMapping("/anulata")
    public String plataAnulata() {
        return "plata-anulata";
    }
}
