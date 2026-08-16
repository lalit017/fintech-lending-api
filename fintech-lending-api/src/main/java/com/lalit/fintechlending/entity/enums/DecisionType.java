package com.lalit.fintechlending.entity.enums;

/**
 * Outcome produced by the {@code CreditDecisionEngine} for a loan
 * application.
 */
public enum DecisionType {
    /** Risk score clears the auto-approval threshold. */
    APPROVED,
    /** Risk score falls below the minimum acceptable threshold. */
    REJECTED,
    /** Score is borderline; routed to a human underwriter. */
    MANUAL_REVIEW
}
