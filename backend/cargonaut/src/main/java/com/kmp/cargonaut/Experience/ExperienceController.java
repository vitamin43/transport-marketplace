package com.kmp.cargonaut.Experience;

import com.kmp.cargonaut.User.UserDTO;
import com.kmp.cargonaut.User.UserPublicDTO;
import com.kmp.cargonaut.User.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;


@CrossOrigin
@Controller
@Tag(name = "Experience Management", description = "APIs zur Verwaltung der Erfahrungen der Benutzer")
@SecurityRequirement(name = "bearerAuth")
public class ExperienceController {

    private final UserService userService;

    private final ExperienceService experienceService;

    @Autowired
    public ExperienceController(UserService userService, ExperienceService experienceService) {
        this.userService = userService;
        this.experienceService = experienceService;
    }

    @Operation(summary = "Erfahrung initialisieren", description = "Initialisiert die Erfahrung für einen Benutzer.")
    @PostMapping("/private/experience/initialize")
    public ResponseEntity<ExperienceDTO> initializeExperience(@AuthenticationPrincipal String email, @RequestBody InitializeExperienceDTO dto) {
        return ResponseEntity.ok(experienceService.initalizeExperience(email, dto));
    }


    @Operation(summary = "Erfahrung aktualisieren", description = "Aktualisiert die Erfahrung eines Benutzers.")
    @PutMapping("/private/experience/update")
    public ResponseEntity<ExperienceDTO> updateExperience(@AuthenticationPrincipal String email, @RequestBody ExperienceDTO experienceDTO) {
        return ResponseEntity.ok(experienceService.updateExperience(email, experienceDTO));
    }

    @Operation(summary = "Erfahrung abrufen", description = "Liefert die aktuelle Erfahrung des Benutzers.")
    @GetMapping("/private/experience")
    public ResponseEntity<ExperienceDTO> getExperience(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(experienceService.getExperience(email));
    }

    @Operation(summary = "Öffentliche ERfahrung abrufen", description = "Gibt die Erfahrungen eines Benutzers basierend auf der E-Mail zurück.")
    @GetMapping("/public/experience")
    public ResponseEntity<?> publicGetExperience(@RequestParam String email) {
        UserPublicDTO userPublicDTO = userService.getUserByEmailPublic(email);
        if (userPublicDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }
        return ResponseEntity.ok(experienceService.getExperienceByEmail(email));
    }
}