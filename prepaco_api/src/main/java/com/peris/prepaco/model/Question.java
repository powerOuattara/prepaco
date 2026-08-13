package com.peris.prepaco.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Question d'entraînement, rattachée à un Topic et des Levels.
 * Table : T_QUESTION
 */
@Entity
@Table(name = "T_QUESTION")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "QUESTION", columnDefinition = "TEXT")
    @JsonProperty("question")
    @JsonAlias({"content", "question"})
    private String question;

    @Column(name = "COMMENT", columnDefinition = "TEXT")
    @JsonProperty("comment")
    @JsonAlias({"explanation", "comment"})
    private String comment;

    @Column(name = "IMAGE_URL")
    private String imageUrl;

    /** Champ transient : base64 de l'image, non persisté */
    @Transient
    private String imageBase64;

    @Column(name = "DYNAMIC")
    @ColumnDefault("false")
    @Builder.Default
    private Boolean dynamic = false;

    @Column(name = "VALIDATED")
    @ColumnDefault("false")
    @Builder.Default
    private Boolean validated = false;

    @ManyToOne
    @JoinColumn(name = "TOPIC_ID")
    private Topic topic;

    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinTable(
        name = "QUESTION_LEVEL",
        joinColumns = @JoinColumn(name = "QUESTION_ID"),
        inverseJoinColumns = @JoinColumn(name = "LEVEL_ID")
    )
    private List<Level> levels;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "question")
    private List<Response> responses;

    @CreatedDate
    @Column(name = "CREATION_DATE", updatable = false)
    private LocalDateTime creationDate;

    @CreatedBy
    @Column(name = "CREATED_BY", updatable = false, length = 100)
    private String createdBy;
}
