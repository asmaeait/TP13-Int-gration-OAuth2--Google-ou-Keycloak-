#  TP13 — Intégration OAuth2 avec Spring Boot

> **Cours** : Développement JakartaEE : Spring  
> **École** : ENS — `ma.ens.security`  
> **Protocoles** : OAuth2 · OpenID Connect (OIDC)  
> **Fournisseur** : Google Identity  

---

##  Description

Ce projet illustre comment **déléguer l'authentification** d'une application Spring Boot à un fournisseur d'identité externe (Google) via le protocole **OAuth2** et la norme **OpenID Connect (OIDC)**.

L'utilisateur ne saisit plus ses identifiants dans l'application — il s'authentifie auprès de Google, qui retourne un **ID Token (JWT)** contenant son identité. Spring Security valide ce token et établit la session locale.

---

##  Objectifs pédagogiques

| Compétence | Détail |
|---|---|
| Comprendre OAuth2 | Acteurs, flux, tokens |
| Configurer un client OAuth2 | `application.yml`, `SecurityConfig` |
| Authentification Google | Console Cloud, Client ID/Secret |
| Extraction du profil | `@AuthenticationPrincipal OAuth2User` |
| Flux complet OIDC | Redirection, scopes, ID Token, Access Token |

---

##  Architecture du projet

```
src/
├── main/
│   ├── java/ma/ens/security/
│   │   ├── Oauth2ClientApplication.java   ← Point d'entrée Spring Boot
│   │   ├── config/
│   │   │   └── SecurityConfig.java        ← Règles de sécurité & OAuth2
│   │   └── web/
│   │       ├── HomeController.java        ← Pages publiques (/, /login)
│   │       └── UserInfoController.java    ← Pages protégées (/profile, /dashboard)
│   └── resources/
│       ├── application.yml                ← Config OAuth2 + Spring
│       └── templates/
│           ├── index.html                 ← Accueil public
│           ├── login.html                 ← Page de connexion personnalisée
│           ├── profile.html               ← Profil utilisateur (protégé)
│           └── dashboard.html             ← Dashboard (protégé, feature bonus)
```

---

##  Stack technique

| Technologie | Version | Rôle |
|---|---|---|
| Java | 21 | Langage |
| Spring Boot | 3.2.x | Framework principal |
| Spring Security | 6.x | Gestion sécurité |
| Spring OAuth2 Client | 6.x | Intégration OAuth2/OIDC |
| Thymeleaf | 3.x | Moteur de templates HTML |
| Lombok | latest | Réduction boilerplate |
| Maven | 3.x | Gestion des dépendances |

---

##  Concepts OAuth2 / OIDC

### Les acteurs du protocole

```
Utilisateur ──► Application Spring Boot ──► Google (Authorization Server)
     ▲                    │                         │
     │                    │◄────── ID Token ─────────┘
     │                    │◄────── Access Token ──────┘
     └────────────────────┘
         Accès à /profile
```

### Comparaison OAuth2 vs OIDC

| Protocole | Objectif | Token principal |
|---|---|---|
| OAuth2 | Autoriser l'accès à une ressource | Access Token |
| OpenID Connect | Authentifier un utilisateur | ID Token (JWT) |

### Scopes demandés

| Scope | Information obtenue |
|---|---|
| `openid` | Active OIDC, fournit le `sub` (identifiant unique) |
| `profile` | Nom, prénom, photo de profil, locale |
| `email` | Adresse email de l'utilisateur |

---

##  Installation et lancement

### Prérequis

- Java 21+
- Maven 3.6+
- Un compte Google Cloud (gratuit)

### 1. Cloner le projet

```bash
git clone https://github.com/votre-username/oauth2-client.git
cd oauth2-client
```

### 2. Configurer les identifiants Google

