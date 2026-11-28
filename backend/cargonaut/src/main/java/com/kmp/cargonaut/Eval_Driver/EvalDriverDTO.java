package com.kmp.cargonaut.Eval_Driver;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EvalDriverDTO(
        long ID,

        @NotNull(message = "Stars cannot be null.")
        @Min(value = 1, message = "Stars must be at least 1.")
        @Max(value = 5, message = "Stars must be at most 5.")
        int stars,

        @NotNull(message = "On-time status cannot be null.")
        boolean onTime,

        @NotNull(message = "Kept agreement status cannot be null.")
        boolean keptAgreement,

        @NotNull(message = "Would drive again status cannot be null.")
        boolean wouldDriveAgain,

        String comments,

        long fromuser,
        long touser

) {
}
