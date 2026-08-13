package com.peris.prepaco.api;

import com.peris.prepaco.dao.SoldeDAO;
import com.peris.prepaco.dto.SearchRequestDTO;
import com.peris.prepaco.model.Question;
import com.peris.prepaco.model.Solde;
import com.peris.prepaco.security.JwtTokenUtil;
import com.peris.prepaco.service.QuestionService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/question")
@RequiredArgsConstructor
public class QuestionAPI {

    private final QuestionService questionService;
    private final SoldeDAO soldeDAO;
    private final JwtTokenUtil jwtTokenUtil;

    @PostMapping("/add")
    public ResponseEntity<?> add(@RequestBody Question question, Authentication authentication) {
        try {
            if (authentication != null && authentication.getName() != null) {
                question.setCreatedBy(authentication.getName());
            }
            Question saved = questionService.add(question);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            log.error("ERREUR lors de l'ajout de la question : ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage() != null ? e.getMessage() : e.toString()));
        }
    }

    @GetMapping("/{id}")
    public Question findById(@PathVariable Long id) {
        return questionService.findById(id);
    }

    @GetMapping("/{levelId}/{topicId}")
    public List<Question> findByLevelAndTopic(@PathVariable Long levelId, @PathVariable Long topicId) {
        return questionService.findByLevelIdAndTopicId(levelId, topicId);
    }

    @GetMapping("/count/{levelId}/{topicId}")
    public ResponseEntity<Integer> count(@PathVariable Long levelId, @PathVariable Long topicId) {
        return ResponseEntity.ok(questionService.countQuestions(levelId, topicId));
    }

    @GetMapping("/all")
    public Page<Question> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return questionService.findAll(page, size);
    }

    @PostMapping("/page")
    @RolesAllowed({"ROLE_ADMIN", "ADMIN", "ROLE_GUEST", "GUEST", "ROLE_CLIENT", "CLIENT"})
    public Page<Question> findAll(@RequestBody SearchRequestDTO request) {
        return questionService.findAll(request);
    }

    @PostMapping("/page-client")
    public ResponseEntity<?> findClientAll(@RequestBody SearchRequestDTO request,
                                           Authentication authentication,
                                           HttpServletRequest httpRequest) {
        ResponseEntity<?> validation = validateClientAccess(authentication, httpRequest);
        if (validation != null) return validation;
        return ResponseEntity.ok(questionService.findForClients(request));
    }

    @GetMapping("/validate/{id}")
    @RolesAllowed("ROLE_ADMIN")
    public ResponseEntity<Void> validate(@PathVariable Long id) {
        questionService.validate(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/disable/{id}")
    @RolesAllowed("ROLE_ADMIN")
    public ResponseEntity<Void> disable(@PathVariable Long id) {
        questionService.disable(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete/{id}")
    @RolesAllowed({"ROLE_ADMIN", "ADMIN", "ROLE_GUEST", "GUEST", "ROLE_STAFF", "STAFF", "SUPER_ADMIN"})
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("Demande de suppression de la question id={}", id);
        questionService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Valide qu'un client a un abonnement actif et que son device correspond.
     * Retourne une {@link ResponseEntity} d'erreur ou {@code null} si valide.
     */
    private ResponseEntity<?> validateClientAccess(Authentication auth, HttpServletRequest request) {
        Solde solde = soldeDAO.findByUserUsername(auth.getName());
        if (solde == null || LocalDateTime.now().isAfter(solde.getExpiryDate())) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        String deviceId = jwtTokenUtil.getDeviceIdFromRequest(request);
        if (solde.getUser().getDeviceId() != null && !solde.getUser().getDeviceId().equals(deviceId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return null;
    }
}
