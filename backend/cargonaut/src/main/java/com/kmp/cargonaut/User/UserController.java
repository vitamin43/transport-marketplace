package com.kmp.cargonaut.User;

import com.kmp.cargonaut.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;

@CrossOrigin
@RestController
@RequestMapping("/private/user")
@Tag(name = "User API", description = "Handles user information and account balance.")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Get user information",
            description = "Returns the user's stored profile information.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User information retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDTO.class))),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User does not have access",
                            content = @Content())
            }
    )
    @GetMapping
    public ResponseEntity<UserDTO> getUserInformation(
            @AuthenticationPrincipal
            @Parameter(description = "Email of the authenticated user") String email) {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    @Operation(
            summary = "Get user email",
            description = "Returns the user's stored email.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User email retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(type = "string"))),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User does not have access",
                            content = @Content())
            }
    )
    @GetMapping("/email")
    public ResponseEntity<String> getUserEmail(
            @AuthenticationPrincipal
            @Parameter(description = "Email of the authenticated user") String email) {
        return ResponseEntity.ok(email);
    }

    @Operation(
            summary = "Update user information",
            description = "Updates the user's profile information. The request body must follow the defined validation rules.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User information updated successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error - occurs if the request does not meet the required constraints.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User does not have access",
                            content = @Content())
            }
    )
    @PutMapping
    public ResponseEntity<UserDTO> updateUserInformation(@AuthenticationPrincipal String email,
                                                         @RequestBody @Valid UserDTO userDTO) {
        return ResponseEntity.ok(userService.updateUserByEmail(email, userDTO));
    }


    @Operation(
            summary = "Get user balance",
            description = "Returns the user's current account balance.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Balance retrieved successfully"),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User does not have access",
                            content = @Content())
            }
    )
    @GetMapping("/credit")
    public ResponseEntity<BigDecimal> getUserBalance(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(userService.getCredit(email));
    }

    @Operation(
            summary = "Top up user balance",
            description = "Increases the user's account balance by the specified amount.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Balance topped up successfully"),
                    @ApiResponse(responseCode = "403", description = "Unauthorized - User is not authenticated",
                            content = @Content())
            }
    )
    @PutMapping("/topUp")
    public ResponseEntity<BigDecimal> topUpUserCredit(@AuthenticationPrincipal String email,
                                                      @RequestBody BigDecimal amount) {
        return ResponseEntity.ok(userService.topUpCredit(email, amount));
    }

    @Operation(
            summary = "Upload profile image",
            description = "Uploads a new profile picture for the user.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "File uploaded successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid file type"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @PostMapping(value = "/uploadPI", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadProfileImage(@AuthenticationPrincipal String email,
                                                     @RequestParam("file") MultipartFile file) {
        try {
            userService.storeFile(file, email);
            return ResponseEntity.ok("File uploaded successfully");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File upload failed");
        }
    }

    @Operation(
            summary = "Delete profile image",
            description = "Deletes the user's profile picture.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile image deleted successfully"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @DeleteMapping("/deletePI")
    public ResponseEntity<String> deleteProfileImage(@AuthenticationPrincipal String email) {
        try {
            userService.deleteStoreFile(email);
            return ResponseEntity.ok("Profile image deleted successfully.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @Operation(
            summary = "Get profile image",
            description = "Retrieves the user's profile picture.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile image retrieved successfully",
                            content = @Content(mediaType = "image/jpeg")),
                    @ApiResponse(responseCode = "500", description = "File not found or retrieval failed")
            }
    )
    @GetMapping("/getPI")
    public ResponseEntity<?> getProfileImage(@AuthenticationPrincipal String email) {
        try {
            Path path = userService.getUploadDir(email);
            Resource resource = new org.springframework.core.io.FileSystemResource(path.toFile());

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File download failed");
        }
    }
}
