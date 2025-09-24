package com.nc.spbms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDto {
    private Long id;
    private String transactionId;
    private Double amount;
    private LocalDateTime paymentTime;
    private String paymentMethod; // e.g., CREDIT_CARD, DEBIT_CARD, PAYPAL
    private String status; // e.g., SUCCESS, FAILED, PENDING
}
