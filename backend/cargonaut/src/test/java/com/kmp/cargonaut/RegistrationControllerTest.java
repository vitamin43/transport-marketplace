package com.kmp.cargonaut;

import com.kmp.cargonaut.Auth.AuthController;
import com.kmp.cargonaut.Auth.JwtAuthorizationFilter;
import com.kmp.cargonaut.Auth.JwtUtil;
import com.kmp.cargonaut.User.CustomUserDetailsService;
import com.kmp.cargonaut.User.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
public class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private CustomUserDetailsService userDetailsService;

    @MockBean
    private JwtAuthorizationFilter jwtAuthorizationFilter;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserRepository userRepository;

    private static final String REGISTER_ENDPOINT = "/auth/register";

    @Test
    void testFirstNameMissing() throws Exception {
        String json = """
            {
              "lastName": "Doe",
              "email": "john.doe@example.com",
              "password": "Password1!",
              "birthday": "1990-01-01",
              "phone_number": "+12345678901"
            }
        """;

        mockMvc.perform(post(REGISTER_ENDPOINT)
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").value("First name is mandatory."));
    }

    @Test
    void testFirstNameTooShort() throws Exception {
        String json = """
            {
              "firstName": "J",
              "lastName": "Doe",
              "email": "john.doe@example.com",
              "password": "Password1!",
              "birthday": "1990-01-01",
              "phone_number": "+12345678901"
            }
        """;

        mockMvc.perform(post(REGISTER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").value("First name must be between 2 and 50 characters."));
    }

    @Test
    void testLastNameMissing() throws Exception {
        String json = """
            {
              "firstName": "John",
              "email": "john.doe@example.com",
              "password": "Password1!",
              "birthday": "1990-01-01",
              "phone_number": "+12345678901"
            }
        """;

        mockMvc.perform(post(REGISTER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.lastName").value("Last name is mandatory."));
    }

    @Test
    void testInvalidEmail() throws Exception {
        String json = """
            {
              "firstName": "John",
              "lastName": "Doe",
              "email": "invalid-email",
              "password": "Password1!",
              "birthday": "1990-01-01",
              "phone_number": "+12345678901"
            }
        """;

        mockMvc.perform(post(REGISTER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("Invalid email format."));
    }

    @Test
    void testPasswordTooShort() throws Exception {
        String json = """
            {
              "firstName": "John",
              "lastName": "Doe",
              "email": "john.doe@example.com",
              "password": "Short1!",
              "birthday": "1990-01-01",
              "phone_number": "+12345678901"
            }
        """;

        mockMvc.perform(post(REGISTER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value("Password must be between 8 and 100 characters."));
    }

    @Test
    void testBirthdayMissing() throws Exception {
        String json = """
            {
              "firstName": "John",
              "lastName": "Doe",
              "email": "john.doe@example.com",
              "password": "Password1!",
              "phone_number": "+12345678901"
            }
        """;

        mockMvc.perform(post(REGISTER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.birthday").value("Birthday is mandatory."));
    }

    @Test
    void testUnderageUser() throws Exception {
        String json = """
            {
              "firstName": "John",
              "lastName": "Doe",
              "email": "john.doe@example.com",
              "password": "Password1!",
              "birthday": "2010-01-01",
              "phone_number": "+12345678901"
            }
        """;

        mockMvc.perform(post(REGISTER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.birthday").value("User must be over 18 years old."));
    }

    @Test
    void testValidRegistration() throws Exception {
        String json = """
            {
              "firstName": "John",
              "lastName": "Doe",
              "email": "john.doe@example.com",
              "password": "Password1!",
              "birthday": "1990-01-01",
              "phone_number": "+12345678901"
            }
        """;

        mockMvc.perform(post(REGISTER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Account created"));
    }
}