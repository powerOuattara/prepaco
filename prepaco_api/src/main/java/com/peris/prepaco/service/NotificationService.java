package com.peris.prepaco.service;

import com.peris.prepaco.model.Notification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service d'envoi de notifications push via l'API OneSignal.
 *
 * <p>Migration :</p>
 * <ul>
 *   <li>Credentials externalisés dans {@code application.yml}</li>
 *   <li>{@code CollectionUtils} (commons-collections4) → {@code List.isEmpty()} natif</li>
 *   <li>{@code System.out.println} → {@code log}</li>
 *   <li>Envoi asynchrone encapsulé dans {@link #sendAsync(Notification)}</li>
 * </ul>
 */
@Slf4j
@Service
public class NotificationService {

    private static final String ONE_SIGNAL_URL = "https://onesignal.com/api/v1/notifications";

    @Value("${app.onesignal.app-id:}")
    private String appId;

    @Value("${app.onesignal.api-key:}")
    private String apiKey;

    /**
     * Envoie la notification de façon synchrone.
     */
    public void send(Notification notification) {
        if (notification == null || notification.getUsers() == null || notification.getUsers().isEmpty()) {
            log.debug("Notification ignorée : aucun destinataire");
            return;
        }
        notification.setAppId(appId);
        try {
            HttpURLConnection con = openConnection();
            byte[] body = notification.getStrJsonBody().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            con.setFixedLengthStreamingMode(body.length);
            try (OutputStream out = con.getOutputStream()) {
                out.write(body);
            }
            int code = con.getResponseCode();
            log.info("OneSignal response code : {}", code);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de la notification OneSignal : {}", e.getMessage(), e);
        }
    }

    /**
     * Envoie la notification dans un thread séparé (non bloquant).
     */
    public void sendAsync(Notification notification) {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.execute(() -> send(notification));
        }
    }

    private HttpURLConnection openConnection() throws IOException {
        HttpURLConnection con = (HttpURLConnection) URI.create(ONE_SIGNAL_URL).toURL().openConnection();
        con.setUseCaches(false);
        con.setDoOutput(true);
        con.setDoInput(true);
        con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        con.setRequestProperty("Authorization", "Basic " + apiKey);
        con.setRequestMethod("POST");
        return con;
    }
}
