package com.lalit.fintechlending.service;

import com.lalit.fintechlending.dto.request.LoginRequest;
import com.lalit.fintechlending.dto.request.UserRegistrationRequest;
import com.lalit.fintechlending.dto.response.AuthResponse;

public interface AuthService {

    /** Registers a new user and immediately issues a token, so the person is logged in right away. */
    AuthResponse register(UserRegistrationRequest request);

    AuthResponse login(LoginRequest request);
}
