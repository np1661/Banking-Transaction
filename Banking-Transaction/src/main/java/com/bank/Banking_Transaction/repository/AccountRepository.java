package com.bank.Banking_Transaction.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.Banking_Transaction.entity.Account;

public interface AccountRepository  extends JpaRepository<Account, Long>{
	 Optional<Account> findByAccountNumber(String accountNumber);
}
