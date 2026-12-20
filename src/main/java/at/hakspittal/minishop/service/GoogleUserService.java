package at.hakspittal.minishop.service;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import at.hakspittal.minishop.entity.GoogleAccount;
import at.hakspittal.minishop.entity.User;
import jakarta.persistence.EntityManager;

@Service
public class GoogleUserService extends OidcUserService {

    private final EntityManager entityManager;
    private final UserService userService;

    public GoogleUserService(EntityManager entityManager, UserService userService) {
        this.entityManager = entityManager;
        this.userService = userService;
    }

    @Override
    @Transactional
    public OidcUser loadUser(OidcUserRequest request) {
        // Spring Security hat das ID-Token vor dem Aufruf validiert.
        OidcUser profile = super.loadUser(request);
        String subject = profile.getSubject();
        if (subject == null || subject.isBlank()) {
            throw new OAuth2AuthenticationException(new OAuth2Error("google_profile_missing"));
        }

        // sub ist die feste Google-Konto-ID. Sie bleibt auch bei einer Namensänderung gleich.
        GoogleAccount account = entityManager.find(GoogleAccount.class, subject);
        User customer;
        if (account == null) {
            String firstname = profileName(profile.getGivenName(), "Google-Kunde");
            String lastname = profileName(profile.getFamilyName(), "");
            customer = userService.registerExternalCustomer("google", firstname, lastname);
            entityManager.persist(new GoogleAccount(subject, customer));
        } else {
            customer = account.getCustomer();
        }

        // Bestellungen verwenden auch bei Google den lokalen Benutzernamen aus Principal.getName().
        OidcUserInfo userInfo = new OidcUserInfo(Map.of("minishop_username", customer.getUsername()));
        return new DefaultOidcUser(List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")),
                profile.getIdToken(), userInfo, "minishop_username");
    }

    private String profileName(String name, String fallback) {
        if (name == null || name.isBlank()) {
            return fallback;
        }
        return name.substring(0, Math.min(name.length(), 100));
    }
}
