package com.lalit.fintechlending.dto.response;

import com.lalit.fintechlending.entity.LoanApplication;
import com.lalit.fintechlending.entity.enums.LoanStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class LoanApplicationResponse {

    private Long id;
    private Long userId;
    private String applicantName;
    private BigDecimal loanAmount;
    private Integer tenureMonths;
    private String purpose;
    private BigDecimal interestRate;
    private LoanStatus status;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;

    public static LoanApplicationResponse fromEntity(LoanApplication loan) {
        return LoanApplicationResponse.builder()
                .id(loan.getId())
                .userId(loan.getUser().getId())
                .applicantName(loan.getUser().getFullName())
                .loanAmount(loan.getLoanAmount())
                .tenureMonths(loan.getTenureMonths())
                .purpose(loan.getPurpose())
                .interestRate(loan.getInterestRate())
                .status(loan.getStatus())
                .appliedAt(loan.getAppliedAt())
                .updatedAt(loan.getUpdatedAt())
                .build();
    }
}
