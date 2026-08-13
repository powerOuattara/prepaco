package com.peris.prepaco.api;

import com.peris.prepaco.model.Solde;
import com.peris.prepaco.service.SoldeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/solde")
@RequiredArgsConstructor
public class SoldeAPI {
    private final SoldeService soldeService;

    @GetMapping("/me")
    public ResponseEntity<Solde> getMyBalance(Authentication authentication) {
        Solde solde = soldeService.findByUsername(authentication.getName());
        if (solde == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(solde);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Solde> getByUserId(@PathVariable Long userId) {
        Solde solde = soldeService.findByUserId(userId);
        if (solde == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(solde);
    }
}
