package com.lalit.fintechlending.service.impl;

import com.lalit.fintechlending.dto.request.LoginRequest;
import com.lalit.fintechlending.dto.request.UserRegistrationRequest;
import com.lalit.fintechlending.dto.response.AuthResponse;
import com.lalit.fintechlending.entity.User;
import com.lalit.fintechlending.exception.DuplicateResourceException;
import com.lalit.fintechlending.exception.InvalidCredentialsException;
import com.lalit.fintechlending.repository.UserRepository;
import com.lalit.fintechlending.security.JwtService;
import com.lalit.fintechlending.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse register(UserRegistrationRequest request) {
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
        return buildAuthResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .build();
    }
}
