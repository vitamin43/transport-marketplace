package com.kmp.cargonaut.Eval_Passenger;

import com.kmp.cargonaut.User.UserPublicDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.kmp.cargonaut.User.UserDTO;
import com.kmp.cargonaut.User.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@CrossOrigin
@Controller
@RequestMapping
@Tag(name = "Passenger Evaluation", description = "APIs zur Bewertung als Mitfahrer")
@SecurityRequirement(name = "bearerAuth")
public class EvalPassengerController {

    private final UserService userService;

    private final EvalPassengerService evalPassengerService;

    @Autowired
    public EvalPassengerController(UserService userService, EvalPassengerService evalPassengerService) {
        this.userService = userService;
        this.evalPassengerService = evalPassengerService;
    }

    @Operation(summary = "Mitfahrerbewertung erstellen", description = "Erstellt eine neue Bewertung als Mitfahrer.")
    @PostMapping("/private/eval-passenger")
    public ResponseEntity<EvalPassengerDTO> createEvaluation(@AuthenticationPrincipal String email, @RequestBody @Valid EvalPassengerDTO evalPassengerDTO) {
        EvalPassengerDTO evalPassenger = evalPassengerService.createEvaluation(email, evalPassengerDTO);
        return ResponseEntity.ok(evalPassenger);
    }

    @Operation(summary = "Mitfahrerbewertung abrufen", description = "Liefert eine Liste aller Bewertungen als Mitfahrer.")
    @GetMapping("/private/eval-passenger")
    public ResponseEntity<List<EvalPassengerDTO>> getEvaluation(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(evalPassengerService.getEvaluationByEmail(email));
    }

    @Operation(summary = "Öffentliche Mitfahrerbewertungen abrufen", description = "Gibt die Bewertungen eines Benutzers basierend auf der E-Mail zurück.")
    @GetMapping("/public/eval-passenger")
    public ResponseEntity<?> publicGetEvaluation(@RequestParam String email) {
        UserPublicDTO userPublicDTO = userService.getUserByEmailPublic(email);
        if (userPublicDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }
        return ResponseEntity.ok(evalPassengerService.getEvaluationByEmail(email));
    }
}
