package com.example.cbs_project.controller;

import com.example.cbs_project.dto.TransactionDTO;
import com.example.cbs_project.dto.TransactionHistoryRequest;
import com.example.cbs_project.dto.TransactionRequestDTO;
import com.example.cbs_project.entity.Transaction;
import com.example.cbs_project.service.TransactionService;
import com.example.cbs_project.service.AccountService;
import com.example.cbs_project.queue.producer.TransactionMessageProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionMessageProducer transactionMessageProducer;

    /** Create transaction */
    @PostMapping
    public ResponseEntity<?> createTransaction(@RequestBody TransactionRequestDTO request) {
        try {
            Transaction transaction = new Transaction();
            transaction.setAccountFrom(accountService.getAccountByNumber(request.getAccountFrom()));
            transaction.setAccountTo(accountService.getAccountByNumber(request.getAccountTo()));
            transaction.setAmount(request.getAmount());
            transaction.setType(request.getType());

            Transaction createdTransaction = transactionService.createTransaction(transaction);

            // Send to RabbitMQ for async processing
            transactionMessageProducer.sendMessage(createdTransaction);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(TransactionDTO.fromEntity(createdTransaction));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /** Get transaction by ID */
    @GetMapping("/{id}")
    public ResponseEntity<?> getTransaction(@PathVariable Long id) {
        try {
            Transaction transaction = transactionService.getTransactionById(id);
            return ResponseEntity.ok(TransactionDTO.fromEntity(transaction));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /** Get pending transactions (Admin only) */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getPendingTransactions() {
        try {
            List<Transaction> transactions = transactionService.getPendingTransactions();
            List<TransactionDTO> transactionDTOs = transactions.stream()
                    .map(TransactionDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(transactionDTOs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /** Approve a transaction (Admin only) */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> approveTransaction(
            @PathVariable Long id,
            @RequestParam String approvedBy) {
        try {
            Transaction processedTransaction = transactionService.processTransaction(id, approvedBy);
            return ResponseEntity.ok(TransactionDTO.fromEntity(processedTransaction));
        } catch (Exception e) {
            // Relay specific error messages like "User not found", "Insufficient funds", etc.
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }


    @PostMapping("/account/history")
public ResponseEntity<?> getTransactionsHistory(@RequestBody TransactionHistoryRequest request) {
    try {
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        List<Transaction> transactions = transactionService.getTransactionsByAccount(
                request.getAccountNumber(),
                request.getStartDate(),
                request.getEndDate(),
                pageable);

        List<TransactionDTO> transactionDTOs = transactions.stream()
                .map(TransactionDTO::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(transactionDTOs);
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
}

}
