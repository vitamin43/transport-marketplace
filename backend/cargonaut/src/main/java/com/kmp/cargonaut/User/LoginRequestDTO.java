package com.kmp.cargonaut.User;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Login request containing user email and password.")
public class LoginRequestDTO {

    @Schema(description = "User email address", example = "user@example.com")
    private String email;

    @Schema(description = "User password", example = "SecureP@ssw0rd")
    private String password;

    public LoginRequestDTO(String email, String password) {
        this.email = email;
        this.password = password;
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
}
