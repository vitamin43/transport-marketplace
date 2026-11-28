package com.kmp.cargonaut.Vehicle;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RequestMapping("/private/vehicle")
@Controller
@Tag(name = "Vehicle Management", description = "APIs zur Verwaltung von Fahrzeugen")
@SecurityRequirement(name = "bearerAuth")
public class VehicleController {
    private final VehicleService vehicleService;

    @Autowired
    public VehicleController(VehicleService vehicleService) {this.vehicleService = vehicleService;}

    @Operation(summary = "Alle Fahrzeuge abrufen", description = "Liefert eine Liste aller Fahrzeuge des authentifizierten Benutzers.")
    @GetMapping
    public ResponseEntity<List<VehicleDTO>> getAllVehicles(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(vehicleService.getAllVehicles(email));
    }

    @Operation(summary = "Fahrzeug erstellen", description = "Erstellt ein neues Fahrzeug für den Benutzer.")
    @PostMapping
    public ResponseEntity<VehicleDTO> createVehicle(@AuthenticationPrincipal String email, @RequestBody @Valid Vehicle vehicle) {
        return ResponseEntity.ok(vehicleService.createVehicle(email, vehicle));
    }

    @Operation(summary = "Fahrzeug aktualisieren", description = "Aktualisiert die Daten eines vorhandenen Fahrzeugs.")
    @PutMapping
    public ResponseEntity<VehicleDTO> updateVehicle(@AuthenticationPrincipal String email, @RequestBody @Valid VehicleDTO updatedVehicle) {
        return ResponseEntity.ok(vehicleService.updateVehicle(email, updatedVehicle));
    }

    @Operation(summary = "Fahrzeug löschen", description = "Löscht ein Fahrzeug aus dem System.")
    @DeleteMapping
    public ResponseEntity<Void> deleteVehicle(@AuthenticationPrincipal String email, @RequestBody @Valid VehicleDTO vehicle) {
        vehicleService.deleteVehicle(email, vehicle);
        return ResponseEntity.noContent().build();
    }
}