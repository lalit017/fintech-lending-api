package com.lalit.fintechlending.service;

import com.lalit.fintechlending.dto.request.LoanApplicationRequest;
import com.lalit.fintechlending.dto.request.RepaymentRequest;
import com.lalit.fintechlending.dto.response.CreditDecisionResponse;
import com.lalit.fintechlending.dto.response.LoanApplicationResponse;
import com.lalit.fintechlending.dto.response.TransactionResponse;

import java.util.List;

public interface LoanApplicationService {

    /** Applies for a loan on behalf of the currently authenticated user (derived from the JWT). */
    LoanApplicationResponse applyForLoan(LoanApplicationRequest request);

    /** Fetches a loan by id; throws if it doesn't belong to the current user. */
    LoanApplicationResponse getLoanById(Long id);

    /** Every loan belonging to the currently authenticated user, most recent first. */
    List<LoanApplicationResponse> getMyLoans();

    CreditDecisionResponse evaluateLoan(Long loanId);

    CreditDecisionResponse getDecisionForLoan(Long loanId);

    TransactionResponse disburseLoan(Long loanId);

    TransactionResponse recordRepayment(Long loanId, RepaymentRequest request);

    List<TransactionResponse> getTransactionsForLoan(Long loanId);
}
