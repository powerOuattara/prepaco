package com.peris.prepaco.service;

import com.peris.prepaco.config.AppProperties;
import com.peris.prepaco.dao.PaymentDAO;
import com.peris.prepaco.dao.ProductDAO;
import com.peris.prepaco.dao.SoldeDAO;
import com.peris.prepaco.dao.UserDAO;
import com.peris.prepaco.dao.impl.SearchSpecification;
import com.peris.prepaco.dto.PaymentDTO;
import com.peris.prepaco.dto.SearchRequestDTO;
import com.peris.prepaco.dto.TouchPaymentResponseDTO;
import com.peris.prepaco.enums.PaymentMode;
import com.peris.prepaco.enums.PaymentStatus;
import com.peris.prepaco.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service de gestion des paiements via l'API Touch Point (Gutouch).
 * Conforme à la spec d'API Touch Point (Basic Auth, additionnalInfos, get_balance, etc.).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentDAO paymentDAO;
    private final ProductDAO productDAO;
    private final SoldeDAO soldeDAO;
    private final UserDAO userDAO;
    private final NotificationService notificationService;
    private final AppProperties appProperties;
    private final RestClient restClient;

    // ---- Paiement -----------------------------------------------------------

    @Transactional
    public void add(PaymentDTO dto) throws Exception {
        Product product = productDAO.findById(dto.productId()).orElse(null);
        AppUser user    = userDAO.findById(dto.userId()).orElse(null);
        if (product == null || user == null) {
            log.warn("add() ignoré — product={}, user={}", dto.productId(), dto.userId());
            return;
        }

        // Appel API Touch Point
        Map<String, Object> result = sendTouchTransaction(dto, product, user);

        String numTrans = result.getOrDefault("gu_transaction_id",
                result.getOrDefault("numTransaction",
                result.getOrDefault("transaction_id", "TR-" + System.currentTimeMillis()))).toString();

        String statusStr = result.getOrDefault("status", "INITIATED").toString();
        String detailStr = result.getOrDefault("message", result.getOrDefault("detail", "Transaction initiée")).toString();

        Payment payment = Payment.builder()
                .user(user)
                .product(product)
                .amount(product.getPrice())
                .paymentMode(dto.mode())
                .paymentDate(LocalDateTime.now())
                .phone(dto.phone().trim())
                .detail(detailStr)
                .transactionNumber(numTrans)
                .status(mapStatus(statusStr))
                .build();
        paymentDAO.save(payment);

        if (PaymentStatus.APPROVED.equals(payment.getStatus()) || PaymentMode.ORANGE.equals(payment.getPaymentMode())) {
            updateSolde(payment);
        }
    }

    @Transactional
    public void handleGutouchPaymentResponse(TouchPaymentResponseDTO response) {
        if (response == null || response.guTransactionId() == null) return;
        Payment payment = paymentDAO.findByTransactionNumber(response.guTransactionId());
        if (payment == null) return;
        payment.setAcceptDate(LocalDateTime.now());
        if ("FAILED".equalsIgnoreCase(response.status()) || "420".equals(response.status())) {
            payment.setStatus(PaymentStatus.REJECTED);
        } else if ("SUCCESSFUL".equalsIgnoreCase(response.status()) || "200".equals(response.status())) {
            updateSolde(payment);
        }
    }

    // ---- Lecture ------------------------------------------------------------

    public List<Payment> findByUserId(Long userId) {
        return paymentDAO.findByUserId(userId);
    }

    public Page<Payment> findAll(int page, int size) {
        return paymentDAO.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")));
    }

    public Page<Payment> findAll(SearchRequestDTO request) {
        Optional<Specification<Payment>> combined =
                SearchSpecification.fromCriteria(request.getSearchCriteria());
        var pageable = PageRequest.of(request.getPage(), request.getSize(),
                Sort.by(Sort.Direction.valueOf(request.getSortOrder()), request.getSortField()));
        return combined.map(spec -> paymentDAO.findAll(spec, pageable))
                       .orElseGet(() -> paymentDAO.findAll(pageable));
    }

    public Double getTouchBalance() {
        try {
            AppProperties.Touch touch = appProperties.getTouch();
            Map<String, Object> requestBody = Map.of(
                    "partner_id", touch.getAgencyCode(),
                    "login_api", touch.getLoginAgent(),
                    "password_api", touch.getPasswordAgent()
            );

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post()
                    .uri(touch.getBalanceUrl())
                    .header(HttpHeaders.AUTHORIZATION, getBasicAuthHeader())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            if (response == null) return 0.0;
            log.info("Réponse solde Touch Pay : {}", response);
            if (response.containsKey("amount")) {
                return ((Number) response.get("amount")).doubleValue();
            } else if (response.containsKey("solde")) {
                return ((Number) response.get("solde")).doubleValue();
            }
            return 0.0;
        } catch (Exception e) {
            log.warn("Impossible d'obtenir le solde Touch Pay : {} - {}", e.getClass().getSimpleName(), e.getMessage() != null ? e.getMessage() : e.toString());
            return 0.0;
        }
    }

    // ---- Helpers privés -----------------------------------------------------

    private String getBasicAuthHeader() {
        AppProperties.Touch touch = appProperties.getTouch();
        String credentials = touch.getLoginAgent() + ":" + touch.getPasswordAgent();
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    private void updateSolde(Payment payment) {
        Solde solde = soldeDAO.findByUserId(payment.getUser().getId());
        if (solde == null) {
            solde = Solde.builder().user(payment.getUser()).build();
        }
        LocalDateTime base = solde.getRemaining() > 0 ? solde.getExpiryDate() : LocalDateTime.now().plusDays(1);
        solde.setExpiryDate(base.plusDays(payment.getProduct().getValidity()));
        solde.setUpdateDate(LocalDateTime.now());
        payment.setStatus(PaymentStatus.APPROVED);
        soldeDAO.save(solde);

        Notification notif = Notification.builder()
                .title("Félicitations !")
                .content(buildNotifMessage(payment.getProduct(), payment.getUser().getFirstName()))
                .users(Arrays.asList(payment.getUser().getUsername()))
                .build();
        notificationService.sendAsync(notif);
    }

    private String buildNotifMessage(Product product, String name) {
        String safeName = name != null ? name : "";
        return switch (product.getValidity()) {
            case 30, 60 ->
                "Félicitations ! Je serai ton coach spécial pour ces " + product.getValidity() + " jours. Allez, du nerf !";
            case 180 ->
                "Chapeau " + safeName + " ! 6 mois de préparation intense nous attendent.";
            case 360 ->
                "Je m'incline ! Un an de préparation, c'est de la détermination !";
            default -> "";
        };
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> sendTouchTransaction(PaymentDTO dto, Product product, AppUser user) {
        AppProperties.Touch touch = appProperties.getTouch();
        String serviceCode = switch (dto.mode()) {
            case ORANGE    -> "BF_PAIEMENTMARCHAND_OM_TP";
            case MOBICASH  -> "BF_PAIEMENTMARCHAND_MOBICASH_TP";
        };

        String phone = dto.phone().trim();
        String otp = dto.otp() != null ? dto.otp().trim() : "";
        String email = user.getEmail() != null && !user.getEmail().isBlank() ? user.getEmail() : "client@prepaco.com";
        String firstName = user.getFirstName() != null && !user.getFirstName().isBlank() ? user.getFirstName() : "Client";
        String lastName = user.getLastName() != null && !user.getLastName().isBlank() ? user.getLastName() : "Prepaco";

        // ID unique exigé par Touch pour chaque transaction
        String uniqueIdFromClient = "PAY-" + System.currentTimeMillis() + "-" + user.getId();

        Map<String, Object> additionnalInfos = Map.of(
                "recipientEmail", email,
                "recipientFirstName", firstName,
                "recipientLastName", lastName,
                "destinataire", phone,
                "otp", otp
        );

        Map<String, Object> body = Map.of(
                "idFromClient", uniqueIdFromClient,
                "additionnalInfos", additionnalInfos,
                "amount", product.getPrice(),
                "callback", touch.getCallbackUrl(),
                "recipientNumber", phone,
                "serviceCode", serviceCode
        );

        log.info("Envoi transaction Touch Point : URL={}, body={}", touch.getUrl(), body);

        Map<String, Object> result = restClient.put()
                .uri(touch.getUrl())
                .header(HttpHeaders.AUTHORIZATION, getBasicAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        if (result == null) throw new RuntimeException("Réponse Touch vide");
        log.info("Résultat Touch Point : {}", result);
        return result;
    }

    private PaymentStatus mapStatus(String status) {
        if (status == null) return PaymentStatus.INITIATED;
        return switch (status.toUpperCase()) {
            case "SUCCESSFUL", "200", "SUCCESS" -> PaymentStatus.APPROVED;
            case "INITIATED", "201", "PENDING"  -> PaymentStatus.INITIATED;
            case "FAILED", "400", "401", "420"    -> PaymentStatus.REJECTED;
            case "300"                          -> PaymentStatus.NOT_SUBSCRIBED;
            default                             -> PaymentStatus.INITIATED;
        };
    }
}
