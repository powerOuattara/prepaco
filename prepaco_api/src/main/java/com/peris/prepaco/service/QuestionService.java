package com.peris.prepaco.service;

import com.peris.prepaco.dao.LevelDAO;
import com.peris.prepaco.dao.QuestionDAO;
import com.peris.prepaco.dao.ResponseDAO;
import com.peris.prepaco.dao.TopicDAO;
import com.peris.prepaco.dao.impl.SearchSpecification;
import com.peris.prepaco.dto.SearchCriteria;
import com.peris.prepaco.dto.SearchRequestDTO;
import com.peris.prepaco.model.Level;
import com.peris.prepaco.model.Question;
import com.peris.prepaco.model.Topic;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private static final String QUESTION_IMAGES_FOLDER = "images/question";
    private static final String RESPONSE_IMAGES_FOLDER = "images/response";

    private final QuestionDAO questionDAO;
    private final ResponseDAO responseDAO;
    private final TopicDAO topicDAO;
    private final LevelDAO levelDAO;
    private final FileService fileService;
    private final EntityManager entityManager;

    @Transactional
    public Question add(Question question) throws Exception {
        if (question.getCreationDate() == null) {
            question.setCreationDate(LocalDateTime.now());
        }

        // Résolution propre de Topic et Levels depuis la BDD
        if (question.getTopic() != null && question.getTopic().getId() != null) {
            topicDAO.findById(question.getTopic().getId()).ifPresent(question::setTopic);
        }
        if (question.getLevels() != null && !question.getLevels().isEmpty()) {
            List<Level> resolvedLevels = question.getLevels().stream()
                    .map(l -> l.getId() != null ? levelDAO.findById(l.getId()).orElse(null) : null)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            question.setLevels(resolvedLevels);
        }

        // Si edition d'une question existante, associer proprement les reponses
        if (question.getId() != null) {
            Question existing = questionDAO.findById(question.getId()).orElse(null);
            if (existing != null) {
                existing.getResponses().clear();
                entityManager.flush();
            }
        }

        // Lier la question aux réponses avant la sauvegarde (CascadeType.ALL)
        if (question.getResponses() != null && !question.getResponses().isEmpty()) {
            question.getResponses().forEach(response -> response.setQuestion(question));
        }

        questionDAO.save(question);

        // Sauvegarde image question
        if (question.getImageBase64() != null && !question.getImageBase64().isBlank()) {
            String url = fileService.saveBase64(QUESTION_IMAGES_FOLDER, question.getId().toString(), question.getImageBase64());
            question.setImageUrl(url);
            questionDAO.save(question);
        }

        // Sauvegarde images réponses
        if (question.getResponses() != null && !question.getResponses().isEmpty()) {
            question.getResponses().forEach(response -> {
                if (response.getImageBase64() != null && !response.getImageBase64().isBlank()) {
                    try {
                        String url = fileService.saveBase64(RESPONSE_IMAGES_FOLDER, response.getId().toString(), response.getImageBase64());
                        response.setImageUrl(url);
                        responseDAO.save(response);
                    } catch (Exception e) {
                        log.error("Erreur sauvegarde image réponse id={} : {}", response.getId(), e.getMessage());
                    }
                }
            });
        }
        return question;
    }

    public List<Question> findByLevelIdAndTopicId(Long levelId, Long topicId) {
        return questionDAO.findByLevelsIdAndTopicIdAndValidated(levelId, topicId, true, Sort.by(Sort.Direction.ASC, "id"));
    }

    public int countQuestions(Long levelId, Long topicId) {
        return questionDAO.countByLevelsIdAndTopicIdAndValidated(levelId, topicId, true);
    }

    public Page<Question> findAll(int page, int size) {
        return questionDAO.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")));
    }

    public Question findById(Long id) {
        return questionDAO.findById(id).orElse(null);
    }

    /** Suppression propre incluant la table de jointure QUESTION_LEVEL. */
    @Transactional
    public void deleteById(Long id) {
        Question q = entityManager.find(Question.class, id);
        if (q == null) return;
        entityManager.createNativeQuery("DELETE FROM QUESTION_LEVEL WHERE QUESTION_ID = :id")
                     .setParameter("id", q.getId())
                     .executeUpdate();
        entityManager.remove(q);
    }

    public Page<Question> findAll(SearchRequestDTO request) {
        return executeSearch(request, null);
    }

    /** Recherche côté client : force le filtre validated = true. */
    public Page<Question> findForClients(SearchRequestDTO request) {
        SearchCriteria validatedCriteria = new SearchCriteria();
        validatedCriteria.setKey("validated");
        validatedCriteria.setValue(true);
        request.getSearchCriteria().add(validatedCriteria);
        return executeSearch(request, Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional
    public void validate(Long id) {
        questionDAO.findById(id).ifPresent(q -> q.setValidated(true));
    }

    @Transactional
    public void disable(Long id) {
        questionDAO.findById(id).ifPresent(q -> q.setValidated(false));
    }

    private Page<Question> executeSearch(SearchRequestDTO request, Sort forceSort) {
        Optional<Specification<Question>> combined =
                SearchSpecification.fromCriteria(request.getSearchCriteria());
        Sort sort = forceSort != null ? forceSort
                : Sort.by(Sort.Direction.valueOf(request.getSortOrder()), request.getSortField());
        var pageable = PageRequest.of(request.getPage(), request.getSize(), sort);
        return combined.map(spec -> questionDAO.findAll(spec, pageable))
                       .orElseGet(() -> questionDAO.findAll(pageable));
    }
}
