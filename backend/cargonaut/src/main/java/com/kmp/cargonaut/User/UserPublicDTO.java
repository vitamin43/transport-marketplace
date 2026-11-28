package com.kmp.cargonaut.User;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UserPublicDTO(
        @Schema(description = "Email of the user", example = "user@example.com")
        String email,

        @Schema(description = "First name of the user", minLength = 2, maxLength = 50, example = "John")
        String firstName,

        @Schema(description = "Last public name of the user. Only first letter is given", example = "D.")
        String lastName,

        @Schema(description = "User's date of birth", example = "1990-05-15")
        LocalDate birthday,

        @Schema(description = "Additional user information (max 5000 characters)", maxLength = 5000, example = "User loves traveling and cycling.")
        String note
) {
}
