package com.peris.prepaco.security;

import com.peris.prepaco.model.AppUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Utilitaire JWT utilisant la bibliothèque JJWT 0.12.x.
 *
 * <p>Migration depuis jjwt 0.9.1 :</p>
 * <ul>
 *   <li>{@code Jwts.parser().setSigningKey()} → {@code Jwts.parser().verifyWith(SecretKey)}</li>
 *   <li>{@code SignatureAlgorithm.HS512} → clé dérivée via {@link Keys#hmacShaKeyFor}</li>
 * </ul>
 */
@Slf4j
@Component
public class JwtTokenUtil {

    public static final String USER_DEVICE_ID   = "USER_DEVICE_ID";
    public static final String USER_DEVICE_NAME = "USER_DEVICE_NAME";

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms:864000000}")
    private long expirationMs;

    // ---- Extraction ---------------------------------------------------------

    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    public <T> T getClaimFromToken(String token, Function<Claims, T> resolver) {
        return resolver.apply(getAllClaims(token));
    }

    // ---- Génération ---------------------------------------------------------

    /**
     * Génère un token JWT pour l'utilisateur.
     * Inclut les claims custom : deviceId et deviceName.
     */
    public String generateToken(AppUser user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(USER_DEVICE_ID,   user.getDeviceId());
        claims.put(USER_DEVICE_NAME, user.getDeviceName());
        return buildToken(claims, user.getUsername());
    }

    private String buildToken(Map<String, Object> claims, String subject) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    // ---- Validation ---------------------------------------------------------

    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            String username = getUsernameFromToken(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (Exception e) {
            log.warn("Token JWT invalide : {}", e.getMessage());
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        return getExpirationDateFromToken(token).before(new Date());
    }

    // ---- Helpers ------------------------------------------------------------

    public String getDeviceIdFromRequest(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                return (String) getClaimFromToken(token, c -> c.get(USER_DEVICE_ID));
            } catch (Exception e) {
                log.warn("Impossible d'extraire le deviceId : {}", e.getMessage());
            }
        }
        return null;
    }

    private Claims getAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
