package home.e_learning.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) {
        return authenticationConfiguration.getAuthenticationManager();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(CustomAuthenticationProvider customAuthenticationProvider,
                                                   CustomAuthenticationFailureHandler customAuthenticationFailureHandler,
                                                    CustomSuccessHandler customSuccessHandler,
                                                    HttpSecurity http) throws Exception {
        http
                .authenticationProvider(customAuthenticationProvider)
                .formLogin(c -> c.loginPage("/login").successHandler(customSuccessHandler)
                        .failureHandler(customAuthenticationFailureHandler))
                .logout(c -> c.logoutUrl("/logout")
                        .invalidateHttpSession(true)
                        .logoutSuccessUrl("/")
                        .deleteCookies("JSESSIONID"))
                .authorizeHttpRequests(c -> c
                        .requestMatchers("/",
                                "/info/*",
                                "/login",
                                "/logout",
                                "/css/**",
                                "/register", "/access-denied", "/courses").permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }
}
