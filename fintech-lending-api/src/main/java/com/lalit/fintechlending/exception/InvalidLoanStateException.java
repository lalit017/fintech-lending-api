package com.lalit.fintechlending.exception;

/**
 * Raised when an operation is attempted on a {@code LoanApplication} that
 * is not in the correct state for it, e.g. trying to disburse a loan that
 * has not yet been approved.
 */
public class InvalidLoanStateException extends RuntimeException {
    public InvalidLoanStateException(String message) {
        super(message);
    }
}
