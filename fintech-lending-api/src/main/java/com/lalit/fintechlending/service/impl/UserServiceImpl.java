package com.lalit.fintechlending.service.impl;

import com.lalit.fintechlending.dto.request.UserRegistrationRequest;
import com.lalit.fintechlending.dto.response.UserResponse;
import com.lalit.fintechlending.entity.User;
import com.lalit.fintechlending.exception.DuplicateResourceException;
import com.lalit.fintechlending.exception.ResourceNotFoundException;
import com.lalit.fintechlending.repository.UserRepository;
import com.lalit.fintechlending.security.CurrentUser;
import com.lalit.fintechlending.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse registerUser(UserRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A user with email " + request.getEmail() + " already exists");
        }
        if (userRepository.existsByPanNumber(request.getPanNumber())) {
            throw new DuplicateResourceException("A user with PAN " + request.getPanNumber() + " already exists");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .panNumber(request.getPanNumber())
                .annualIncome(request.getAnnualIncome())
                .employmentType(request.getEmploymentType())
                .creditScore(request.getCreditScore())
                .build();

        User saved = userRepository.save(user);
        return UserResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return UserResponse.fromEntity(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        return getUserById(CurrentUser.id());
    }
}
