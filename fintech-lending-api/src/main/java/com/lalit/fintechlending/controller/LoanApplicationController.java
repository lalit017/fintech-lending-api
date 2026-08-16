package com.lalit.fintechlending.controller;

import com.lalit.fintechlending.dto.request.LoanApplicationRequest;
import com.lalit.fintechlending.dto.request.RepaymentRequest;
import com.lalit.fintechlending.dto.response.CreditDecisionResponse;
import com.lalit.fintechlending.dto.response.LoanApplicationResponse;
import com.lalit.fintechlending.dto.response.TransactionResponse;
import com.lalit.fintechlending.service.LoanApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
@Tag(name = "Loans", description = "Loan origination, credit decisioning, and disbursement workflow")
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;

    @PostMapping("/apply")
    @Operation(summary = "Submit a new loan application")
    public ResponseEntity<LoanApplicationResponse> apply(@Valid @RequestBody LoanApplicationRequest request) {
        LoanApplicationResponse response = loanApplicationService.applyForLoan(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fetch a loan application by id", description = "Only succeeds if the loan belongs to the authenticated caller.")
    public ResponseEntity<LoanApplicationResponse> getLoan(@PathVariable Long id) {
        return ResponseEntity.ok(loanApplicationService.getLoanById(id));
    }

    @GetMapping("/me")
    @Operation(summary = "List the authenticated user's own loan applications", description = "Most recent first - backs the 'My Loans' dashboard view.")
    public ResponseEntity<List<LoanApplicationResponse>> getMyLoans() {
        return ResponseEntity.ok(loanApplicationService.getMyLoans());
    }

    @PostMapping("/{id}/decision")
    @Operation(summary = "Run the credit decision engine against a pending loan",
            description = "Computes a composite risk score and returns APPROVED, REJECTED, or MANUAL_REVIEW.")
    public ResponseEntity<CreditDecisionResponse> evaluate(@PathVariable Long id) {
        return ResponseEntity.ok(loanApplicationService.evaluateLoan(id));
    }

    @GetMapping("/{id}/decision")
    @Operation(summary = "Fetch the most recent credit decision for a loan")
    public ResponseEntity<CreditDecisionResponse> getDecision(@PathVariable Long id) {
        return ResponseEntity.ok(loanApplicationService.getDecisionForLoan(id));
    }

    @PostMapping("/{id}/disburse")
    @Operation(summary = "Disburse an approved loan", description = "Transitions the loan to DISBURSED and records the disbursement transaction.")
    public ResponseEntity<TransactionResponse> disburse(@PathVariable Long id) {
        return ResponseEntity.ok(loanApplicationService.disburseLoan(id));
    }

    @PostMapping("/{id}/repayments")
    @Operation(summary = "Record a repayment instalment against a disbursed loan")
    public ResponseEntity<TransactionResponse> repay(@PathVariable Long id, @Valid @RequestBody RepaymentRequest request) {
        TransactionResponse response = loanApplicationService.recordRepayment(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/transactions")
    @Operation(summary = "List all transactions (disbursement + repayments) for a loan")
    public ResponseEntity<List<TransactionResponse>> getTransactions(@PathVariable Long id) {
        return ResponseEntity.ok(loanApplicationService.getTransactionsForLoan(id));
    }
}
