package com.bank.Banking_Transaction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAccountRequest {

    @NotBlank
    private String accountHolderName;

    @PositiveOrZero
    private Double initialBalance;
    
    private String username;
}

