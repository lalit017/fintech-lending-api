package com.lalit.fintechlending.service;

import com.lalit.fintechlending.entity.CreditDecision;
import com.lalit.fintechlending.entity.LoanApplication;
import com.lalit.fintechlending.entity.User;
import com.lalit.fintechlending.entity.enums.DecisionType;
import com.lalit.fintechlending.entity.enums.EmploymentType;
import com.lalit.fintechlending.util.CreditScoreCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CreditDecisionEngineTest {

    private final CreditDecisionEngine engine = new CreditDecisionEngine(new CreditScoreCalculator());

    @Test
    void strongApplicant_isApprovedForFullAmountAtDiscountedRate() {
        User user = User.builder()
                .fullName("Strong Applicant")
                .annualIncome(new BigDecimal("1500000"))
                .employmentType(EmploymentType.SALARIED)
                .creditScore(880)
                .build();

        LoanApplication loan = LoanApplication.builder()
                .loanAmount(new BigDecimal("100000"))
                .tenureMonths(12)
                .interestRate(new BigDecimal("12.00"))
                .build();

        CreditDecision decision = engine.evaluate(user, loan);

        assertEquals(DecisionType.APPROVED, decision.getDecisionType());
        assertEquals(0, decision.getApprovedAmount().compareTo(new BigDecimal("100000.00")));
        assertTrue(decision.getApprovedInterestRate().compareTo(new BigDecimal("12.00")) < 0,
                "A very safe applicant should receive a rate discount");
    }

    @Test
    void weakApplicant_isRejected() {
        User user = User.builder()
                .fullName("Weak Applicant")
                .annualIncome(new BigDecimal("180000"))
                .employmentType(EmploymentType.UNEMPLOYED)
                .creditScore(320)
                .build();

        LoanApplication loan = LoanApplication.builder()
                .loanAmount(new BigDecimal("400000"))
                .tenureMonths(12)
                .interestRate(new BigDecimal("12.00"))
                .build();

        CreditDecision decision = engine.evaluate(user, loan);

        assertEquals(DecisionType.REJECTED, decision.getDecisionType());
        assertNull(decision.getApprovedAmount());
    }
}
