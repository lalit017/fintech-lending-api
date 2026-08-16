package com.lalit.fintechlending.dto.response;

import com.lalit.fintechlending.entity.CreditDecision;
import com.lalit.fintechlending.entity.enums.DecisionType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class CreditDecisionResponse {

    private Long id;
    private Long loanApplicationId;
    private Integer riskScore;
    private DecisionType decisionType;
    private BigDecimal approvedAmount;
    private BigDecimal approvedInterestRate;
    private String remarks;
    private LocalDateTime decidedAt;

    public static CreditDecisionResponse fromEntity(CreditDecision decision) {
        return CreditDecisionResponse.builder()
                .id(decision.getId())
                .loanApplicationId(decision.getLoanApplication().getId())
                .riskScore(decision.getRiskScore())
                .decisionType(decision.getDecisionType())
                .approvedAmount(decision.getApprovedAmount())
                .approvedInterestRate(decision.getApprovedInterestRate())
                .remarks(decision.getRemarks())
                .decidedAt(decision.getDecidedAt())
                .build();
    }
}
