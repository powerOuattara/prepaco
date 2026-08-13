package com.peris.prepaco.security;

import lombok.Data;

/**
 * Corps de la requête de login : identifiants + deviceId pour le tracking multi-device.
 */
@Data
public class JwtRequest {
    private String username;
    private String password;
    private String deviceId;
    private String deviceName;
}
