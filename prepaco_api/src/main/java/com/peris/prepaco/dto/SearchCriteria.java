package com.peris.prepaco.dto;

import lombok.Getter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Critère de recherche dynamique utilisé par {@code SearchSpecification}.
 *
 * <p>Le préfixe {@code DATE_} sur la clé déclenche la conversion automatique
 * de la valeur String en {@link LocalDateTime} (format ISO 8601).</p>
 *
 * <p>Migration : {@code StdDateFormat} (Jackson) remplacé par {@link DateTimeFormatter} natif Java.</p>
 */
@Getter
public class SearchCriteria {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;

    private String key;
    private Object value;

    public void setKey(String key) {
        this.key = key;
    }

    public void setValue(Object value) {
        if (key != null && key.startsWith("DATE_") && value instanceof String str) {
            try {
                this.value = LocalDateTime.parse(str, ISO_FORMATTER);
            } catch (DateTimeParseException e) {
                // Fallback : garder la valeur brute si le format n'est pas reconnu
                this.value = value;
            }
        } else {
            this.value = value;
        }
    }
}
