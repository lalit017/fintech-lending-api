package com.lalit.fintechlending.repository;

import com.lalit.fintechlending.entity.LoanApplication;
import com.lalit.fintechlending.entity.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    List<LoanApplication> findByUserId(Long userId);

    List<LoanApplication> findByStatus(LoanStatus status);
}
