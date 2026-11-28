package com.kmp.cargonaut.User;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "User data transfer object containing personal user information.")
public record UserDTO(

        @Valid
        @Schema(description = "Email of the user", example = "user@example.com")
        String email,

        @NotNull(message = "First name is mandatory.")
        @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters.")
        @Schema(description = "First name of the user", minLength = 2, maxLength = 50, example = "John")
        String firstName,

        @NotNull(message = "Last name is mandatory.")
        @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters.")
        @Schema(description = "Last name of the user", minLength = 2, maxLength = 50, example = "Doe")
        String lastName,

        @NotNull(message = "Birthday is mandatory.")
        @Past(message = "Birthday must be in the past.")
        @Adult(message= "User must be over 18 years old.")
        @Schema(description = "User's date of birth (must be in the past)", example = "1990-05-15")
        LocalDate birthday,

        @NotNull(message = "Phone number is mandatory.")
        @Pattern(
                regexp = "^[+]?[0-9]{10,15}$",
                message = "Phone number must be valid and contain 10-15 digits."
        )
        @Schema(description = "User's phone number (must contain 10-15 digits)", example = "+491234567890")
        String phone_number,

        @NotNull(message = "Other is mandatory")
        @Size(max = 5000, message = "Other field cannot exceed 5000 characters.")
        @Schema(description = "Additional user information (max 5000 characters)", maxLength = 5000, example = "User loves traveling and cycling.")
        String note
) {}
