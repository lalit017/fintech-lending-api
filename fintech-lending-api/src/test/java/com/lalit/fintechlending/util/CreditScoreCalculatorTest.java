package com.lalit.fintechlending.util;

import com.lalit.fintechlending.entity.LoanApplication;
import com.lalit.fintechlending.entity.User;
import com.lalit.fintechlending.entity.enums.EmploymentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CreditScoreCalculatorTest {

    private CreditScoreCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new CreditScoreCalculator();
    }

    @Test
    void strongApplicant_shouldScoreAboveApprovalThreshold() {
        User user = User.builder()
                .fullName("Strong Applicant")
                .annualIncome(new BigDecimal("1200000"))
                .employmentType(EmploymentType.SALARIED)
                .creditScore(820)
                .build();

        LoanApplication loan = LoanApplication.builder()
                .loanAmount(new BigDecimal("200000"))
                .tenureMonths(24)
                .interestRate(new BigDecimal("12.00"))
                .build();

        int score = calculator.calculateRiskScore(user, loan);

        assertTrue(score >= 700, "Expected a strong applicant to clear the approval band, got " + score);
        assertTrue(score <= 900);
    }

    @Test
    void weakApplicant_shouldScoreBelowManualReviewThreshold() {
        User user = User.builder()
                .fullName("Weak Applicant")
                .annualIncome(new BigDecimal("240000"))
                .employmentType(EmploymentType.UNEMPLOYED)
                .creditScore(340)
                .build();

        LoanApplication loan = LoanApplication.builder()
                .loanAmount(new BigDecimal("500000"))
                .tenureMonths(12)
                .interestRate(new BigDecimal("12.00"))
                .build();

        int score = calculator.calculateRiskScore(user, loan);

        assertTrue(score < 550, "Expected a weak applicant to score below the manual review band, got " + score);
        assertTrue(score >= 300);
    }

    @Test
    void higherDebtToIncome_shouldLowerScoreThanLowerDebtToIncome() {
        User user = User.builder()
                .fullName("Borderline Applicant")
                .annualIncome(new BigDecimal("600000"))
                .employmentType(EmploymentType.SALARIED)
                .creditScore(700)
                .build();

        LoanApplication smallLoan = LoanApplication.builder()
                .loanAmount(new BigDecimal("50000"))
                .tenureMonths(24)
                .interestRate(new BigDecimal("12.00"))
                .build();

        LoanApplication largeLoan = LoanApplication.builder()
                .loanAmount(new BigDecimal("450000"))
                .tenureMonths(12)
                .interestRate(new BigDecimal("12.00"))
                .build();

        int scoreForSmallLoan = calculator.calculateRiskScore(user, smallLoan);
        int scoreForLargeLoan = calculator.calculateRiskScore(user, largeLoan);

        assertTrue(scoreForSmallLoan > scoreForLargeLoan,
                "A lower DTI ratio should yield a higher (safer) score");
    }

    @Test
    void estimateMonthlyInstalment_isPositiveAndReasonable() {
        BigDecimal emi = calculator.estimateMonthlyInstalment(new BigDecimal("120000"), new BigDecimal("12.00"), 12);
        assertTrue(emi.compareTo(BigDecimal.ZERO) > 0);
        // Principal 120000 + 12% annual interest over 12 months = 133200 total / 12 = 11100
        assertEquals(0, emi.compareTo(new BigDecimal("11100.00")));
    }
}
