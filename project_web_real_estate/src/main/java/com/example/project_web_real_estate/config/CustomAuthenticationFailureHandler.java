package com.example.project_web_real_estate.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        boolean noUser = username == null || username.isBlank();
        boolean noPass = password == null || password.isEmpty();
        String error;
        if (noUser && noPass) {
            error = "emptyBoth";
        } else if (noUser) {
            error = "emptyUsername";
        } else if (noPass) {
            error = "emptyPassword";
        } else if (exception instanceof BadCredentialsException || exception instanceof DisabledException) {
            error = "badCredentials";
        } else {
            error = "unknown";
        }
        response.sendRedirect(request.getContextPath() + "/login?error=" + error);
    }
}
