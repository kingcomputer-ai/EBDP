package com.ebdp.repair.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

/**
 * Redirects first-time Google OAuth users to role selection (Customer or Technician),
 * and returning users straight to their role dashboard.
 */
@Component
public class OAuth2LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws ServletException, IOException {
        if (authentication.getPrincipal() instanceof CustomUserDetails details && details.isNewlyCreatedOAuthUser()) {
            getRedirectStrategy().sendRedirect(request, response, "/oauth/select-role");
            return;
        }
        getRedirectStrategy().sendRedirect(request, response, "/dashboard");
    }
}
