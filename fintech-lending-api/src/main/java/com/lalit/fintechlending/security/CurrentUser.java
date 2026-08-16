package com.lalit.fintechlending.security;

import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Reads the current authenticated user's id, as set by
 * {@link JwtAuthenticationFilter}. Controllers use this instead of
 * accepting a userId from the client, so one logged-in user can never
 * read or act on another user's loans.
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static Long id() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return (Long) principal;
    }
}
