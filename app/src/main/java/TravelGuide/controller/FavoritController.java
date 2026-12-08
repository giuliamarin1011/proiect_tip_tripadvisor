
package TravelGuide.controller;

import TravelGuide.service.FavoritService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/favorite")
public class FavoritController {

    private final FavoritService favoritService;

    public FavoritController(FavoritService favoritService) {
        this.favoritService = favoritService;
    }

    @GetMapping
    public String paginaFavorite(Authentication authentication, Model model) {

        String email = authentication.getName();

        model.addAttribute("favorite",
                favoritService.getFavorite(email));

        model.addAttribute("isUser", true);
        model.addAttribute("isAdmin", authentication.getAuthorities()
                .stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));

        return "favorite";
    }

    @PostMapping("/adauga/{idAtractie}")
    public String adaugaFavorit(
            @PathVariable Integer idAtractie,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        favoritService.adaugaFavorit(authentication.getName(), idAtractie);

        redirectAttributes.addFlashAttribute(
                "mesajSucces", "Atracția a fost adăugată la favorite!");

        return "redirect:/atractii/detalii/" + idAtractie;
    }

    @PostMapping("/elimina/{idAtractie}")
    public String eliminaFavorit(
            @PathVariable Integer idAtractie,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        favoritService.eliminaFavorit(authentication.getName(), idAtractie);

        redirectAttributes.addFlashAttribute(
                "mesajSucces", "Atracția a fost eliminată din favorite!");

        return "redirect:/favorite";
    }
}
