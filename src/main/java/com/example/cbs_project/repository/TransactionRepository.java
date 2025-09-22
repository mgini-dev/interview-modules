package com.example.cbs_project.repository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.cbs_project.entity.Transaction;
import com.example.cbs_project.entity.TransactionStatus;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountFrom_AccountNumberOrAccountTo_AccountNumber(
        String accountFrom, String accountTo, Pageable pageable);
    
    List<Transaction> findByStatus(TransactionStatus status);
    
    @Query("SELECT t FROM Transaction t WHERE " +
           "(t.accountFrom.accountNumber = :accountNumber OR t.accountTo.accountNumber = :accountNumber) " +
           "AND t.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY t.createdAt DESC")
    List<Transaction> findByAccountAndDateRange(
        @Param("accountNumber") String accountNumber, 
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate, 
        Pageable pageable);
}