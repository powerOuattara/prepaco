package com.peris.prepaco.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Rôle applicatif accordé à un utilisateur.
 * Table : T_ROLE
 */
@Entity
@Table(name = "T_ROLE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "NAME", nullable = false, unique = true, length = 50)
    private String name;
}
