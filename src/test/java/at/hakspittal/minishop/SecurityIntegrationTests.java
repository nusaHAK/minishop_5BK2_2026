package at.hakspittal.minishop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import at.hakspittal.minishop.entity.Product;
import at.hakspittal.minishop.entity.Role;
import at.hakspittal.minishop.entity.User;
import at.hakspittal.minishop.repository.ProductRepository;
import at.hakspittal.minishop.repository.UserRepository;
import at.hakspittal.minishop.service.UserService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:minishop;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=never",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        productRepository.deleteAll();
        userService.registerUser("customer", "customer@example.test", "customer123");
        userService.createAdminIfMissing("admin", "admin@example.test", "admin123");
    }

    @Test
    void registrationStoresHashedCustomer() {
        User user = userService.registerUser("newuser", "new@example.test", "geheim123");

        assertThat(user.getId()).isNotNull();
        assertThat(user.getFirstname()).isEqualTo("newuser");
        assertThat(user.getLastname()).isEqualTo("newuser");
        assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
        assertThat(user.getPassword()).startsWith("$2");
        assertThat(passwordEncoder.matches("geheim123", user.getPassword())).isTrue();
        assertThat(passwordEncoder.matches("geheim123", user.getPasswordHash())).isTrue();
    }

    @Test
    void productIsStoredUsingProductsTableFields() {
        Product product = new Product();
        product.setName("Testprodukt");
        product.setBrand("MiniShop");
        product.setPrice(new BigDecimal("12.34"));
        product.setMadeIn("Österreich");

        Product savedProduct = productRepository.save(product);

        assertThat(savedProduct.getId()).isNotNull();
        assertThat(productRepository.findById(savedProduct.getId()).orElseThrow().getMadeIn())
                .isEqualTo("Österreich");
    }

    @Test
    void duplicateUsernameAndEmailAreRejected() {
        assertThatThrownBy(() ->
                userService.registerUser("customer", "other@example.test", "password123"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() ->
                userService.registerUser("other", "customer@example.test", "password123"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void registrationEndpointWorks() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("firstname", "Vorname")
                        .param("lastname", "Nachname")
                        .param("username", "registered")
                        .param("email", "registered@example.test")
                        .param("password", "password12345")
                        .param("passwordRepeat", "password12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        User registeredUser = userRepository.findByUsername("registered").orElseThrow();
        assertThat(registeredUser.getFirstname()).isEqualTo("Vorname");
        assertThat(registeredUser.getLastname()).isEqualTo("Nachname");
        assertThat(passwordEncoder.matches("password12345", registeredUser.getPasswordHash())).isTrue();
    }

    @Test
    void loginWithCorrectPasswordCreatesSessionAndWrongPasswordFails() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login").with(csrf())
                        .param("username", "customer")
                        .param("password", "customer123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        HttpSession session = loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(post("/login").with(csrf())
                        .param("username", "customer")
                        .param("password", "wrong-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void newlyRegisteredUserCanLogInWithUsernameOrEmail() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("firstname", "New")
                        .param("lastname", "Customer")
                        .param("username", "newcustomer")
                        .param("email", "newcustomer@example.test")
                        .param("password", "password12345")
                        .param("passwordRepeat", "password12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        User savedUser = userRepository.findByUsername("newcustomer").orElseThrow();
        assertThat(passwordEncoder.matches("password12345", savedUser.getPassword())).isTrue();

        for (String identifier : new String[] {"newcustomer", "newcustomer@example.test"}) {
            mockMvc.perform(post("/login").with(csrf())
                            .param("username", identifier)
                            .param("password", "password12345"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(authenticated().withUsername("newcustomer"));
        }
    }

    @Test
    void registrationRejectsMismatchedAndOversizedPasswords() throws Exception {
        for (String password : new String[] {"different-password", "ä".repeat(37)}) {
            mockMvc.perform(post("/register").with(csrf())
                            .param("firstname", "Test")
                            .param("lastname", "Customer")
                            .param("username", "invalidpassword")
                            .param("email", "invalid@example.test")
                            .param("password", password)
                            .param("passwordRepeat", password.startsWith("ä") ? password : "other-password"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("auth/register"));
        }
        assertThat(userRepository.findByUsername("invalidpassword")).isEmpty();
    }

    @Test
    void customerAndAdminHaveCorrectAdminAccess() throws Exception {
        mockMvc.perform(get("/admin/products").with(user("customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/products").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticatedUserCannotAccessProtectedPage() throws Exception {
        mockMvc.perform(get("/admin/products"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void homeShowsNavigationForCurrentLoginState() throws Exception {
        String guestPage = mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(guestPage).contains("Anmelden", "Registrieren").doesNotContain("Abmelden", "Zum Shop");

        MvcResult login = mockMvc.perform(post("/login").with(csrf())
                        .param("username", "customer")
                        .param("password", "customer123"))
                .andExpect(authenticated())
                .andReturn();
        String customerPage = mockMvc.perform(get("/")
                        .session((org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(customerPage).contains("Abmelden", "Zum Shop").doesNotContain("Anmelden", "Registrieren");
    }

    @Test
    void logoutEndsSessionAndRedirectsToLogin() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login").with(csrf())
                        .param("username", "customer")
                        .param("password", "customer123"))
                .andReturn();
        org.springframework.mock.web.MockHttpSession session =
                (org.springframework.mock.web.MockHttpSession) loginResult.getRequest().getSession(false);

        mockMvc.perform(post("/logout").with(csrf()).session((org.springframework.mock.web.MockHttpSession) session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));

        assertThat(session.isInvalid()).isTrue();
    }
}
