package com.peris.prepaco;

import com.peris.prepaco.dao.RoleDAO;
import com.peris.prepaco.dao.UserDAO;
import com.peris.prepaco.model.AppRole;
import com.peris.prepaco.model.AppUser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Runner exécuté au démarrage, après l'initialisation du contexte Spring.
 * Utilisé pour insérer les données de référence (rôles par défaut et compte administrateur).
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class ApplicationStartUpRunner implements ApplicationRunner {

    private final RoleDAO roleDAO;
    private final UserDAO userDAO;
    private final PasswordEncoder passwordEncoder;

    @PersistenceContext
    private final EntityManager entityManager;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("🚀 ApplicationStartUpRunner — Initialisation des données de démarrage...");

        // 0. Recalage des séquences PostgreSQL pour toutes les tables métier
        List.of("t_role", "t_user", "t_question", "t_response", "t_topic", "t_level", "t_product", "t_payment", "t_solde")
            .forEach(this::syncSequence);

        // 1. Initialisation des rôles par défaut
        AppRole adminRole = roleDAO.findByName("ROLE_ADMIN");
        if (adminRole == null) {
            adminRole = roleDAO.save(AppRole.builder().name("ROLE_ADMIN").build());
            log.info("✔ Rôle ROLE_ADMIN créé.");
        }

        AppRole clientRole = roleDAO.findByName("CLIENT");
        if (clientRole == null) {
            clientRole = roleDAO.save(AppRole.builder().name("CLIENT").build());
            log.info("✔ Rôle CLIENT créé.");
        }

        // 2. Initialisation du compte Administrateur par défaut si aucun administrateur 'admin' n'existe
        AppUser adminUser = userDAO.findByUsername("admin");
        if (adminUser == null) {
            adminUser = AppUser.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .firstName("Administrateur")
                    .lastName("PrePaCo")
                    .email("admin@prepaco.com")
                    .phone("0000000000")
                    .enabled(true)
                    .accountNonExpired(true)
                    .accountNonLocked(true)
                    .credentialsNonExpired(true)
                    .roles(List.of(adminRole))
                    .build();
            userDAO.save(adminUser);
            log.info("🔑 Compte Administrateur par défaut créé : username = 'admin' / mot de passe = 'admin123'");
        } else {
            log.info("ℹ Compte Administrateur 'admin' déjà présent.");
        }

        log.info("✔ Initialisation terminée.");
    }

    private void syncSequence(String tableName) {
        try {
            Object maxIdObj = entityManager.createNativeQuery("SELECT MAX(id) FROM " + tableName).getSingleResult();
            if (maxIdObj != null) {
                long maxId = ((Number) maxIdObj).longValue();
                entityManager.createNativeQuery("SELECT setval(pg_get_serial_sequence('" + tableName + "', 'id'), " + maxId + ", true)").getSingleResult();
                log.info("🔄 Séquence ID pour table '{}' synchronisée à {}.", tableName, maxId);
            }
        } catch (Exception e) {
            log.debug("Synchronisation de la séquence pour '{}' non requise : {}", tableName, e.getMessage());
        }
    }
}
