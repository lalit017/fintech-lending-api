package com.lalit.fintechlending.entity;

import com.lalit.fintechlending.entity.enums.EmploymentType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A registered platform user who can apply for one or more loans.
 * <p>
 * {@code creditScore} models an external credit-bureau score (e.g. CIBIL)
 * fetched at onboarding time; in this simulation it is supplied at
 * registration to keep the service self-contained and free of third-party
 * dependencies.
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_user_email", columnList = "email", unique = true),
        @Index(name = "idx_user_pan", columnList = "panNumber", unique = true)
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 15)
    private String phone;

    @Column(nullable = false, unique = true, length = 10)
    private String panNumber;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal annualIncome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmploymentType employmentType;

    @Column(nullable = false, length = 150)
    private String password;

    /** Simulated external bureau score, typically in the 300-900 range. */
    @Column(nullable = false)
    private Integer creditScore;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
