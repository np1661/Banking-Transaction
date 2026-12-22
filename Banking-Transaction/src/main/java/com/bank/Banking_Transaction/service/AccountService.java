package com.bank.Banking_Transaction.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.bank.Banking_Transaction.dto.AccountResponse;
import com.bank.Banking_Transaction.dto.CreateAccountRequest;
import com.bank.Banking_Transaction.entity.Account;
import com.bank.Banking_Transaction.exception.ResourceNotFoundException;
import com.bank.Banking_Transaction.repository.AccountRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService {
	
	private final AccountRepository accountRepository;
	private final AuditService auditService;
	
	@Transactional
	public AccountResponse createAccount(CreateAccountRequest request) {
	
		String username = request.getUsername();
		
        Account account = Account.builder()
                .accountHolderName(request.getAccountHolderName())
                .balance(request.getInitialBalance())
                .username(username)
                .build();
        
        account = accountRepository.save(account);
        account.setAccountNumber("ACC" + String.format("%010d", account.getId()));
        account = accountRepository.save(account); 
        
        auditService.log("CREATE_ACCOUNT", "Account created with number " + account.getAccountNumber());
        return mapToResponse(account);
    }
	
	//@Cacheable(value = "accounts", key = "#accountNumber")
	public AccountResponse getByAccountNumber(String accountNumber) {
		
		Account account = accountRepository
	            .findByAccountNumber(accountNumber)
	            .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

	    String username = SecurityContextHolder
	            .getContext()
	            .getAuthentication()
	            .getName();

	    boolean isAdmin = SecurityContextHolder.getContext()
	            .getAuthentication()
	            .getAuthorities()
	            .stream()
	            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

	    if (!account.getUsername().equals(username) && !isAdmin) {
	        throw new RuntimeException("You are not allowed to view this account");
	    }

	    return mapToResponse(account);
	}
	
	public List<AccountResponse> getAllAccounts() {
	    return accountRepository.findAll().stream().map(this::mapToResponse).toList();
	}
	
	
	@CacheEvict(value = "accounts", key = "#accountNumber")
	public void evictAccountCache(String accountNumber) {
	}
	
	private AccountResponse mapToResponse(Account account) {
	    return AccountResponse.builder()
	            .accountNumber(account.getAccountNumber())
	            .accountHolderName(account.getAccountHolderName())
	            .balance(account.getBalance())
	            .build();
	}

}
