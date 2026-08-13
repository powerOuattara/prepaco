package com.peris.prepaco.service;

import com.peris.prepaco.dao.UserDAO;
import com.peris.prepaco.model.AppUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Implémentation de {@link UserDetailsService} pour Spring Security.
 * Charge un {@link AppUser} depuis la base de données via son username.
 */
@Slf4j
@Service("userDetailsService")
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserDAO userDAO;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = userDAO.findByUsernameOrPhoneOrEmail(username, username, username);
        if (user == null) {
            log.warn("Utilisateur introuvable : {}", username);
            throw new UsernameNotFoundException("Utilisateur introuvable : " + username);
        }
        return user;
    }
}
