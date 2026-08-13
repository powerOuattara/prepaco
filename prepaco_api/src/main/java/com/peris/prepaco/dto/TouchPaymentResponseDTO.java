package com.peris.prepaco.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

/**
 * Réponse de callback Touch (Gutouch) — Java record.
 * Reçu en POST/GET sur {@code /payment/touch-callback}.
 */
public record TouchPaymentResponseDTO(
        @JsonAlias({"gu_transaction_id", "guTransactionId", "payment_token", "partner_transaction_id", "command_number"})
        String guTransactionId,

        @JsonAlias({"status", "payment_status"})
        String status
) {}
