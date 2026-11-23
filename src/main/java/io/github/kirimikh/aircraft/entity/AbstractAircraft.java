package io.github.kirimikh.aircraft.entity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.kirimikh.aircraft.api.AircraftOperations;

public abstract class AbstractAircraft implements AircraftOperations {
    private static final Logger LOGGER = LogManager
            .getLogger(AbstractAircraft.class);
    private String registration;
    private String model;
    private final int tankCapacity;
    private int fuelLiters;
    private TechnicalStatus status = TechnicalStatus.NOT_INSPECTED;

    protected AbstractAircraft(String registration, String model,
            int tankCapacity) {
        this.registration = requireText(registration);
        this.model = requireText(model);
        if (tankCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Tank capacity must be positive");
        }
        this.tankCapacity = tankCapacity;
    }

    protected static String requireText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Value must not be blank");
        }
        return text.strip();
    }

    @Override
    public void inspect() {
        if (status == TechnicalStatus.REQUIRES_REPAIR) {
            throw new IllegalStateException(
                    "Repair is required before inspection");
        }
        status = TechnicalStatus.READY;
        LOGGER.debug("{} passed technical inspection", registration);
    }

    @Override
    public void requireRepair() {
        status = TechnicalStatus.REQUIRES_REPAIR;
    }

    @Override
    public void repair() {
        status = TechnicalStatus.NOT_INSPECTED;
        LOGGER.info("{} repaired; technical inspection is required",
                registration);
    }

    @Override
    public void refuel(int liters) {
        if (liters <= 0 || liters > tankCapacity - fuelLiters) {
            throw new IllegalArgumentException(
                    "Fuel must fit within the tank capacity");
        }
        fuelLiters += liters;
        LOGGER.debug("{} refueled: {} liters", registration, liters);
    }

    @Override
    public Flight fly(String destination, int fuelRequired) {
        String checkedDestination = requireText(destination);
        if (fuelRequired <= 0) {
            throw new IllegalArgumentException(
                    "Required fuel must be positive");
        }
        if (status != TechnicalStatus.READY) {
            throw new IllegalStateException("Technical inspection is required");
        }
        if (fuelRequired > fuelLiters) {
            throw new IllegalStateException("Not enough fuel for the flight");
        }
        fuelLiters -= fuelRequired;
        Flight flight = new Flight(registration, checkedDestination,
                fuelRequired);
        LOGGER.info("Completed flight: {}", flight);
        return flight;
    }

    @Override
    public AircraftInfo getInfo() {
        return new AircraftInfo(registration, model, fuelLiters, tankCapacity,
                status);
    }

    @Override
    public void updateInfo(String registration, String model) {
        String checkedRegistration = requireText(registration);
        String checkedModel = requireText(model);
        this.registration = checkedRegistration;
        this.model = checkedModel;
    }
}
