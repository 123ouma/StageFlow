
package com.stageflow.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SsrSecurityConfig {

    @Bean
    @Order(2)
    public SecurityFilterChain ssrFilterChain(HttpSecurity http)
            throws Exception {

        http
            .securityMatcher(request -> {
                String path = request.getServletPath();
                return !path.equals("/api")
                        && !path.startsWith("/api/");
            })

            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/login",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/error"
                ).permitAll()

                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/enseignant/**").hasRole("ENSEIGNANT")
                .requestMatchers("/etudiant/**").hasRole("ETUDIANT")

                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.IF_REQUIRED
                )
            );

        return http.build();
    }

    // Protection temporaire des API en attendant Islem.
    @Bean
    @Order(1)
    public SecurityFilterChain temporaryApiFilterChain(
            HttpSecurity http) throws Exception {

        http
            .securityMatcher("/api", "/api/**")
            .authorizeHttpRequests(auth -> auth
                .anyRequest().denyAll()
            );

        return http.build();
    }
}
