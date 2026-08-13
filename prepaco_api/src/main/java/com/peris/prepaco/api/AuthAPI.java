package com.peris.prepaco.api;

import com.peris.prepaco.dao.UserDAO;
import com.peris.prepaco.model.AppUser;
import com.peris.prepaco.security.JwtRequest;
import com.peris.prepaco.security.JwtResponse;
import com.peris.prepaco.security.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * API d'authentification JWT.
 * Routes publiques configurées dans {@code SecurityConfig}.
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthAPI {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserDAO userDAO;

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@RequestBody JwtRequest request) throws Exception {
        authenticate(request.getUsername(), request.getPassword());

        AppUser user = userDAO.findByUsernameOrPhoneOrEmail(request.getUsername(), request.getUsername(), request.getUsername());

        // Mise à jour du deviceId si absent ou différent
        if (request.getDeviceId() != null &&
            !request.getDeviceId().equals(user.getDeviceId())) {
            user.setDeviceId(request.getDeviceId());
            user.setDeviceName(request.getDeviceName());
            userDAO.save(user);
        }

        String token = jwtTokenUtil.generateToken(user);
        JwtResponse response = new JwtResponse(token);
        response.setUser(user);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/logout-device")
    public ResponseEntity<Void> logout(Authentication authentication) {
        AppUser user = userDAO.findByUsername(authentication.getName());
        if (user != null) {
            user.setDeviceId(null);
            userDAO.save(user);
        }
        return ResponseEntity.ok().build();
    }

    private void authenticate(String username, String password) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));
        } catch (DisabledException e) {
            throw new BadCredentialsException("Le compte utilisateur est désactivé.", e);
        }
    }
}
