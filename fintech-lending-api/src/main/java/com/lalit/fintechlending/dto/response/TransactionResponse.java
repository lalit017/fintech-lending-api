package com.lalit.fintechlending.dto.response;

import com.lalit.fintechlending.entity.Transaction;
import com.lalit.fintechlending.entity.enums.TransactionStatus;
import com.lalit.fintechlending.entity.enums.TransactionType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class TransactionResponse {

    private Long id;
    private Long loanApplicationId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private TransactionStatus status;
    private String referenceNumber;
    private LocalDateTime transactionDate;

    public static TransactionResponse fromEntity(Transaction txn) {
        return TransactionResponse.builder()
                .id(txn.getId())
                .loanApplicationId(txn.getLoanApplication().getId())
                .transactionType(txn.getTransactionType())
                .amount(txn.getAmount())
                .status(txn.getStatus())
                .referenceNumber(txn.getReferenceNumber())
                .transactionDate(txn.getTransactionDate())
                .build();
    }
}
