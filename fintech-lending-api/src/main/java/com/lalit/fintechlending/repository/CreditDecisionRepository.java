package com.lalit.fintechlending.repository;

import com.lalit.fintechlending.entity.CreditDecision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CreditDecisionRepository extends JpaRepository<CreditDecision, Long> {

    Optional<CreditDecision> findByLoanApplicationId(Long loanApplicationId);
}
