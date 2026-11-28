package com.kmp.cargonaut.Auth;

import com.kmp.cargonaut.ErrorResponse;
import com.kmp.cargonaut.User.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication API", description = "Handles user login and registration.")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService customUserDetailsService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil,
            CustomUserDetailsService customUserDetailsService,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.customUserDetailsService = customUserDetailsService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(
            summary = "User login",
            description = "Authenticates a user and returns a JWT token upon successful login.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Login successful, JWT token returned.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = LoginResponseDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid credentials or incorrect password.",
                            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"message\": \"Password not matching\" }"))),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO loginReq) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginReq.getEmail(), loginReq.getPassword()));
            String email = authentication.getName();
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

            if (passwordEncoder.matches(loginReq.getPassword(), userDetails.getPassword())) {
                User user = userRepository.findUserByEmail(loginReq.getEmail());
                String token = jwtUtil.createToken(user);

                return ResponseEntity.ok(new LoginResponseDTO(
                        token,
                        user.getFirstName(),
                        user.getLastName()
                ));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("{ \"message\": \"Password not matching\" }");
            }

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("{ \"message\": \"Invalid credentials\" }");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("{ \"message\": \"Internal server error\" }");
        }
    }

    @Operation(
            summary = "User registration",
            description = "Registers a new user account with the provided details.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User registered successfully.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RegisterResponseDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Bad Request - Either the user already exists or validation failed.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequestDTO registerReq) {
        if (userRepository.existsByEmail(registerReq.getEmail())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("{ \"message\": \"User already exists\" }");
        }
        User user = new User(
                registerReq.getEmail(),
                passwordEncoder.encode(registerReq.getPassword()),
                registerReq.getFirstName(),
                registerReq.getLastName(),
                registerReq.getBirthday(),
                registerReq.getPhone_number()
        );

        userRepository.save(user);
        return ResponseEntity.ok(new RegisterResponseDTO(true, "Account created"));
    }
}
