package com.example.cbs_project.service;

import com.example.cbs_project.entity.Customer;
import com.example.cbs_project.repository.CustomerRepository;
import com.example.cbs_project.repository.AccountRepository;

import com.example.cbs_project.entity.Account;
import com.example.cbs_project.entity.Customer;
import com.example.cbs_project.entity.TransactionType;
import com.example.cbs_project.repository.AccountRepository;
import com.example.cbs_project.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
@Service
@Transactional
public class AccountService {
    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public Account createAccount(Account account) {
        Customer customer = customerRepository.findById(account.getCustomer().getId())
            .orElseThrow(() -> new RuntimeException("Customer not found with id: " + account.getCustomer().getId()));

        account.setCustomer(customer);

        if (account.getAccountNumber() == null) {
            account.setAccountNumber(generateAccountNumber());
        } else if (accountRepository.findByAccountNumber(account.getAccountNumber()).isPresent()) {
            throw new RuntimeException("Account number already exists: " + account.getAccountNumber());
        }

        return accountRepository.save(account);
    }

    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
    }

    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
            .orElseThrow(() -> new RuntimeException("Account not found with number: " + accountNumber));
    }

    public List<Account> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    public Account updateAccountBalance(String accountNumber, BigDecimal amount, TransactionType type) {
        Account account = getAccountByNumber(accountNumber);

        Account lockedAccount = accountRepository.findByIdWithLock(account.getId())
            .orElseThrow(() -> new RuntimeException("Account not found with id: " + account.getId()));

        BigDecimal newBalance;
        if (type == TransactionType.CREDIT) {
            newBalance = lockedAccount.getBalance().add(amount);
        } else if (type == TransactionType.DEBIT) {
            if (lockedAccount.getBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient funds in account: " + accountNumber);
            }
            newBalance = lockedAccount.getBalance().subtract(amount);
        } else {
            throw new RuntimeException("Invalid transaction type: " + type);
        }

        lockedAccount.setBalance(newBalance);
        return accountRepository.save(lockedAccount);
    }

    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis() + 
               ThreadLocalRandom.current().nextInt(1000, 9999);
    }
}
