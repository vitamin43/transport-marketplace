package com.kmp.cargonaut.Vehicle;

import jakarta.validation.constraints.*;

public record VehicleDTO(
        long ID,

        @NotBlank(message = "Brand is mandatory.")
        @NotEmpty(message = "Brand cannot be empty.")
        @Size(min = 2, max = 50, message = "Brand must be between 2 and 50 characters.")
        String brand,

        @NotBlank(message = "Model is mandatory.")
        @NotEmpty(message = "Model cannot be empty.")
        @Size(min = 1, max = 50, message = "Model must be between 1 and 50 characters.")
        String model,

        @NotNull(message = "Vehicle weight is mandatory.")
        @DecimalMin(value = "0.1", inclusive = true, message = "Vehicle weight must be at least 0.1 kg.")
        @DecimalMax(value = "10000", inclusive = true, message = "Vehicle weight must not exceed 10,000 kg.")
        double vehicleWeight,

        @NotNull(message = "Area is mandatory.")
        @DecimalMin(value = "0.1", inclusive = true, message = "Area must be at least 0.1 m².")
        @DecimalMax(value = "100", inclusive = true, message = "Area must not exceed 100 m².")
        double area,

        @NotNull(message = "Maximum cargo weight is mandatory.")
        @DecimalMin(value = "0", inclusive = true, message = "Maximum cargo weight must be non-negative.")
        @DecimalMax(value = "20000", inclusive = true, message = "Maximum cargo weight must not exceed 20,000 kg.")
        double maxCargoWeight,

        @NotNull(message = "Cooling status is mandatory.")
        boolean cooling,

        @NotNull(message = "Maximum number of passengers is mandatory.")
        @Min(value = 1, message = "Maximum number of passengers must be at least 1.")
        @Max(value = 100, message = "Maximum number of passengers must not exceed 100.")
        int maxNumberOfPeople,

        @NotNull(message = "Other field must be declared.")
        @Size(max = 5000, message = "Other field must not exceed 5000 characters.")
        String other
) {
}