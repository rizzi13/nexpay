package com.example.nexpay.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private String senderEmail;
    private String recipientEmail;
    private BigDecimal amount;
    private BigDecimal senderRemainingBalance;
    private LocalDateTime timestamp;
    private String status;
    private String message;
}