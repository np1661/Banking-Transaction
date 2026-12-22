package com.bank.Banking_Transaction.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.Banking_Transaction.dto.TransactionHistoryResponse;
import com.bank.Banking_Transaction.dto.TransferRequest;
import com.bank.Banking_Transaction.dto.TransferResponse;
import com.bank.Banking_Transaction.service.TransferService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/transfer")
@RequiredArgsConstructor
public class TransferController {
	private final TransferService transferService;

    @PreAuthorize("hasRole('USER')")
    @PostMapping
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(transferService.transfer(request));
    }
    
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/{accountNumber}")
    public ResponseEntity<List<TransactionHistoryResponse>> getHistory(@PathVariable String accountNumber) {
        return ResponseEntity.ok(transferService.getTransactionHistory(accountNumber));
    }
}
