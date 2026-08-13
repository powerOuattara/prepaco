package com.peris.prepaco.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Niveau de difficulté (ex : Facile, Moyen, Difficile).
 * Table : T_LEVEL
 */
@Entity
@Table(name = "T_LEVEL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Level {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "NAME", nullable = false, length = 100)
    private String name;

    @Column(name = "COLOR", length = 20)
    private String color;

    @Column(name = "BACKGROUND_COLOR", length = 20)
    private String backgroundColor;
}
