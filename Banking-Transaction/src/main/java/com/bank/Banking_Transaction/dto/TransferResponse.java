package com.bank.Banking_Transaction.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TransferResponse {

    private String transactionId;
    private String fromAccount;
    private String toAccount;
    private Double amount;
    private String status;
    private LocalDateTime timestamp;
}
