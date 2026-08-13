package com.peris.prepaco.utility;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Classe utilitaire générale.
 *
 * <p>Migration :</p>
 * <ul>
 *   <li>{@code Date} + {@code DateUtils} → {@link LocalDateTime}</li>
 *   <li>Thread pool → Virtual Threads (Java 21+)</li>
 * </ul>
 */
public final class Utility {

    private Utility() {}

    /** Retourne le début de journée (00:00:00) pour la date donnée. */
    public static LocalDateTime atStartOfDay(LocalDateTime dateTime) {
        return dateTime.with(LocalTime.MIN);
    }

    /** Retourne la fin de journée (23:59:59.999999999) pour la date donnée. */
    public static LocalDateTime atEndOfDay(LocalDateTime dateTime) {
        return dateTime.with(LocalTime.MAX);
    }

    /**
     * Exécute une tâche dans un Virtual Thread séparé (non bloquant).
     * Utilise les Virtual Threads Java 21+ pour l'efficacité.
     */
    public static void executeInSeparateThread(Runnable task) {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.execute(task);
        }
    }
}
