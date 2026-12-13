package at.hakspittal.minishop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;
    private final AdminInterceptor adminInterceptor;

    public WebConfig(LoginInterceptor loginInterceptor,
                     AdminInterceptor adminInterceptor) {
        this.loginInterceptor = loginInterceptor;
        this.adminInterceptor = adminInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Anmeldungskontrolle für Bestellrouten.
        registry.addInterceptor(loginInterceptor).addPathPatterns("/order/**");

        // Administratorrechte für Admin-Routen.
        registry.addInterceptor(adminInterceptor).addPathPatterns("/admin/**");
    }
}
