package mg.elahatra.controller;

import java.time.Duration;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import mg.elahatra.dto.SignalementForm;
import mg.elahatra.entity.Signalement;
import mg.elahatra.enums.EtatFile;
import mg.elahatra.exception.OperationInvalideException;
import mg.elahatra.service.LigneService;
import mg.elahatra.service.SignalementService;

@Controller
@RequestMapping("/lignes")
public class PassagerController {

    static final String COOKIE_JETON = "elahatra_passager";

    private final LigneService ligneService;
    private final SignalementService signalementService;

    public PassagerController(LigneService ligneService, SignalementService signalementService) {
        this.ligneService = ligneService;
        this.signalementService = signalementService;
    }

    @GetMapping
    public String lignes(Model model) {
        model.addAttribute("lignes", ligneService.vues());
        model.addAttribute("etats", EtatFile.values());
        return "passager/lignes";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id,
                         @CookieValue(name = COOKIE_JETON, required = false) String jeton,
                         Model model) {
        preparer(model, id, jeton);
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new SignalementForm());
        }
        return "passager/ligne-detail";
    }

    @PostMapping("/{id}/signaler")
    public String signaler(@PathVariable Long id,
                           @Valid @ModelAttribute("form") SignalementForm form,
                           BindingResult result,
                           @CookieValue(name = COOKIE_JETON, required = false) String cookie,
                           HttpServletResponse response,
                           Model model,
                           RedirectAttributes ra) {
        if (result.hasErrors()) {
            preparer(model, id, cookie);
            return "passager/ligne-detail";
        }
        String jeton = jetonValide(cookie) ? cookie : creerJeton(response);
        try {
            Signalement s = signalementService.signaler(id, form, jeton);
            ra.addFlashAttribute("succes",
                    "Signalement enregistré. Présentez votre code " + s.getCode() + " à l'agent pour validation. "
                    + "Ce n'est pas une réservation : restez dans la file de votre ligne.");
        } catch (OperationInvalideException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/lignes/" + id;
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id,
                          @CookieValue(name = COOKIE_JETON, required = false) String jeton,
                          RedirectAttributes ra) {
        try {
            signalementService.annuler(id, jeton);
            ra.addFlashAttribute("succes", "Votre signalement a été annulé.");
        } catch (OperationInvalideException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/lignes/" + id;
    }

    private void preparer(Model model, Long id, String jeton) {
        model.addAttribute("vue", ligneService.vue(id));
        model.addAttribute("monSignalement", signalementService.mien(id, jeton).orElse(null));
    }

    private static boolean jetonValide(String jeton) {
        return jeton != null && jeton.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    }

    /** Jeton anonyme (sans donnée personnelle), conservé 12 h dans un cookie non accessible au JavaScript. */
    private static String creerJeton(HttpServletResponse response) {
        String jeton = UUID.randomUUID().toString();
        ResponseCookie cookie = ResponseCookie.from(COOKIE_JETON, jeton)
                .httpOnly(true).sameSite("Lax").path("/").maxAge(Duration.ofHours(12)).build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return jeton;
    }
}
