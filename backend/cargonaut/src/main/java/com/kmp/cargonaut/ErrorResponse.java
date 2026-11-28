package com.kmp.cargonaut;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@Schema(description = "Validation error response")
public record ErrorResponse(
        @Schema(description = "Map of field names and error messages", example = "{\"firstName\": \"First name is mandatory.\"}")
        Map<String, String> errors
) {}
