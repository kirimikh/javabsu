package io.github.kirimikh.aircraft.api;

public interface PassengerOperations extends AircraftOperations {
    void boardPassengers(int count);

    void disembarkPassengers();

    int getPassengerCount();

    int getSeatCapacity();
}
