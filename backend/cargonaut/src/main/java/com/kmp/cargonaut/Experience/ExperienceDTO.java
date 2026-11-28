package com.kmp.cargonaut.Experience;

public record ExperienceDTO(
        int numberOfPassengers,
        double totalWeight,
        double distance,
        String languages,
        Boolean smoker,
        String other
) {
}
