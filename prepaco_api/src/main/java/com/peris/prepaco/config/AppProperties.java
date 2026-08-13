package com.peris.prepaco.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Propriétés applicatives externalisées dans {@code application.yml}
 * sous le préfixe {@code app}.
 *
 * <p>Remplace tous les credentials hardcodés de l'ancien projet.</p>
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Touch touch = new Touch();
    private Upload upload = new Upload();
    private OneSignal onesignal = new OneSignal();

    @Getter @Setter
    public static class Touch {
        private String agencyCode = "PERIS2325";
        private String url;
        private String loginAgent;
        private String passwordAgent;
        private String balanceUrl;
        private String callbackUrl = "http://localhost:8080/api/v1/payment/touch-callback";
    }

    @Getter @Setter
    public static class Upload {
        private String path = "uploads";
    }

    @Getter @Setter
    public static class OneSignal {
        private String appId;
        private String apiKey;
    }
}
