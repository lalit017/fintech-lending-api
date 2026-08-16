package com.lalit.fintechlending.service;

import com.lalit.fintechlending.dto.request.UserRegistrationRequest;
import com.lalit.fintechlending.dto.response.UserResponse;

public interface UserService {

    UserResponse registerUser(UserRegistrationRequest request);

    UserResponse getUserById(Long id);

    UserResponse getCurrentUser();
}
