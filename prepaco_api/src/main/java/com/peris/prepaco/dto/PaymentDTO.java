package com.peris.prepaco.dto;

import com.peris.prepaco.enums.PaymentMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de demande de paiement — Java record (immuable).
 */
public record PaymentDTO(
        @NotNull Long userId,
        @NotNull Long productId,
        @NotNull PaymentMode mode,
        @NotBlank String phone,
        String otp
) {}
