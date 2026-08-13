package com.peris.prepaco.model;

import com.peris.prepaco.enums.PaymentMode;
import com.peris.prepaco.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Paiement mobile money (Touch by Gutouch).
 * Table : T_PAYMENT
 */
@Entity
@Table(name = "T_PAYMENT")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "AMOUNT")
    @Builder.Default
    private Double amount = 0.0;

    @ManyToOne
    @JoinColumn(name = "PRODUCT_ID")
    private Product product;

    @Column(name = "PAYMENT_DATE")
    @Builder.Default
    private LocalDateTime paymentDate = LocalDateTime.now();

    @Column(name = "ACCEPT_DATE")
    private LocalDateTime acceptDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "PAYMENT_MODE", length = 20)
    private PaymentMode paymentMode;

    @Column(name = "TRANSACTION_NUMBER", unique = true)
    private String transactionNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "PAYMENT_STATUS", length = 20)
    private PaymentStatus status;

    @Column(name = "DETAIL", columnDefinition = "TEXT")
    private String detail;

    @Column(name = "PHONE", length = 30)
    private String phone;

    @ManyToOne
    @JoinColumn(name = "USER_ID")
    private AppUser user;
}
