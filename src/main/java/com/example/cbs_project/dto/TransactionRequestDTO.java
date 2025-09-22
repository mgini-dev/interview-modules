package com.example.cbs_project.dto;

import com.example.cbs_project.entity.TransactionType;

import java.math.BigDecimal;

public class TransactionRequestDTO {

    private String accountFrom;
    private String accountTo;
    private BigDecimal amount;
    private TransactionType type;

    public TransactionRequestDTO() {}

    // Getters and Setters
    public String getAccountFrom() {
        return accountFrom;
    }

    public void setAccountFrom(String accountFrom) {
        this.accountFrom = accountFrom;
    }

    public String getAccountTo() {
        return accountTo;
    }

    public void setAccountTo(String accountTo) {
        this.accountTo = accountTo;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }
}
