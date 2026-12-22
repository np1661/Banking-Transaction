package com.bank.Banking_Transaction.service;

import com.bank.Banking_Transaction.dto.TransferRequest;
import com.bank.Banking_Transaction.entity.Account;
import com.bank.Banking_Transaction.entity.Transaction;
import com.bank.Banking_Transaction.repository.AccountRepository;
import com.bank.Banking_Transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private TransferService transferService;

    private Account sender;
    private Account receiver;

    @BeforeEach
    void setup() {

        sender = Account.builder()
                .id(1L)
                .accountNumber("ACC0000000001")
                .balance(1000.0)
                .username("user1")
                .build();

        receiver = Account.builder()
                .id(2L)
                .accountNumber("ACC0000000002")
                .balance(500.0)
                .username("user2")
                .build();

        var auth = mock(org.springframework.security.core.Authentication.class);
        when(auth.getName()).thenReturn("user1");

        var context = mock(org.springframework.security.core.context.SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(context);
    }

    @Test
    void testSuccessfulTransfer() {

        TransferRequest request = new TransferRequest();
        request.setFromAccount("ACC0000000001");
        request.setToAccount("ACC0000000002");
        request.setAmount(200.0);

        when(accountRepository.findByAccountNumber("ACC0000000001"))
                .thenReturn(Optional.of(sender));

        when(accountRepository.findByAccountNumber("ACC0000000002"))
                .thenReturn(Optional.of(receiver));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> {
                    Transaction txn = invocation.getArgument(0);
                    txn.setId(1L);
                    txn.setTimestamp(LocalDateTime.now());
                    return txn;
                });

        var response = transferService.transfer(request);

        assertNotNull(response);
        assertEquals(800.0, sender.getBalance());
        assertEquals(700.0, receiver.getBalance());

        verify(transactionRepository, times(1)).save(any(Transaction.class));
        verify(auditService, times(1)).log(anyString(), anyString());
    }
}
