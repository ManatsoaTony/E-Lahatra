package mg.elahatra.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import mg.elahatra.config.AgentAuthInterceptor;
import mg.elahatra.dto.LigneVue;
import mg.elahatra.entity.Agent;
import mg.elahatra.entity.Signalement;
import mg.elahatra.enums.EtatFile;
import mg.elahatra.service.AgentService;
import mg.elahatra.service.FileAttenteService;
import mg.elahatra.service.LigneService;
import mg.elahatra.service.SignalementService;

@Controller
@RequestMapping("/agent")
public class AgentController {

    private static final int TENTATIVES_MAX = 5;
    private static final long VERROU_MS = 60_000L;
    private static final String SESSION_TENTATIVES = "loginTentatives";
    private static final String SESSION_VERROU = "loginVerrouJusqua";

    private final AgentService agentService;
    private final LigneService ligneService;
    private final FileAttenteService fileService;
    private final SignalementService signalementService;

    public AgentController(AgentService agentService, LigneService ligneService,
                           FileAttenteService fileService, SignalementService signalementService) {
        this.agentService = agentService;
        this.ligneService = ligneService;
        this.fileService = fileService;
        this.signalementService = signalementService;
    }

    // ---------- Authentification ----------
    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute(AgentAuthInterceptor.SESSION_AGENT) != null) {
            return "redirect:/agent/dashboard";
        }
        return "agent/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String identifiant,
                        @RequestParam String motDePasse,
                        HttpServletRequest request,
                        Model model) {
        HttpSession session = request.getSession();
        long maintenant = System.currentTimeMillis();

        Long verrou = (Long) session.getAttribute(SESSION_VERROU);
        if (verrou != null && verrou > maintenant) {
            long secondes = (verrou - maintenant + 999) / 1000;
            model.addAttribute("erreur", "Trop de tentatives. Réessayez dans " + secondes + " secondes.");
            return "agent/login";
        }

        Optional<Agent> agent = agentService.authentifier(identifiant.trim(), motDePasse);
        if (agent.isPresent()) {
            session.removeAttribute(SESSION_TENTATIVES);
            session.removeAttribute(SESSION_VERROU);
            request.changeSessionId(); // protège contre la fixation de session
            request.getSession().setAttribute(AgentAuthInterceptor.SESSION_AGENT, agent.get().getNom());
            return "redirect:/agent/dashboard";
        }

        int tentatives = session.getAttribute(SESSION_TENTATIVES) == null
                ? 1 : (Integer) session.getAttribute(SESSION_TENTATIVES) + 1;
        if (tentatives >= TENTATIVES_MAX) {
            session.setAttribute(SESSION_VERROU, maintenant + VERROU_MS);
            session.removeAttribute(SESSION_TENTATIVES);
        } else {
            session.setAttribute(SESSION_TENTATIVES, tentatives);
        }
        model.addAttribute("erreur", "Identifiant ou mot de passe incorrect.");
        return "agent/login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // ---------- Tableau de bord ----------
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        List<LigneVue> vues = ligneService.vues();
        model.addAttribute("agentNom", session.getAttribute(AgentAuthInterceptor.SESSION_AGENT));
        model.addAttribute("lignes", vues);
        model.addAttribute("totalAValider", vues.stream().mapToLong(LigneVue::getNbAValider).sum());
        model.addAttribute("totalAssistance", vues.stream().mapToLong(LigneVue::getNbAssistance).sum());
        model.addAttribute("filesEnCours", vues.stream().filter(LigneVue::isEnCours).count());
        return "agent/dashboard";
    }

    // ---------- Gestion d'une file ----------
    @GetMapping("/lignes/{id}")
    public String fileDetail(@PathVariable Long id, HttpSession session, Model model) {
        model.addAttribute("agentNom", session.getAttribute(AgentAuthInterceptor.SESSION_AGENT));
        model.addAttribute("vue", ligneService.vue(id));
        model.addAttribute("signalements", signalementService.parLigne(id));
        model.addAttribute("etats", EtatFile.values());
        return "agent/file-detail";
    }

    @PostMapping("/lignes/{id}/etat")
    public String changerEtat(@PathVariable Long id,
                              @RequestParam EtatFile etat,
                              RedirectAttributes ra) {
        fileService.changerEtat(id, etat);
        ra.addFlashAttribute("succes", "État de la file mis à jour : " + etat.getLibelle() + ".");
        return "redirect:/agent/lignes/" + id;
    }

    @PostMapping("/lignes/{id}/signalements/vider")
    public String vider(@PathVariable Long id, RedirectAttributes ra) {
        signalementService.vider(id);
        ra.addFlashAttribute("succes", "La liste des signalements a été vidée.");
        return "redirect:/agent/lignes/" + id;
    }

    @PostMapping("/signalements/{id}/confirmer")
    public String confirmer(@PathVariable Long id, RedirectAttributes ra) {
        Signalement s = signalementService.confirmer(id);
        ra.addFlashAttribute("succes", "Présence confirmée pour « " + s.getIdentifiantTemporaire() + " ».");
        return "redirect:/agent/lignes/" + s.getLigne().getId();
    }

    @PostMapping("/signalements/{id}/retirer")
    public String retirer(@PathVariable Long id, RedirectAttributes ra) {
        Long ligneId = signalementService.retirer(id);
        ra.addFlashAttribute("succes", "Le signalement a été retiré de la liste.");
        return "redirect:/agent/lignes/" + ligneId;
    }
}
