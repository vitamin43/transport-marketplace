package com.kmp.cargonaut.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Path;

@CrossOrigin
@RestController
@RequestMapping("/public/user")
@Tag(name = "Public User API", description = "Retrieves publicly available user data.")
public class UserPublicController {

    private final UserService userService;

    @Autowired
    public UserPublicController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Get public user information",
            description = "Retrieves public information about a user by email.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User information retrieved successfully.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDTO.class))),
                    @ApiResponse(responseCode = "404", description = "User not found.",
                            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"message\": \"User not found\" }")))
            }
    )
    @GetMapping
    public ResponseEntity<?> getUser(
            @Parameter(description = "Email of the user to retrieve", example = "user@example.com")
            @RequestParam String email) {
        UserPublicDTO userPublicDTO = userService.getUserByEmailPublic(email);
        if (userPublicDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("{ \"message\": \"User not found\" }");
        }
        return ResponseEntity.ok(userPublicDTO);
    }

    @Operation(
            summary = "Get user profile image",
            description = "Retrieves the profile image of a user by email.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile image retrieved successfully.",
                            content = @Content(mediaType = "image/jpeg")),
                    @ApiResponse(responseCode = "404", description = "User not found.",
                            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"message\": \"User not found\" }"))),
                    @ApiResponse(responseCode = "500", description = "Error retrieving the file.",
                            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"message\": \"File download failed\" }")))
            }
    )
    @GetMapping("/getPI")
    public ResponseEntity<?> getProfileImage(
            @Parameter(description = "Email of the user to retrieve the profile image", example = "user@example.com")
            @RequestParam String email) {
        if (userService.getUserByEmailPublic(email) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("{ \"message\": \"User not found\" }");
        }
        try {
            Path path = userService.getUploadDir(email);
            Resource resource = new FileSystemResource(path.toFile());

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("{ \"message\": \"File download failed\" }");
        }
    }
}
