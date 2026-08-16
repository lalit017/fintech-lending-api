package com.lalit.fintechlending.controller;

import com.lalit.fintechlending.dto.response.UserResponse;
import com.lalit.fintechlending.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Applicant profile lookup. Registration lives under /api/v1/auth/register.")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Fetch the logged-in user's own profile", description = "Resolved from the JWT - no id needs to be supplied.")
    public ResponseEntity<UserResponse> getCurrentUser() {
        return ResponseEntity.ok(userService.getCurrentUser());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fetch a user profile by id")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }
}
