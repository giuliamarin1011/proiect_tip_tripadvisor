
package TravelGuide.controller;

import TravelGuide.service.PasswordResetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/parola-uitata")
    public String paginaParolaUitata() {
        return "parola-uitata";
    }

    @PostMapping("/parola-uitata")
    public String solicitaResetare(
            @RequestParam String email,
            Model model) {

        if (email == null || email.isBlank()) {
            model.addAttribute("eroare", "Introdu adresa de email.");
            return "parola-uitata";
        }

        try {
            passwordResetService.trimiteEmailResetare(
                    email.trim().toLowerCase()
            );

            model.addAttribute(
                    "mesaj",
                    "Dacă adresa este asociată unui cont, vei primi un email cu instrucțiunile de resetare."
            );

        } catch (Exception e) {
            model.addAttribute(
                    "eroare",
                    "Emailul nu a putut fi trimis momentan. Încearcă din nou."
            );
        }

        return "parola-uitata";
    }

    @GetMapping("/resetare-parola")
    public String paginaResetare(
            @RequestParam String token,
            Model model) {

        model.addAttribute("token", token);
        return "resetare-parola";
    }

    @PostMapping("/resetare-parola")
    public String reseteazaParola(
            @RequestParam String token,
            @RequestParam String parola,
            @RequestParam String confirmareParola,
            Model model) {

        model.addAttribute("token", token);

        if (parola == null || parola.length() < 8) {
            model.addAttribute(
                    "eroare",
                    "Parola trebuie să aibă cel puțin 8 caractere."
            );
            return "resetare-parola";
        }

        if (!parola.equals(confirmareParola)) {
            model.addAttribute("eroare", "Parolele nu coincid.");
            return "resetare-parola";
        }

        boolean succes = passwordResetService.reseteazaParola(
                token,
                parola
        );

        if (!succes) {
            model.addAttribute(
                    "eroare",
                    "Linkul de resetare este invalid sau a expirat. Solicită unul nou."
            );
            return "resetare-parola";
        }

        return "redirect:/login?resetSuccess";
    }
}
