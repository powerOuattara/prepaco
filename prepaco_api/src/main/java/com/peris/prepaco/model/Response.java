package com.peris.prepaco.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

/**
 * Réponse associée à une question.
 * Table : T_RESPONSE
 */
@Entity
@Table(name = "T_RESPONSE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Response {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "RESPONSE", columnDefinition = "TEXT")
    @JsonProperty("response")
    @JsonAlias({"content", "response"})
    private String response;

    @Column(name = "IS_CORRECT")
    @ColumnDefault("false")
    @Builder.Default
    private Boolean correct = false;

    @Column(name = "IMAGE_URL")
    private String imageUrl;

    /** Champ transient : base64 de l'image, non persisté */
    @Transient
    private String imageBase64;

    @ManyToOne
    @JoinColumn(name = "QUESTION_ID")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Question question;
}
