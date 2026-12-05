package com.expensetracker.auth.authentication.dto;

import com.expensetracker.auth.user.AppUser;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        @JsonProperty("display_name") String displayName,
        @JsonProperty("created_at") Instant createdAt) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName(), user.getCreatedAt());
    }
}