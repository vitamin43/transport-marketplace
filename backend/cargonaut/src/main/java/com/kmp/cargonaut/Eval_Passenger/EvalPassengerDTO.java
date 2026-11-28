package com.kmp.cargonaut.Eval_Passenger;

import jakarta.validation.constraints.*;

public record EvalPassengerDTO(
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

        @NotNull(message = "Cargo destroyed status cannot be null.")
        boolean cargoDestroyed,
        long fromuser,
        long touser
) {
}
