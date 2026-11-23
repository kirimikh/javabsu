package io.github.kirimikh.aircraft.entity;

import io.github.kirimikh.aircraft.api.PassengerOperations;

public final class CivilianAircraft extends AbstractAircraft
        implements PassengerOperations {
    private final int seatCapacity;
    private int passengerCount;

    public CivilianAircraft(String registration, String model, int tankCapacity,
            int seatCapacity) {
        super(registration, model, tankCapacity);
        if (seatCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Seat capacity must be positive");
        }
        this.seatCapacity = seatCapacity;
    }

    @Override
    public void boardPassengers(int count) {
        if (count <= 0 || count > seatCapacity - passengerCount) {
            throw new IllegalArgumentException(
                    "Passengers must fit within seat capacity");
        }
        passengerCount += count;
    }

    @Override
    public void disembarkPassengers() {
        passengerCount = 0;
    }

    @Override
    public int getPassengerCount() {
        return passengerCount;
    }

    @Override
    public int getSeatCapacity() {
        return seatCapacity;
    }
}
