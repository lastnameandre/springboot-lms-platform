package home.e_learning.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
@Component
public class CustomAuthenticationFailureHandler
        implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException {

        if (exception instanceof BadCredentialsException) {
            response.sendRedirect("/login?error=bad_credentials");
            return;
        }

        if (exception instanceof UsernameNotFoundException) {
            response.sendRedirect("/login?error=username_not_found");
            return;
        }

        if (exception instanceof DisabledException) {
            response.sendRedirect("/login?error=locked");
            return;
        }

        response.sendRedirect("/login?error=unknown");
    }
}
