
package TravelGuide.controller;

import TravelGuide.service.UtilizatorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class InregistrareController {

    private final UtilizatorService utilizatorService;

    public InregistrareController(UtilizatorService utilizatorService) {
        this.utilizatorService = utilizatorService;
    }

    // Afiseaza formularul de inregistrare
    @GetMapping("/inregistrare")
    public String showRegistrationForm() {
        return "inregistrare";
    }

    // Proceseaza formularul
    @PostMapping("/inregistrare")
    public String registerUser(
            @RequestParam String nume,
            @RequestParam String email,
            @RequestParam String parola,
            @RequestParam String confirmareParola,
            Model model) {

        // Verificam daca toate campurile sunt completate
        if (nume.isBlank() || email.isBlank()
                || parola.isBlank() || confirmareParola.isBlank()) {

            model.addAttribute("eroare",
                    "Toate campurile sunt obligatorii.");

            return "inregistrare";
        }

        // Verificam lungimea parolei
        if (parola.length() < 8) {
            model.addAttribute("eroare",
                    "Parola trebuie sa aiba cel putin 8 caractere.");

            return "inregistrare";
        }

        // Verificam daca parolele coincid
        if (!parola.equals(confirmareParola)) {
            model.addAttribute("eroare",
                    "Parolele nu coincid.");

            return "inregistrare";
        }

        try {
            utilizatorService.inregistreazaUtilizator(
                    nume.trim(),
                    email.trim().toLowerCase(),
                    parola
            );

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            model.addAttribute("eroare", e.getMessage());

            return "inregistrare";
        }
    }
}
