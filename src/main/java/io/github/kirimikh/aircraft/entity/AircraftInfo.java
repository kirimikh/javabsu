package io.github.kirimikh.aircraft.entity;

public record AircraftInfo(String registration, String model, int fuelLiters,
        int tankCapacity, TechnicalStatus status) {
}
