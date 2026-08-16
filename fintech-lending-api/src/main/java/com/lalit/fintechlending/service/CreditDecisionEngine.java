package com.lalit.fintechlending.service;

import com.lalit.fintechlending.entity.CreditDecision;
import com.lalit.fintechlending.entity.LoanApplication;
import com.lalit.fintechlending.entity.User;
import com.lalit.fintechlending.entity.enums.DecisionType;
import com.lalit.fintechlending.util.CreditScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Encapsulates the underwriting policy: converts a composite risk score
 * into a {@link DecisionType}, an approved amount, and a risk-adjusted
 * interest rate.
 * <p>
 * Thresholds are simple constants here so the whole policy is visible and
 * auditable in one place - in a production system these would typically
 * be externalised into configuration or a rules engine.
 */
@Component
@RequiredArgsConstructor
public class CreditDecisionEngine {

    private static final int APPROVAL_THRESHOLD = 700;
    private static final int MANUAL_REVIEW_THRESHOLD = 550;

    private final CreditScoreCalculator creditScoreCalculator;

    public CreditDecision evaluate(User user, LoanApplication loan) {
        int riskScore = creditScoreCalculator.calculateRiskScore(user, loan);
        DecisionType decisionType = classify(riskScore);

        CreditDecision.CreditDecisionBuilder decisionBuilder = CreditDecision.builder()
                .loanApplication(loan)
                .riskScore(riskScore)
                .decisionType(decisionType);

        switch (decisionType) {
            case APPROVED -> {
                BigDecimal approvedAmount = calculateApprovedAmount(riskScore, loan.getLoanAmount());
                BigDecimal riskAdjustedRate = calculateRiskAdjustedRate(riskScore, loan.getInterestRate());
                decisionBuilder
                        .approvedAmount(approvedAmount)
                        .approvedInterestRate(riskAdjustedRate)
                        .remarks("Auto-approved: risk score " + riskScore + " cleared the "
                                + APPROVAL_THRESHOLD + " threshold.");
            }
            case MANUAL_REVIEW -> decisionBuilder.remarks(
                    "Routed to manual underwriting: risk score " + riskScore
                            + " falls between " + MANUAL_REVIEW_THRESHOLD + " and " + APPROVAL_THRESHOLD + ".");
            case REJECTED -> decisionBuilder.remarks(
                    "Auto-rejected: risk score " + riskScore + " is below the minimum threshold of "
                            + MANUAL_REVIEW_THRESHOLD + ".");
        }

        return decisionBuilder.build();
    }

    private DecisionType classify(int riskScore) {
        if (riskScore >= APPROVAL_THRESHOLD) {
            return DecisionType.APPROVED;
        }
        if (riskScore >= MANUAL_REVIEW_THRESHOLD) {
            return DecisionType.MANUAL_REVIEW;
        }
        return DecisionType.REJECTED;
    }

    /** Higher-risk-but-still-approved borrowers are sanctioned a fraction of the requested amount. */
    private BigDecimal calculateApprovedAmount(int riskScore, BigDecimal requestedAmount) {
        if (riskScore >= 800) {
            return requestedAmount;
        }
        // Linear haircut between the approval threshold (700) and 800: up to 15% reduction.
        BigDecimal maxHaircut = new BigDecimal("0.15");
        BigDecimal range = new BigDecimal("100"); // 800 - 700
        BigDecimal position = new BigDecimal(800 - riskScore);
        BigDecimal haircut = maxHaircut.multiply(position).divide(range, 10, RoundingMode.HALF_UP);
        BigDecimal factor = BigDecimal.ONE.subtract(haircut);
        return requestedAmount.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    /** Lower risk scores earn a discount off the base rate; higher risk within the approved band costs more. */
    private BigDecimal calculateRiskAdjustedRate(int riskScore, BigDecimal baseRate) {
        BigDecimal adjustment;
        if (riskScore >= 850) {
            adjustment = new BigDecimal("-1.50");
        } else if (riskScore >= 800) {
            adjustment = new BigDecimal("-0.75");
        } else if (riskScore >= 750) {
            adjustment = BigDecimal.ZERO;
        } else {
            adjustment = new BigDecimal("1.25");
        }
        BigDecimal adjusted = baseRate.add(adjustment);
        BigDecimal floor = new BigDecimal("6.00");
        return adjusted.compareTo(floor) < 0 ? floor : adjusted.setScale(2, RoundingMode.HALF_UP);
    }
}
