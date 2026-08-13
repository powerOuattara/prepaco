package com.peris.prepaco.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Solde / abonnement actif d'un utilisateur.
 * Contient la date d'expiration qui détermine si l'accès est actif.
 * Table : T_SOLDE
 */
@Entity
@Table(name = "T_SOLDE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Solde {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "CREATION_DATE", updatable = false)
    @Builder.Default
    private LocalDateTime creationDate = LocalDateTime.now();

    @Column(name = "UPDATE_DATE")
    private LocalDateTime updateDate;

    @Column(name = "EXPIRY_DATE")
    @Builder.Default
    private LocalDateTime expiryDate = LocalDateTime.now();

    @OneToOne
    @JoinColumn(name = "USER_ID")
    private AppUser user;

    /**
     * Nombre de jours restants avant expiration (calculé, non persisté).
     * Retourne 0 si l'abonnement est expiré.
     * Retourne 1 minimum si la date d'expiration est aujourd'hui mais pas encore passée.
     */
    @Transient
    public long getRemaining() {
        LocalDateTime now = LocalDateTime.now();
        if (expiryDate == null || !now.isBefore(expiryDate)) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(now, expiryDate);
        return days == 0 ? 1 : days;
    }
}
