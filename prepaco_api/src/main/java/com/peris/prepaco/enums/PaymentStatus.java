package com.peris.prepaco.enums;

/**
 * Statuts du cycle de vie d'un paiement Touch (Gutouch).
 */
public enum PaymentStatus {
    /** Transaction initiée côté Touch, en attente de confirmation */
    INITIATED,
    /** Paiement confirmé et validé */
    APPROVED,
    /** Paiement rejeté ou échoué */
    REJECTED,
    /** Numéro non inscrit au service */
    NOT_SUBSCRIBED
}
