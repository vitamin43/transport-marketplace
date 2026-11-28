package com.kmp.cargonaut.Eval_Driver;

import com.kmp.cargonaut.User.UserDTO;
import com.kmp.cargonaut.User.UserPublicDTO;
import com.kmp.cargonaut.User.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin
@Controller
@RequestMapping
@Tag(name = "Driver Evaluation", description = "APIs zur Bewertung als Fahrer")
@SecurityRequirement(name = "bearerAuth")
public class EvalDriverController {

    private final EvalDriverService evalDriverService;
    private final UserService userService;

    @Autowired
    public EvalDriverController(EvalDriverService evalDriverService, UserService userService) {
        this.evalDriverService = evalDriverService;
        this.userService = userService;
    }

    @Operation(summary = "Fahrerbewertung erstellen", description = "Erstellt eine neue Bewertung als Fahrer.")
    @PostMapping("/private/eval-driver")
    public ResponseEntity<EvalDriverDTO> createEvaluation(@AuthenticationPrincipal String email, @RequestBody @Valid EvalDriverDTO evalDriverDTO) {
        EvalDriverDTO evalDriver = evalDriverService.createEvaluation(email, evalDriverDTO);
        return ResponseEntity.ok(evalDriver);
    }

    @Operation(summary = "Fahrerbewertung abrufen", description = "Liefert eine Liste aller Bewertungen als Fahrer.")
    @GetMapping("/private/eval-driver")
    public ResponseEntity<List<EvalDriverDTO>> getEvaluation(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(evalDriverService.getEvaluationByEmail(email));
    }

    @Operation(summary = "Öffentliche Fahrerbewertungen abrufen", description = "Gibt die Bewertungen eines Benutzers basierend auf der E-Mail zurück.")
    @GetMapping("/public/eval-driver")
    public ResponseEntity<?> publicGetEvaluation(@RequestParam String email) {
        UserPublicDTO userPublicDTO = userService.getUserByEmailPublic(email);
        if (userPublicDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }
        return ResponseEntity.ok(evalDriverService.getEvaluationByEmail(email));
    }
}