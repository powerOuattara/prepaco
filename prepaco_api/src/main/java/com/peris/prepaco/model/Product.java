package com.peris.prepaco.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Produit / offre d'abonnement (ex : 30 jours, 60 jours, etc.).
 * Table : T_PRODUCT
 */
@Entity
@Table(name = "T_PRODUCT")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "NAME", nullable = false, length = 150)
    private String name;

    /** Prix normal */
    @Column(name = "PRICE", nullable = false)
    @Builder.Default
    private Double price = 0.0;

    /** Prix promotionnel (0 = pas de promotion) */
    @Column(name = "PROMOTION_PRICE")
    @Builder.Default
    private Double promotionPrice = 0.0;

    /** Durée de validité en jours */
    @Column(name = "VALIDITY", nullable = false)
    private int validity;
}
