package com.peris.prepaco.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Objet de notification push (OneSignal).
 * Non persisté en base — utilisé uniquement pour construire le payload JSON.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    private String title;
    private String content;
    private List<String> users;
    private Map<String, String> data;

    @Builder.Default
    private String appId = "";

    /**
     * Construit le corps JSON pour l'API OneSignal.
     */
    public String getStrJsonBody() {
        return "{"
            + "\"app_id\": \"" + this.appId + "\","
            + "\"data\":" + dataToJson() + ","
            + "\"include_external_user_ids\":" + buildUserList() + ","
            + "\"channel_for_external_user_ids\": \"push\","
            + "\"headings\": {\"en\": \"" + this.title + "\"},"
            + "\"contents\": {\"en\": \"" + this.content + "\"}"
            + "}";
    }

    private String buildUserList() {
        if (users == null || users.isEmpty()) return "[]";
        return users.stream()
                .map(u -> "\"" + u + "\"")
                .collect(Collectors.joining(",", "[", "]"));
    }

    private String dataToJson() {
        if (data == null || data.isEmpty()) return "{}";
        try {
            return new ObjectMapper().writeValueAsString(data);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
