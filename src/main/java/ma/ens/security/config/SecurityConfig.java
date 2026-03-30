package ma.ens.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import java.io.IOException;

/**
 * Configuration centrale de Spring Security pour ce projet.
 *
 * Cette classe définit :
 * - Les règles d'accès aux URLs (qui peut accéder à quoi)
 * - L'activation du flux OAuth2 (login via Google / Keycloak)
 * - La gestion de la déconnexion (logout propre)
 * - La gestion des erreurs d'authentification
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Point d'entrée principal de la configuration de sécurité.
     * Spring Security construit une chaîne de filtres HTTP à partir de ce bean.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // --------------------------------------------------------
                // 1. Règles d'autorisation par URL
                // --------------------------------------------------------
                .authorizeHttpRequests(auth -> auth
                        // Pages publiques : accès sans authentification
                        .requestMatchers("/", "/login**", "/css/**", "/images/**", "/error**").permitAll()
                        // Toute autre page nécessite d'être connecté
                        .anyRequest().authenticated()
                )

                // --------------------------------------------------------
                // 2. Configuration du flux OAuth2 Login
                // --------------------------------------------------------
                .oauth2Login(oauth2 -> oauth2
                        // Page de login personnalisée (notre login.html)
                        .loginPage("/login")
                        // Après connexion réussie, rediriger vers /profile
                        .defaultSuccessUrl("/profile", true)
                        // En cas d'échec, rediriger vers /login avec un message d'erreur
                        .failureHandler(authenticationFailureHandler())
                )

                // --------------------------------------------------------
                // 3. Configuration de la déconnexion
                // --------------------------------------------------------
                .logout(logout -> logout
                        // URL de déclenchement du logout
                        .logoutUrl("/logout")
                        // Redirection après déconnexion
                        .logoutSuccessUrl("/?logout=true")
                        // Invalider la session côté serveur
                        .invalidateHttpSession(true)
                        // Effacer le contexte de sécurité Spring
                        .clearAuthentication(true)
                        // Supprimer le cookie de session
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }

    /**
     * Gestionnaire d'erreurs d'authentification OAuth2.
     * Redirige l'utilisateur vers /login?error avec le message d'erreur.
     */
    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return new AuthenticationFailureHandler() {
            @Override
            public void onAuthenticationFailure(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    AuthenticationException exception) throws IOException {

                // Log l'erreur et redirige avec un paramètre d'erreur
                String errorMessage = exception.getMessage();
                response.sendRedirect("/login?error=" + errorMessage);
            }
        };
    }
}