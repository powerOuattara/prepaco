package com.peris.prepaco.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Matière / domaine de cours (ex : Mathématiques, Physique).
 * Table : T_TOPIC
 */
@Entity
@Table(name = "T_TOPIC")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "NAME", nullable = false, length = 150)
    private String name;

    @Column(name = "IMAGE_URL", columnDefinition = "TEXT")
    private String imageUrl;

}
