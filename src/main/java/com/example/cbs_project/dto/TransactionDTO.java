package com.example.cbs_project.dto;

import com.example.cbs_project.entity.Transaction;
import com.example.cbs_project.entity.TransactionStatus;
import com.example.cbs_project.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionDTO {
    private Long id;
    private String accountFrom;
    private String accountTo;
    private BigDecimal amount;
    private BigDecimal transactionFee;
    private TransactionType type;
    private TransactionStatus status;
    private LocalDateTime createdAt;
    private String approvedBy;
    private LocalDateTime approvedAt;
    
    public TransactionDTO() {}
    
    public static TransactionDTO fromEntity(Transaction transaction) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());
        dto.setAccountFrom(transaction.getAccountFrom() != null ? 
            transaction.getAccountFrom().getAccountNumber() : null);
        dto.setAccountTo(transaction.getAccountTo() != null ? 
            transaction.getAccountTo().getAccountNumber() : null);
        dto.setAmount(transaction.getAmount());
        dto.setTransactionFee(transaction.getTransactionFee());
        dto.setType(transaction.getType());
        dto.setStatus(transaction.getStatus());
        dto.setCreatedAt(transaction.getCreatedAt());
        dto.setApprovedBy(transaction.getApprovedBy() != null ? 
            transaction.getApprovedBy().getUsername() : null);
        dto.setApprovedAt(transaction.getApprovedAt());
        return dto;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getAccountFrom() { return accountFrom; }
    public void setAccountFrom(String accountFrom) { this.accountFrom = accountFrom; }
    
    public String getAccountTo() { return accountTo; }
    public void setAccountTo(String accountTo) { this.accountTo = accountTo; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public BigDecimal getTransactionFee() { return transactionFee; }
    public void setTransactionFee(BigDecimal transactionFee) { this.transactionFee = transactionFee; }
    
    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }
    
    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    
    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }
}