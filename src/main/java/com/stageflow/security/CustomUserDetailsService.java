package com.stageflow.security;

import java.util.Locale;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stageflow.entity.*;
import com.stageflow.repository.UtilisateurRepository;

// Le profil dev-ssr utilise des comptes en memoire
@Service
@Profile("!dev-ssr")
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepos;

    public CustomUserDetailsService(
            UtilisateurRepository utilisateurRepos) {

        this.utilisateurRepos = utilisateurRepos;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Utilisateur utilisateur = utilisateurRepos
                .findByEmail(
                    email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "Utilisateur introuvable."));

        String role;

        if (utilisateur instanceof Administrateur) {

            role = "ADMIN";

        } else if (utilisateur instanceof Enseignant) {

            role = "ENSEIGNANT";

        } else if (utilisateur instanceof Etudiant) {

            role = "ETUDIANT";

        } else {

            throw new UsernameNotFoundException(
                    "Type utilisateur inconnu.");
        }

        return User.builder()
                .username(utilisateur.getEmail())
                .password(utilisateur.getMotDePasse())
                .roles(role)
                .build();
    }
}
