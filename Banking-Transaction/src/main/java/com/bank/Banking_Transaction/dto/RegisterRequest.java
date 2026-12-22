package com.bank.Banking_Transaction.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    private String username;

    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
}