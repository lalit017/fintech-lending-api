package com.lalit.fintechlending.dto.response;

import com.lalit.fintechlending.entity.User;
import com.lalit.fintechlending.entity.enums.EmploymentType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class UserResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private BigDecimal annualIncome;
    private EmploymentType employmentType;
    private Integer creditScore;
    private LocalDateTime createdAt;

    public static UserResponse fromEntity(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .annualIncome(user.getAnnualIncome())
                .employmentType(user.getEmploymentType())
                .creditScore(user.getCreditScore())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
