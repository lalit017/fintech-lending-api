package com.lalit.fintechlending.util;

import com.lalit.fintechlending.entity.LoanApplication;
import com.lalit.fintechlending.entity.User;
import com.lalit.fintechlending.entity.enums.EmploymentType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Deterministic, explainable rule-based risk scoring model.
 * <p>
 * This intentionally avoids being a black box: every weight below maps to
 * a real underwriting signal (bureau score, debt-to-income ratio,
 * employment stability, loan tenure). The output is a composite score on
 * the standard 300-900 bureau scale so it can be reasoned about the same
 * way a real credit score is.
 * <p>
 * Weighting:
 * <ul>
 *     <li>50% - applicant's existing bureau credit score</li>
 *     <li>30% - debt-to-income ratio implied by the requested EMI</li>
 *     <li>20% - employment-type stability factor</li>
 * </ul>
 */
@Component
public class CreditScoreCalculator {

    private static final int MIN_SCORE = 300;
    private static final int MAX_SCORE = 900;

    private static final BigDecimal BUREAU_WEIGHT = new BigDecimal("0.50");
    private static final BigDecimal DTI_WEIGHT = new BigDecimal("0.30");
    private static final BigDecimal EMPLOYMENT_WEIGHT = new BigDecimal("0.20");

    /**
     * Computes the composite risk score for a proposed loan.
     *
     * @param user the applicant
     * @param loan the loan application under evaluation
     * @return an integer score in the range [300, 900]; higher is safer
     */
    public int calculateRiskScore(User user, LoanApplication loan) {
        BigDecimal bureauComponent = normalizedBureauScore(user.getCreditScore());
        BigDecimal dtiComponent = debtToIncomeComponent(user, loan);
        BigDecimal employmentComponent = employmentStabilityComponent(user.getEmploymentType());

        BigDecimal composite = bureauComponent.multiply(BUREAU_WEIGHT)
                .add(dtiComponent.multiply(DTI_WEIGHT))
                .add(employmentComponent.multiply(EMPLOYMENT_WEIGHT));

        int score = MIN_SCORE + composite.multiply(new BigDecimal(MAX_SCORE - MIN_SCORE))
                .setScale(0, RoundingMode.HALF_UP)
                .intValue();

        return Math.max(MIN_SCORE, Math.min(MAX_SCORE, score));
    }

    /** Estimated monthly instalment using flat-rate approximation, for DTI purposes. */
    public BigDecimal estimateMonthlyInstalment(BigDecimal principal, BigDecimal annualInterestRate, int tenureMonths) {
        BigDecimal totalInterest = principal
                .multiply(annualInterestRate)
                .divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP)
                .multiply(new BigDecimal(tenureMonths))
                .divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);

        BigDecimal totalPayable = principal.add(totalInterest);
        return totalPayable.divide(new BigDecimal(tenureMonths), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal normalizedBureauScore(Integer bureauScore) {
        // Normalize the 300-900 bureau score into a 0-1 range.
        BigDecimal clamped = new BigDecimal(Math.max(MIN_SCORE, Math.min(MAX_SCORE, bureauScore)));
        return clamped.subtract(new BigDecimal(MIN_SCORE))
                .divide(new BigDecimal(MAX_SCORE - MIN_SCORE), 10, RoundingMode.HALF_UP);
    }

    private BigDecimal debtToIncomeComponent(User user, LoanApplication loan) {
        BigDecimal monthlyIncome = user.getAnnualIncome().divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);
        if (monthlyIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal estimatedEmi = estimateMonthlyInstalment(loan.getLoanAmount(), loan.getInterestRate(), loan.getTenureMonths());
        BigDecimal dtiRatio = estimatedEmi.divide(monthlyIncome, 10, RoundingMode.HALF_UP);

        // A DTI ratio at or below 20% is treated as ideal (component = 1.0);
        // it degrades linearly to 0 as DTI approaches or exceeds 60%.
        BigDecimal idealDti = new BigDecimal("0.20");
        BigDecimal unacceptableDti = new BigDecimal("0.60");

        if (dtiRatio.compareTo(idealDti) <= 0) {
            return BigDecimal.ONE;
        }
        if (dtiRatio.compareTo(unacceptableDti) >= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal range = unacceptableDti.subtract(idealDti);
        BigDecimal position = unacceptableDti.subtract(dtiRatio);
        return position.divide(range, 10, RoundingMode.HALF_UP);
    }

    private BigDecimal employmentStabilityComponent(EmploymentType type) {
        return switch (type) {
            case SALARIED -> new BigDecimal("1.00");
            case BUSINESS_OWNER -> new BigDecimal("0.85");
            case SELF_EMPLOYED -> new BigDecimal("0.70");
            case STUDENT -> new BigDecimal("0.35");
            case UNEMPLOYED -> new BigDecimal("0.10");
        };
    }
}
