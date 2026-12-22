package com.bank.Banking_Transaction.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AccountResponse {

    private String accountNumber;
    private String accountHolderName;
    private Double balance;
}
