package ma.ens.security.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Contrôleur principal gérant les pages publiques.
 *
 * Les routes gérées ici :
 * - GET /        → Page d'accueil (publique)
 * - GET /login   → Page de connexion personnalisée
 */
@Controller
public class HomeController {

    /**
     * Page d'accueil publique.
     * Si l'utilisateur est déjà connecté, on lui affiche son prénom.
     *
     * @param model le modèle Thymeleaf pour passer des données à la vue
     * @param user  l'utilisateur connecté (null si non authentifié)
     */
    @GetMapping("/")
    public String index(Model model,
                        @AuthenticationPrincipal OAuth2User user) {
        if (user != null) {
            // L'utilisateur est connecté : on récupère son prénom
            String givenName = user.getAttribute("given_name");
            model.addAttribute("givenName", givenName != null ? givenName : "Utilisateur");
            model.addAttribute("connected", true);
        } else {
            model.addAttribute("connected", false);
        }
        return "index";
    }

    /**
     * Page de connexion personnalisée.
     *
     * @param error   présent dans l'URL si une erreur d'auth s'est produite
     * @param logout  présent dans l'URL si l'utilisateur vient de se déconnecter
     * @param model   le modèle Thymeleaf
     */
    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                        @RequestParam(value = "logout", required = false) String logout,
                        Model model) {

        if (error != null) {
            model.addAttribute("errorMsg", "Échec de la connexion. Veuillez réessayer.");
        }
        if (logout != null) {
            model.addAttribute("logoutMsg", "Vous avez été déconnecté avec succès.");
        }

        return "login";
    }
}