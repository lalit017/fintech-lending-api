package com.lalit.fintechlending.entity.enums;

/**
 * Lifecycle states of a {@code LoanApplication}.
 *
 * <pre>
 * PENDING -&gt; UNDER_REVIEW -&gt; APPROVED -&gt; DISBURSED -&gt; CLOSED
 *                          \-&gt; REJECTED
 * </pre>
 */
public enum LoanStatus {
    PENDING,
    UNDER_REVIEW,
    APPROVED,
    REJECTED,
    DISBURSED,
    CLOSED
}
