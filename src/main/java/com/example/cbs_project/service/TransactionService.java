package com.example.cbs_project.service;

import com.example.cbs_project.entity.Account;
import com.example.cbs_project.entity.AppUser;
import com.example.cbs_project.entity.Transaction;
import com.example.cbs_project.entity.TransactionStatus;
import com.example.cbs_project.entity.TransactionType;
import com.example.cbs_project.repository.TransactionRepository;
import com.example.cbs_project.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;

@Service
@Transactional
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountService accountService;

    @Autowired
    private UserRepository userRepository;

    private static final BigDecimal TRANSACTION_FEE_RATE = new BigDecimal("0.01"); // 1%

    /** Create transaction safely */
    public Transaction createTransaction(Transaction transaction) {
        Account fromAccount = null;
        Account toAccount = null;

        if (transaction.getAccountFrom() != null) {
            fromAccount = accountService.getAccountByNumber(transaction.getAccountFrom().getAccountNumber());
            transaction.setAccountFrom(fromAccount);
        }

        if (transaction.getAccountTo() != null) {
            toAccount = accountService.getAccountByNumber(transaction.getAccountTo().getAccountNumber());
            transaction.setAccountTo(toAccount);
        }

        if (transaction.getType() == TransactionType.DEBIT && fromAccount != null) {
            BigDecimal fee = transaction.getAmount().multiply(TRANSACTION_FEE_RATE);
            transaction.setTransactionFee(fee);
        }

        transaction.setStatus(TransactionStatus.PENDING);
        return transactionRepository.save(transaction);
    }

    /** Approve & process transaction with detailed error messages */
    @Transactional
    public Transaction processTransaction(Long transactionId, String approvedByUsername) {
        Transaction transaction = transactionRepository.findById(transactionId)
            .orElseThrow(() -> new RuntimeException("Transaction not found with ID: " + transactionId));

        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new RuntimeException("Transaction is not pending and cannot be approved");
        }

        AppUser approvedBy = userRepository.findByUsername(approvedByUsername)
            .orElseThrow(() -> new RuntimeException("Approving user not found: " + approvedByUsername));

        try {
            if (transaction.getType() == TransactionType.DEBIT) {
                BigDecimal totalDebit = transaction.getAmount().add(transaction.getTransactionFee());

                // Check balance before debit
                BigDecimal currentBalance = transaction.getAccountFrom().getBalance();
                if (currentBalance.compareTo(totalDebit) < 0) {
                    throw new RuntimeException("Insufficient funds: balance is " + currentBalance +
                            ", required " + totalDebit);
                }

                accountService.updateAccountBalance(transaction.getAccountFrom().getAccountNumber(),
                        totalDebit, TransactionType.DEBIT);

                accountService.updateAccountBalance(transaction.getAccountTo().getAccountNumber(),
                        transaction.getAmount(), TransactionType.CREDIT);

            } else if (transaction.getType() == TransactionType.CREDIT) {
                accountService.updateAccountBalance(transaction.getAccountTo().getAccountNumber(),
                        transaction.getAmount(), TransactionType.CREDIT);
            } else {
                throw new RuntimeException("Unsupported transaction type: " + transaction.getType());
            }

            transaction.setStatus(TransactionStatus.COMPLETED);
            transaction.setApprovedBy(approvedBy);
            transaction.setApprovedAt(LocalDateTime.now());
            return transactionRepository.save(transaction);

        } catch (RuntimeException e) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            throw e; // propagate detailed error
        } catch (Exception e) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            throw new RuntimeException("Unexpected error during transaction processing: " + e.getMessage(), e);
        }
    }

    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Transaction not found with ID: " + id));
    }

    public List<Transaction> getPendingTransactions() {
        return transactionRepository.findByStatus(TransactionStatus.PENDING);
    }

    public List<Transaction> getTransactionsByAccount(String accountNumber,
                                                      java.time.LocalDateTime startDate,
                                                      java.time.LocalDateTime endDate,
                                                      Pageable pageable) {
        return transactionRepository.findByAccountAndDateRange(accountNumber, startDate, endDate, pageable);
    }
}
