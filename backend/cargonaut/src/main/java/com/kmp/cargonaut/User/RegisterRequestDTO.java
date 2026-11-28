package com.kmp.cargonaut.User;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "User registration request containing required account details.")
public class RegisterRequestDTO {
    @Valid

    @NotNull(message = "First name is mandatory.")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters.")
    @Schema(description = "User's first name", minLength = 2, maxLength = 50, example = "John")
    private String firstName;

    @NotNull(message = "Last name is mandatory.")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters.")
    @Schema(description = "User's last name", minLength = 2, maxLength = 50, example = "Doe")
    private String lastName;

    @NotNull(message = "Email is mandatory.")
    @Email(message = "Invalid email format.")
    @Schema(description = "User's email address", example = "user@example.com")
    private String email;

    @NotNull(message = "Password is mandatory.")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters.")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[#$%^&+=!]).*$",
            message = "Password must contain at least one digit, one uppercase letter, one lowercase letter, and one special character."
    )
    @Schema(description = "User's password", example = "SecureP@ssw0rd")
    private String password;

    @NotNull(message = "Birthday is mandatory.")
    @Past(message = "Birthday must be in the past.")
    @Adult(message = "User must be over 18 years old.")
    @Schema(description = "User's birth date. Has to be above 18", example = "1990-05-15")
    private LocalDate birthday;

    @NotNull(message = "Phone number is mandatory.")
    @Pattern(
            regexp = "^[+]?[0-9]{10,15}$",
            message = "Phone number must be valid and contain 10-15 digits."
    )
    @Schema(description = "User's phone number", example = "+491234567890")
    private String phone_number;


    public RegisterRequestDTO(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDate getBirthday() { return birthday; }

    public void setBirthday(LocalDate birthday) { this.birthday = birthday;}

    public String getPhone_number() { return phone_number; }

    public void setPhone_number(String phone_number) { this.phone_number = phone_number; }
}
