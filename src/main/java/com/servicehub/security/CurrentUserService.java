package com.servicehub.security;

import com.servicehub.model.AppUser;
import com.servicehub.repository.UserRepository;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Recupera o usuário autenticado a partir do JWT (sub = e-mail). O id nunca vem do corpo da requisição. */
@Component
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AppUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new InsufficientAuthenticationException("Usuário não autenticado");
        }
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new InsufficientAuthenticationException("Usuário do token não existe mais"));
    }
}
