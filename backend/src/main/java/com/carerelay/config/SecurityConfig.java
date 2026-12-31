package com.carerelay.config;

import com.carerelay.model.AppUser;
import com.carerelay.repository.UserRepository;
import com.carerelay.service.LoginAttempts;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

/**
 * Who can open which page.
 *  - Everyone: login page, css, js, images
 *  - Head nurse and admin: /dashboard
 *  - Admin only: /admin/**
 *  - Any logged-in staff: everything else
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserRepository users;
    private final LoginAttempts attempts;

    public SecurityConfig(UserRepository users, LoginAttempts attempts) {
        this.users = users;
        this.attempts = attempts;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(antMatcher("/login"), antMatcher("/error"), antMatcher("/css/**"),
                        antMatcher("/js/**"), antMatcher("/images/**"), antMatcher("/favicon.ico")).permitAll()
                .requestMatchers(antMatcher("/admin/**")).hasRole("ADMIN")
                .requestMatchers(antMatcher("/dashboard/**")).hasAnyRole("HEAD_NURSE", "ADMIN")
                .requestMatchers(antMatcher("/handoff/*/pdf")).authenticated()        // anyone signed in can print a handoff
                .requestMatchers(antMatcher("/handoff/**")).hasRole("NURSE")           // only nurses give and receive handoffs
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler(onSuccess())
                .failureHandler(onFailure())
                .permitAll())
            .rememberMe(rm -> rm.key("carerelay-shift-key").rememberMeParameter("keep").tokenValiditySeconds(8 * 3600))
            .logout(l -> l.logoutUrl("/logout").logoutSuccessUrl("/login?logout").permitAll());
        return http.build();
    }

    /** Checks the role chosen on the login page, then sends each role to its own start page. */
    private AuthenticationSuccessHandler onSuccess() {
        return (request, response, auth) -> {
            AppUser u = users.findByEmailIgnoreCase(auth.getName()).orElseThrow();
            attempts.succeeded(u.getEmail());
            String chosen = request.getParameter("role");
            if (chosen != null && !chosen.isBlank() && !chosen.equals(u.getRole().name())) {
                request.getSession().invalidate();
                org.springframework.security.core.context.SecurityContextHolder.clearContext();
                jakarta.servlet.http.Cookie forget = new jakarta.servlet.http.Cookie("remember-me", "");
                forget.setMaxAge(0);
                forget.setPath("/");
                response.addCookie(forget);
                response.sendRedirect("/login?role=" + u.getRole().name());
                return;
            }
            switch (u.getRole()) {
                case HEAD_NURSE -> response.sendRedirect("/dashboard");
                case ADMIN -> response.sendRedirect("/admin");
                default -> response.sendRedirect("/");
            }
        };
    }

    /** Counts wrong passwords and tells the user how many tries are left. */
    private AuthenticationFailureHandler onFailure() {
        return (request, response, ex) -> {
            String email = request.getParameter("email") == null ? "" : request.getParameter("email");
            if (ex instanceof LockedException || attempts.isLocked(email)) {
                response.sendRedirect("/login?locked");
                return;
            }
            boolean known = users.findByEmailIgnoreCase(email.trim()).isPresent();
            int left = known ? attempts.failed(email) : LoginAttempts.MAX_TRIES;
            response.sendRedirect(left == 0 ? "/login?locked" : "/login?error&left=" + left);
        };
    }
}
