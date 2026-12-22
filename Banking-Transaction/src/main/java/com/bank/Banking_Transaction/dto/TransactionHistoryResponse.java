package com.bank.Banking_Transaction.dto;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Builder
public class TransactionHistoryResponse implements Serializable{

	private static final long serialVersionUID = 1L;
	 
    private String transactionId;
    private String fromAccount;
    private String toAccount;
    private Double amount;
    private String status;
    private LocalDateTime timestamp;
}

