package com.bank.Banking_Transaction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class BankingTransactionApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankingTransactionApplication.class, args);
	}

}
