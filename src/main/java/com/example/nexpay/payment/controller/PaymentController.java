package com.example.nexpay.payment.controller;

import com.example.nexpay.payment.dto.PaymentResponse;
import com.example.nexpay.payment.dto.TransferRequest;
import com.example.nexpay.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/transfer")
    public ResponseEntity<PaymentResponse> transferMoney(
            Authentication authentication,
            @Valid @RequestBody TransferRequest request
    ) {
        String senderEmail = authentication.getName();
        return ResponseEntity.ok(paymentService.transferMoney(senderEmail, request));
    }
}
