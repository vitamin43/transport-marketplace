package com.kmp.cargonaut.User;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Represents a user in a messaging context.")
public record UserMessageDTO(
        @Schema(description = "Email of the user", example = "user@example.com")
        String email,

        @Schema(description = "First name of the user", example = "John")
        String firstName,

        @Schema(description = "Last name of the user", example = "Doe")
        String lastName
) {}
