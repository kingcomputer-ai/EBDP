package com.ebdp.repair.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

/**
 * Redirects authenticated Google OAuth users safely to the configured frontend URL
 * (Vercel in production) or local backend dashboard.
 */
@Component
public class OAuth2LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    @Value("${app.frontend-url:}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws ServletException, IOException {
        if (frontendUrl != null && !frontendUrl.isBlank()) {
            String base = frontendUrl.replaceAll("/+$", "");
            String rolePath = "/pages/customer-dashboard.html";
            if (authentication.getPrincipal() instanceof CustomUserDetails details) {
                rolePath = switch (details.getRoleName()) {
                    case TECHNICIAN -> "/pages/technician-dashboard.html";
                    case ADMIN, PLATFORM_OWNER -> "/pages/admin-dashboard.html";
                    case CUSTOMER -> "/pages/customer-dashboard.html";
                };
            }
            getRedirectStrategy().sendRedirect(request, response, base + rolePath + "?oauth=success");
            return;
        }

        if (authentication.getPrincipal() instanceof CustomUserDetails details && details.isNewlyCreatedOAuthUser()) {
            getRedirectStrategy().sendRedirect(request, response, "/oauth/select-role");
            return;
        }
        getRedirectStrategy().sendRedirect(request, response, "/dashboard");
    }
}
