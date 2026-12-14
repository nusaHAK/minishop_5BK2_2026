package at.hakspittal.minishop.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import at.hakspittal.minishop.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    // Erlaubt geschützte Anfragen nur mit einer angemeldeten Benutzer-ID in der Sitzung.
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        Object customerId = request.getSession(false) == null
                ? null
                : request.getSession(false).getAttribute(AuthService.USER_ID_SESSION_KEY);
        if (!(customerId instanceof Integer)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }
}
