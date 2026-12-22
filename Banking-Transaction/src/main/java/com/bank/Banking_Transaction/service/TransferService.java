package com.bank.Banking_Transaction.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.bank.Banking_Transaction.dto.TransactionHistoryResponse;
import com.bank.Banking_Transaction.dto.TransferRequest;
import com.bank.Banking_Transaction.dto.TransferResponse;
import com.bank.Banking_Transaction.entity.Account;
import com.bank.Banking_Transaction.entity.Transaction;
import com.bank.Banking_Transaction.exception.ResourceNotFoundException;
import com.bank.Banking_Transaction.repository.AccountRepository;
import com.bank.Banking_Transaction.repository.TransactionRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransferService {
	private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AuditService auditService;
    private final AccountService accountService;

    
    @Transactional
    public TransferResponse transfer(TransferRequest request) {
    	Account sender = accountRepository.findByAccountNumber(request.getFromAccount()).orElseThrow(() ->new ResourceNotFoundException("Sender not found"));
        Account receiver = accountRepository.findByAccountNumber(request.getToAccount()).orElseThrow(() ->new ResourceNotFoundException("Receiver not found"));
        
        if (sender.getBalance() < request.getAmount()) {
            throw new RuntimeException("Insufficient balance");
        }
        
        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        if (!sender.getUsername().equals(username)) {
            throw new RuntimeException("You are not allowed to access this account");
        }
        
        sender.setBalance(sender.getBalance() - request.getAmount());
        receiver.setBalance(receiver.getBalance() + request.getAmount());
        
        accountService.evictAccountCache(sender.getAccountNumber());
        accountService.evictAccountCache(receiver.getAccountNumber());
        
        Transaction transaction = transactionRepository.save(
                Transaction.builder()
                        .fromAccount(sender.getAccountNumber())
                        .toAccount(receiver.getAccountNumber())
                        .amount(request.getAmount())
                        .status("SUCCESS")
                        .timestamp(LocalDateTime.now())
                        .build()
        );
        
        evictTransactionCache(sender.getAccountNumber());
        evictTransactionCache(receiver.getAccountNumber());
        
        auditService.log("TRANSFER","Transferred " + request.getAmount() +
                " from " + request.getFromAccount() +
                " to " + request.getToAccount()
        );
        
        return TransferResponse.builder()
                .transactionId("TXN" + String.format("%010d", transaction.getId()))
                .fromAccount(transaction.getFromAccount())
                .toAccount(transaction.getToAccount())
                .amount(transaction.getAmount())
                .status(transaction.getStatus())
                .timestamp(transaction.getTimestamp())
                .build();
    }
    
    
    @Cacheable(value = "transactions", key = "#accountNumber")
    public List<TransactionHistoryResponse> getTransactionHistory(String accountNumber) {
        List<Transaction> transactions =transactionRepository.findByFromAccountOrToAccount(accountNumber, accountNumber);
        return transactions.stream()         
                .map(transaction ->
                        TransactionHistoryResponse.builder()
                                .transactionId("TXN" + String.format("%010d", transaction.getId()))
                                .fromAccount(transaction.getFromAccount())
                                .toAccount(transaction.getToAccount())
                                .amount(transaction.getAmount())
                                .status(transaction.getStatus())
                                .timestamp(transaction.getTimestamp())
                                .build()
                )
                .toList();
    }
    
    
    @CacheEvict(value = "transactions", key = "#accountNumber")
    public void evictTransactionCache(String accountNumber) {
    }
    
    
    
}
