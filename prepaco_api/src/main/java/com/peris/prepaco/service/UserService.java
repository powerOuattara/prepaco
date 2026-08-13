package com.peris.prepaco.service;

import com.peris.prepaco.dao.RoleDAO;
import com.peris.prepaco.dao.SoldeDAO;
import com.peris.prepaco.dao.UserDAO;
import com.peris.prepaco.dao.impl.SearchSpecification;
import com.peris.prepaco.dto.SearchRequestDTO;
import com.peris.prepaco.model.AppRole;
import com.peris.prepaco.model.AppUser;
import com.peris.prepaco.model.Solde;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des utilisateurs.
 *
 * <p>Migration :</p>
 * <ul>
 *   <li>Injection constructeur (remplace {@code @Autowired} champs)</li>
 *   <li>{@code StringUtils.isBlank()} → {@link String#isBlank()}</li>
 *   <li>{@code DateUtils.addDays()} → {@link LocalDateTime#plusDays(long)}</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserDAO userDAO;
    private final RoleDAO roleDAO;
    private final SoldeDAO soldeDAO;
    private final PasswordEncoder passwordEncoder;
    private final FileService fileService;

    public AppUser findByUsername(String username) {
        return userDAO.findByUsername(username);
    }

    /** Retourne tous les utilisateurs (y compris les clients). */
    public List<AppUser> findAll() {
        return userDAO.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public AppUser findById(Long id) {
        return userDAO.findById(id).orElse(null);
    }

    public void delete(Long id) {
        userDAO.deleteById(id);
    }

    /**
     * Sauvegarde ou met à jour un utilisateur.
     * Si l'ID est présent et le mot de passe vide, conserve l'ancien mot de passe.
     */
    public AppUser save(AppUser user) {
        if (user.getId() != null && (user.getPassword() == null || user.getPassword().isBlank())) {
            userDAO.findById(user.getId())
                   .ifPresent(existing -> user.setPassword(existing.getPassword()));
        } else if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        // Résolution propre des rôles depuis la BDD pour éviter TransientObjectException
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            List<AppRole> resolvedRoles = user.getRoles().stream()
                    .map(r -> {
                        if (r.getId() != null) {
                            return roleDAO.findById(r.getId()).orElse(r);
                        } else if (r.getName() != null) {
                            AppRole found = roleDAO.findByName(r.getName());
                            return found != null ? found : roleDAO.save(r);
                        }
                        return r;
                    })
                    .collect(Collectors.toList());
            user.setRoles(resolvedRoles);
        }

        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);
        return userDAO.save(user);
    }

    /** Recherche paginée avec critères dynamiques. */
    public Page<AppUser> findAll(SearchRequestDTO request) {
        Optional<Specification<AppUser>> combinedSpec =
                SearchSpecification.fromCriteria(request.getSearchCriteria());

        var pageable = PageRequest.of(
                request.getPage(), request.getSize(),
                Sort.by(Sort.Direction.valueOf(request.getSortOrder()), request.getSortField()));

        return combinedSpec.map(spec -> userDAO.findAll(spec, pageable))
                           .orElseGet(() -> userDAO.findAll(pageable));
    }

    /** Retourne les utilisateurs paginés par rôle. */
    public Page<AppUser> findByRole(String roleName, int page, int size) {
        return userDAO.findByRolesName(roleName,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")));
    }

    public void addRoleToUser(Long userId, Long roleId) {
        AppUser user = findById(userId);
        AppRole role = roleDAO.findById(roleId).orElse(null);
        if (user != null && role != null) {
            user.addRole(role);
            userDAO.save(user);
        }
    }

    /**
     * Crée un compte CLIENT : username = numéro de téléphone.
     * Crée également un Solde vide associé à l'utilisateur.
     */
    public AppUser addClient(AppUser user) {
        AppRole clientRole = roleDAO.findByName("CLIENT");
        user.setUsername(user.getPhone());
        user.setRoles(Arrays.asList(clientRole));
        AppUser saved = save(user);

        Solde solde = soldeDAO.findByUserId(saved.getId());
        if (solde == null) {
            solde = Solde.builder()
                    .user(saved)
                    .creationDate(LocalDateTime.now())
                    .expiryDate(LocalDateTime.now().plusDays(1))
                    .build();
        }
        soldeDAO.save(solde);
        return saved;
    }

    @Transactional
    public AppUser update(AppUser incoming, String username) {
        AppUser user = userDAO.findByUsername(username);
        if (user == null) return incoming;
        user.setFirstName(incoming.getFirstName());
        user.setLastName(incoming.getLastName());
        user.setEmail(incoming.getEmail());
        user.setPhone(incoming.getPhone());
        user.setUsername(incoming.getPhone());
        return user;
    }

    @Transactional
    public void updatePicture(String photoBase64, String username) throws Exception {
        if (photoBase64 == null || photoBase64.isBlank()) return;
        AppUser user = userDAO.findByUsername(username);
        if (user == null) return;
        String path = fileService.saveBase64("images/profile", user.getId().toString(), photoBase64);
        user.setProfilePath(path);
    }

    @Transactional
    public void updatePassword(String password, String username) {
        if (password == null || password.isBlank()) return;
        AppUser user = userDAO.findByUsername(username);
        if (user == null) return;
        user.setPassword(passwordEncoder.encode(password));
    }

    @Transactional
    public void resetPassword(String password, String phone) {
        if (password == null || password.isBlank()) return;
        AppUser user = userDAO.findByUsername(phone);
        if (user == null) return;
        user.setPassword(passwordEncoder.encode(password));
    }
}
