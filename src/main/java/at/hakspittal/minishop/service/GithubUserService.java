package at.hakspittal.minishop.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import at.hakspittal.minishop.entity.GithubAccount;
import at.hakspittal.minishop.entity.User;
import jakarta.persistence.EntityManager;

@Service
public class GithubUserService extends DefaultOAuth2UserService {

    private final EntityManager entityManager;
    private final UserService userService;

    public GithubUserService(EntityManager entityManager, UserService userService) {
        this.entityManager = entityManager;
        this.userService = userService;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        // Spring lädt das Profil mit dem Token direkt von GitHub.
        OAuth2User githubUser = super.loadUser(request);
        Object githubId = githubUser.getAttribute("id");
        String login = githubUser.getAttribute("login");
        if (!(githubId instanceof Number id) || login == null) {
            throw new OAuth2AuthenticationException(new OAuth2Error("github_profile_missing"));
        }

        // Die GitHub-ID bleibt gleich, auch wenn der Benutzer seinen Namen bei GitHub ändert.
        GithubAccount account = entityManager.find(GithubAccount.class, id.longValue());
        // Beim ersten Login legen wir einen Kunden an. Später laden wir das verknüpfte Konto.
        User customer = account == null ? createCustomer(id.longValue(), login) : account.getCustomer();

        // Principal.getName() liefert dadurch den lokalen Benutzernamen für den Bestell-Controller.
        return new DefaultOAuth2User(List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")),
                Map.of("username", customer.getUsername()), "username");
    }

    private User createCustomer(Long githubId, String githubLogin) {
        String username = "github-" + UUID.randomUUID();
        // Platzhalter für das vorhandene Pflichtfeld. GitHub-E-Mail-Adressen werden nicht abgefragt.
        String email = username + "@minishop.invalid";
        // UserService speichert die Rolle CUSTOMER und hasht das zufällige Passwort.
        User customer = userService.registerUser(githubLogin, "", null, username, email,
                UUID.randomUUID().toString());
        // Die Tabelle github_accounts merkt sich, welche GitHub-ID zu welchem Kunden gehört.
        entityManager.persist(new GithubAccount(githubId, customer));
        return customer;
    }
}
