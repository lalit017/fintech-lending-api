package com.lalit.fintechlending.entity.enums;

/**
 * Employment category of the applicant. Used as an input signal by the
 * {@code CreditDecisionEngine} since income stability materially affects
 * default risk.
 */
public enum EmploymentType {
    SALARIED,
    SELF_EMPLOYED,
    BUSINESS_OWNER,
    STUDENT,
    UNEMPLOYED
}
