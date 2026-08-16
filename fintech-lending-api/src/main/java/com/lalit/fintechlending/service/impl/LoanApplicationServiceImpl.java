package com.lalit.fintechlending.service.impl;

import com.lalit.fintechlending.dto.request.LoanApplicationRequest;
import com.lalit.fintechlending.dto.request.RepaymentRequest;
import com.lalit.fintechlending.dto.response.CreditDecisionResponse;
import com.lalit.fintechlending.dto.response.LoanApplicationResponse;
import com.lalit.fintechlending.dto.response.TransactionResponse;
import com.lalit.fintechlending.entity.CreditDecision;
import com.lalit.fintechlending.entity.LoanApplication;
import com.lalit.fintechlending.entity.Transaction;
import com.lalit.fintechlending.entity.User;
import com.lalit.fintechlending.entity.enums.DecisionType;
import com.lalit.fintechlending.entity.enums.LoanStatus;
import com.lalit.fintechlending.entity.enums.TransactionStatus;
import com.lalit.fintechlending.entity.enums.TransactionType;
import com.lalit.fintechlending.exception.AccessDeniedException;
import com.lalit.fintechlending.exception.InvalidLoanStateException;
import com.lalit.fintechlending.exception.ResourceNotFoundException;
import com.lalit.fintechlending.repository.CreditDecisionRepository;
import com.lalit.fintechlending.repository.LoanApplicationRepository;
import com.lalit.fintechlending.repository.TransactionRepository;
import com.lalit.fintechlending.repository.UserRepository;
import com.lalit.fintechlending.security.CurrentUser;
import com.lalit.fintechlending.service.CreditDecisionEngine;
import com.lalit.fintechlending.service.LoanApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanApplicationServiceImpl implements LoanApplicationService {

    /** Standard base annual interest rate quoted at application time, before risk adjustment. */
    private static final BigDecimal BASE_INTEREST_RATE = new BigDecimal("12.00");

    private final LoanApplicationRepository loanApplicationRepository;
    private final UserRepository userRepository;
    private final CreditDecisionRepository creditDecisionRepository;
    private final TransactionRepository transactionRepository;
    private final CreditDecisionEngine creditDecisionEngine;

    @Override
    @Transactional
    public LoanApplicationResponse applyForLoan(LoanApplicationRequest request) {
        Long currentUserId = CurrentUser.id();
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + currentUserId));

        LoanApplication loan = LoanApplication.builder()
                .user(user)
                .loanAmount(request.getLoanAmount())
                .tenureMonths(request.getTenureMonths())
                .purpose(request.getPurpose())
                .interestRate(BASE_INTEREST_RATE)
                .status(LoanStatus.PENDING)
                .build();

        LoanApplication saved = loanApplicationRepository.save(loan);
        return LoanApplicationResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanApplicationResponse getLoanById(Long id) {
        return LoanApplicationResponse.fromEntity(fetchOwnedLoan(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanApplicationResponse> getMyLoans() {
        return loanApplicationRepository.findByUserId(CurrentUser.id()).stream()
                .sorted((a, b) -> b.getAppliedAt().compareTo(a.getAppliedAt()))
                .map(LoanApplicationResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public CreditDecisionResponse evaluateLoan(Long loanId) {
        LoanApplication loan = fetchOwnedLoan(loanId);

        if (loan.getStatus() != LoanStatus.PENDING && loan.getStatus() != LoanStatus.UNDER_REVIEW) {
            throw new InvalidLoanStateException(
                    "Loan " + loanId + " cannot be evaluated from status " + loan.getStatus());
        }

        CreditDecision decision = creditDecisionEngine.evaluate(loan.getUser(), loan);

        // Replace any prior decision (re-evaluation) to keep one active decision per loan.
        creditDecisionRepository.findByLoanApplicationId(loanId)
                .ifPresent(creditDecisionRepository::delete);
        CreditDecision savedDecision = creditDecisionRepository.save(decision);

        loan.setStatus(decision.getDecisionType() == DecisionType.APPROVED
                ? LoanStatus.APPROVED
                : decision.getDecisionType() == DecisionType.REJECTED
                        ? LoanStatus.REJECTED
                        : LoanStatus.UNDER_REVIEW);
        loanApplicationRepository.save(loan);

        return CreditDecisionResponse.fromEntity(savedDecision);
    }

    @Override
    @Transactional(readOnly = true)
    public CreditDecisionResponse getDecisionForLoan(Long loanId) {
        fetchOwnedLoan(loanId); // enforces the loan belongs to the caller before exposing its decision
        CreditDecision decision = creditDecisionRepository.findByLoanApplicationId(loanId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No credit decision has been made yet for loan id: " + loanId));
        return CreditDecisionResponse.fromEntity(decision);
    }

    @Override
    @Transactional
    public TransactionResponse disburseLoan(Long loanId) {
        LoanApplication loan = fetchOwnedLoan(loanId);

        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new InvalidLoanStateException(
                    "Loan " + loanId + " must be APPROVED before disbursement (current status: " + loan.getStatus() + ")");
        }

        CreditDecision decision = creditDecisionRepository.findByLoanApplicationId(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("No credit decision found for loan id: " + loanId));

        Transaction disbursement = Transaction.builder()
                .loanApplication(loan)
                .transactionType(TransactionType.DISBURSEMENT)
                .amount(decision.getApprovedAmount())
                .status(TransactionStatus.SUCCESS)
                .build();
        Transaction saved = transactionRepository.save(disbursement);

        loan.setStatus(LoanStatus.DISBURSED);
        loanApplicationRepository.save(loan);

        return TransactionResponse.fromEntity(saved);
    }

    @Override
    @Transactional
    public TransactionResponse recordRepayment(Long loanId, RepaymentRequest request) {
        LoanApplication loan = fetchOwnedLoan(loanId);

        if (loan.getStatus() != LoanStatus.DISBURSED) {
            throw new InvalidLoanStateException(
                    "Loan " + loanId + " must be DISBURSED before repayments can be recorded (current status: "
                            + loan.getStatus() + ")");
        }

        Transaction repayment = Transaction.builder()
                .loanApplication(loan)
                .transactionType(TransactionType.REPAYMENT)
                .amount(request.getAmount())
                .status(TransactionStatus.SUCCESS)
                .build();
        Transaction saved = transactionRepository.save(repayment);

        return TransactionResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsForLoan(Long loanId) {
        fetchOwnedLoan(loanId); // validates existence
        return transactionRepository.findByLoanApplicationIdOrderByTransactionDateDesc(loanId).stream()
                .map(TransactionResponse::fromEntity)
                .toList();
    }

    /**
     * Fetches a loan by id and verifies it belongs to the currently authenticated
     * user. This is what makes "one account can't see another account's loans"
     * true in practice, not just in the UI - even a client that guesses IDs
     * gets a 403, not the data.
     */
    private LoanApplication fetchOwnedLoan(Long id) {
        LoanApplication loan = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found with id: " + id));

        if (!loan.getUser().getId().equals(CurrentUser.id())) {
            throw new AccessDeniedException("Loan application " + id + " does not belong to the current user");
        }
        return loan;
    }
}