Créez vos identifiants OAuth2 sur [Google Cloud Console](https://console.cloud.google.com) :
1. Nouveau projet → Activer "Google Identity API"
2. Identifiants → Créer ID Client OAuth → Application Web
3. URI de redirection autorisé : `http://localhost:8080/login/oauth2/code/google`

Modifiez `src/main/resources/application.yml` :

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: VOTRE_CLIENT_ID.apps.googleusercontent.com
            client-secret: VOTRE_CLIENT_SECRET
```

>  **Ne commitez jamais vos clés sur GitHub !** Utilisez des variables d'environnement en production.

### 3. Lancer l'application

```bash
./mvnw spring-boot:run
```

### 4. Accéder à l'application

Ouvrez votre navigateur sur **http://localhost:8080**

---

##  Routes disponibles

| Route | Accès | Description |
|---|---|---|
| `GET /` | Public | Page d'accueil |
| `GET /login` | Public | Page de connexion (personnalisée) |
| `GET /profile` |  Authentifié | Profil utilisateur (données du ID Token) |
| `GET /dashboard` |  Authentifié | Tableau de bord |
| `GET /logout` | Authentifié | Déconnexion et invalidation de session |
| `GET /oauth2/authorization/google` | Public | Déclenche le flux OAuth2 vers Google |
| `GET /login/oauth2/code/google` | Interne | Callback OAuth2 (géré par Spring Security) |

---

##  Flux d'authentification complet

```
1. Utilisateur → GET /profile
2. Spring Security → redirige vers /login (non authentifié)
3. Utilisateur → clique "Continuer avec Google"
4. App → redirige vers accounts.google.com/o/oauth2/v2/auth
           avec : client_id, redirect_uri, scope, response_type=code
5. Utilisateur → s'authentifie sur Google
6. Google → redirige vers /login/oauth2/code/google?code=XXXXX
7. Spring Security → échange le code contre Access Token + ID Token
8. Spring Security → valide le ID Token (signature, expiration, issuer)
9. Spring Security → crée le SecurityContext avec l'OAuth2User
10. Utilisateur → redirigé vers /profile 
```

---

## 🔧 Configuration de sécurité

### `SecurityConfig.java` — Points clés

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/", "/login**", "/css/**").permitAll()  // Pages publiques
    .anyRequest().authenticated()                              // Reste : protégé
)
.oauth2Login(oauth2 -> oauth2
    .loginPage("/login")                    // Page de login personnalisée
    .defaultSuccessUrl("/profile", true)   // Redirection post-connexion
)
.logout(logout -> logout
    .logoutSuccessUrl("/?logout=true")     // Redirection post-déconnexion
    .deleteCookies("JSESSIONID")           // Nettoyage de session
)
```

---

##  Variante : Authentification via Keycloak

Pour utiliser Keycloak (IdP open source local) au lieu de Google :

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          keycloak:
            client-id: spring-oauth-client
            client-secret: VOTRE_SECRET_KEYCLOAK
            authorization-grant-type: authorization_code
            redirect-uri: "{baseUrl}/login/oauth2/code/keycloak"
            scope: openid, profile, email
        provider:
          keycloak:
            issuer-uri: http://localhost:8080/realms/ens-realm
```

Avantages de Keycloak :
- Gestion locale des utilisateurs et des rôles
- Pas de dépendance à un service externe
- Idéal pour les architectures microservices / SSO

---

##  Bonnes pratiques de sécurité

-  Toujours utiliser **HTTPS** en production
-  Stocker les secrets dans des **variables d'environnement**, jamais dans le code
-  Limiter les **scopes** aux informations strictement nécessaires
-  Valider la **signature** et l'**expiration** des tokens côté serveur
-  Prévoir une gestion des **erreurs d'authentification** (token expiré, accès refusé)
-  Utiliser `.deleteCookies("JSESSIONID")` au logout pour éviter la réutilisation de session
-  Ne jamais committer `client-id` et `client-secret` sur GitHub

---

##  Ressources

- [Spring Security OAuth2 Docs](https://docs.spring.io/spring-security/reference/servlet/oauth2/index.html)
- [Google Identity Platform](https://developers.google.com/identity)
- [OpenID Connect Spec](https://openid.net/connect/)
- [Keycloak](https://www.keycloak.org/)
- [OAuth2 RFC 6749](https://www.rfc-editor.org/rfc/rfc6749)

---

## Les resultats 

<img width="960" height="439" alt="1" src="https://github.com/user-attachments/assets/f3e0efd6-40ad-40e6-b801-dc88c70af320" />

<img width="958" height="475" alt="2" src="https://github.com/user-attachments/assets/e70e4585-c4f7-4971-9a16-f483a1bbf56c" />

<img width="953" height="264" alt="3" src="https://github.com/user-attachments/assets/b4a74180-131d-4452-a0ce-57975263469f" />

