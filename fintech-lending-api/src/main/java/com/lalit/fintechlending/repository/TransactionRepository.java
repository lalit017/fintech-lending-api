package com.lalit.fintechlending.repository;

import com.lalit.fintechlending.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByLoanApplicationIdOrderByTransactionDateDesc(Long loanApplicationId);
}
