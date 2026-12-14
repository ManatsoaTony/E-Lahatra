package mg.elahatra.config;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Protège l'espace agent : redirige vers la page de connexion si aucune session agent. */
public class AgentAuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_AGENT = "agentConnecte";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SESSION_AGENT) != null) {
            return true;
        }
        response.sendRedirect(request.getContextPath() + "/agent/login");
        return false;
    }
}
