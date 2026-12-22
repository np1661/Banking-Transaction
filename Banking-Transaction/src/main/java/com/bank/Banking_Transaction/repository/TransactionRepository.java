package com.bank.Banking_Transaction.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.Banking_Transaction.entity.Transaction;

public interface  TransactionRepository extends JpaRepository<Transaction, Long>{
	List<Transaction> findByFromAccountOrToAccount(String fromAccount,String toAccount);
}
