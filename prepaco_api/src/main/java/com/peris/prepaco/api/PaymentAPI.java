package com.peris.prepaco.api;

import com.peris.prepaco.dto.PaymentDTO;
import com.peris.prepaco.dto.SearchRequestDTO;
import com.peris.prepaco.dto.TouchPaymentResponseDTO;
import com.peris.prepaco.model.Payment;
import com.peris.prepaco.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentAPI {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<Void> add(@RequestBody @Valid PaymentDTO paymentDTO) throws Exception {
        paymentService.add(paymentDTO);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/{userId}")
    public List<Payment> findByUserId(@PathVariable Long userId) {
        return paymentService.findByUserId(userId);
    }

    @PostMapping("/page")
    public Page<Payment> findAll(@RequestBody SearchRequestDTO request) {
        return paymentService.findAll(request);
    }

    /** Endpoint public : callback Touch après confirmation du paiement. */
    @PostMapping("/touch-callback")
    public ResponseEntity<Void> handleTouchCallback(@RequestBody TouchPaymentResponseDTO response) {
        paymentService.handleGutouchPaymentResponse(response);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/touch-balance")
    public ResponseEntity<Double> getTouchBalance() throws Exception {
        return ResponseEntity.ok(paymentService.getTouchBalance());
    }
}
