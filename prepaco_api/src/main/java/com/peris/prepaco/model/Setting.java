package com.peris.prepaco.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Paramètre applicatif clé-valeur.
 * Table : T_SETTING
 */
@Entity
@Table(name = "T_SETTING")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Setting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "NAME", unique = true, nullable = false, length = 100)
    private String name;

    @Column(name = "value", columnDefinition = "TEXT")
    private String value;
}
