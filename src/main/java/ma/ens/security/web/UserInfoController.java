package ma.ens.security.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

/**
 * Contrôleur gérant les pages protégées (nécessitent une authentification).
 *
 * Routes gérées :
 * - GET /profile    → Profil de l'utilisateur connecté
 * - GET /dashboard  → Tableau de bord (feature bonus)
 */
@Controller
public class UserInfoController {

    /**
     * Page de profil utilisateur.
     * Extrait les informations du ID Token fourni par Google (OIDC).
     *
     * @param model le modèle Thymeleaf
     * @param user  l'utilisateur OAuth2 injecté par Spring Security
     */
    @GetMapping("/profile")
    public String profile(Model model,
                          @AuthenticationPrincipal OAuth2User user) {

        if (user == null) {
            // Sécurité supplémentaire : ne devrait pas arriver grâce à SecurityConfig
            return "redirect:/login";
        }

        // -- Informations de base (OpenID Connect claims) --
        model.addAttribute("fullName",   user.getAttribute("name"));
        model.addAttribute("firstName",  user.getAttribute("given_name"));
        model.addAttribute("lastName",   user.getAttribute("family_name"));
        model.addAttribute("email",      user.getAttribute("email"));
        model.addAttribute("picture",    user.getAttribute("picture"));
        model.addAttribute("locale",     user.getAttribute("locale"));

        // -- Informations techniques (pour affichage pédagogique) --
        // Affiche les autorités Spring Security (scopes accordés)
        model.addAttribute("authorities", user.getAuthorities());

        // Affiche tous les attributs bruts du token (utile pour comprendre OIDC)
        Map<String, Object> allAttributes = user.getAttributes();
        model.addAttribute("allAttributes", allAttributes);

        return "profile";
    }

    /**
     * Tableau de bord minimal (feature bonus).
     * Démontre qu'on peut avoir plusieurs pages protégées.
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model,
                            @AuthenticationPrincipal OAuth2User user) {

        model.addAttribute("userName", user.getAttribute("given_name"));
        model.addAttribute("email",    user.getAttribute("email"));
        return "dashboard";
    }
}