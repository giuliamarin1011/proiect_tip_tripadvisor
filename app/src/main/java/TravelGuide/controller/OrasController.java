package TravelGuide.controller;

import TravelGuide.entity.Oras;
import TravelGuide.entity.FotografieOras;
import TravelGuide.service.OrasService;
import TravelGuide.service.AtractieService;
import TravelGuide.service.FotografieOrasService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/orase")
public class OrasController {

    private final OrasService orasService;
    private final AtractieService atractieService;
    private final FotografieOrasService fotografieOrasService;

    public OrasController(
            OrasService orasService,
            AtractieService atractieService,
            FotografieOrasService fotografieOrasService) {

        this.orasService = orasService;
        this.atractieService = atractieService;
        this.fotografieOrasService = fotografieOrasService;
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin(Authentication authentication) {
        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    @GetMapping
    public String getAllOrase(Model model) {

        List<Oras> orase = orasService.getAllOrase();

        Map<Integer, FotografieOras> fotografiiCoperta =
                new HashMap<>();

        for (Oras oras : orase) {
            List<FotografieOras> fotografii =
                    fotografieOrasService.getFotografiiOras(
                            oras.getIdOras()
                    );

            if (!fotografii.isEmpty()) {
                fotografiiCoperta.put(
                        oras.getIdOras(),
                        fotografii.get(0)
                );
            }
        }

        model.addAttribute("orase", orase);
        model.addAttribute("fotografiiCoperta", fotografiiCoperta);

        return "orase/list";
    }

    @GetMapping("/{id}")
    public String detaliiOras(
            @PathVariable Integer id,
            Model model) {

        Oras oras = orasService.getOrasById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Oraș invalid: " + id));

        model.addAttribute("oras", oras);
        model.addAttribute(
                "atractii",
                atractieService.getAtractiiByOras(id)
        );
        model.addAttribute(
                "fotografii",
                fotografieOrasService.getFotografiiOras(id)
        );

        return "orase/detalii";
    }

    @GetMapping("/nou")
    public String showAddForm(Model model) {
        model.addAttribute("oras", new Oras());
        return "orase/form";
    }

    @PostMapping("/salveaza")
    public String saveOras(
            @Valid @ModelAttribute("oras") Oras oras,
            BindingResult bindingResult,
            @RequestParam(
                    value = "fotografii",
                    required = false
            ) MultipartFile[] fotografii,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "orase/form";
        }

        try {
            Oras orasSalvat = orasService.saveOras(oras);

            if (fotografii != null && fotografii.length > 0) {
                boolean existaFotografii = false;

                for (MultipartFile fotografie : fotografii) {
                    if (fotografie != null && !fotografie.isEmpty()) {
                        existaFotografii = true;
                        break;
                    }
                }

                if (existaFotografii) {
                    fotografieOrasService.adaugaFotografii(
                            orasSalvat.getIdOras(),
                            fotografii
                    );
                }
            }

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Orașul a fost salvat cu succes."
            );

            return "redirect:/orase";

        } catch (IllegalStateException | IllegalArgumentException e) {

            model.addAttribute("mesajEroare", e.getMessage());
            model.addAttribute("oras", oras);

            return "orase/form";
        }
    }

    @GetMapping("/editeaza/{id}")
    public String showEditForm(
            @PathVariable Integer id,
            Model model) {

        Oras oras = orasService.getOrasById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Oraș invalid: " + id));

        model.addAttribute("oras", oras);
        model.addAttribute(
                "fotografii",
                fotografieOrasService.getFotografiiOras(id)
        );

        return "orase/form";
    }

    @PostMapping("/sterge/{id}")
    public String deleteOras(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        try {
            fotografieOrasService.stergeToateFotografiile(id);
            orasService.deleteOras(id);

            redirectAttributes.addFlashAttribute(
                    "mesajSucces",
                    "Orașul a fost șters."
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "mesajEroare",
                    "Orașul nu a putut fi șters."
            );
        }

        return "redirect:/orase";
    }

    @PostMapping("/coordoneaza-toate")
    public String completeazaCoordonate(
            RedirectAttributes redirectAttributes) {

        String rezultat =
                orasService.completeazaCoordonateOrase();

        redirectAttributes.addFlashAttribute(
                "mesajSucces",
                rezultat
        );

        return "redirect:/orase";
    }
}