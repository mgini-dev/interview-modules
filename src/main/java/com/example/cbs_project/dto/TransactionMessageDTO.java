
package com.example.cbs_project.dto;

import java.math.BigDecimal;

public class TransactionMessageDTO {
    private String accountFrom;
    private String accountTo;
    private BigDecimal amount;
    private String type;

    public TransactionMessageDTO() {}

    public TransactionMessageDTO(String accountFrom, String accountTo, BigDecimal amount, String type) {
        this.accountFrom = accountFrom;
        this.accountTo = accountTo;
        this.amount = amount;
        this.type = type;
    }

    // Getters and Setters
    public String getAccountFrom() { return accountFrom; }
    public void setAccountFrom(String accountFrom) { this.accountFrom = accountFrom; }

    public String getAccountTo() { return accountTo; }
    public void setAccountTo(String accountTo) { this.accountTo = accountTo; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
