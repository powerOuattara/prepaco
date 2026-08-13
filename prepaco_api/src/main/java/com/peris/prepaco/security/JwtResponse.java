package com.peris.prepaco.security;

import com.peris.prepaco.model.AppUser;
import lombok.Getter;
import lombok.Setter;

/**
 * Réponse retournée lors d'une authentification réussie.
 * Contient le token JWT et les informations de l'utilisateur connecté.
 */
@Getter
@Setter
public class JwtResponse {

    private final String token;
    private AppUser user;

    public JwtResponse(String token) {
        this.token = token;
    }
}
