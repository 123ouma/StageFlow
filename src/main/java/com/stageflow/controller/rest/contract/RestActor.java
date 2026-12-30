package com.stageflow.controller.rest.contract;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import java.util.Set;
import java.util.stream.Collectors;
public record RestActor(String username, Set<String> roles) {
    public static RestActor from(Authentication auth) {
        return new RestActor(auth.getName(), auth.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority).collect(Collectors.toUnmodifiableSet()));
    }
}
