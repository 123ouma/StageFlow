
package com.stageflow.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
@Profile("dev-ssr")
public class DevUsersConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder encoder) {

        UserDetails admin = User.builder()
                .username("admin")
                .password(encoder.encode("Admin123"))
                .roles("ADMIN")
                .build();

        UserDetails enseignant = User.builder()
                .username("enseignant")
                .password(encoder.encode("Enseignant123"))
                .roles("ENSEIGNANT")
                .build();

        UserDetails etudiant = User.builder()
                .username("etudiant")
                .password(encoder.encode("Etudiant123"))
                .roles("ETUDIANT")
                .build();

        return new InMemoryUserDetailsManager(
                admin, enseignant, etudiant
        );
    }
}
