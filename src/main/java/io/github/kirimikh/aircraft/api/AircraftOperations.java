package io.github.kirimikh.aircraft.api;

import io.github.kirimikh.aircraft.entity.AircraftInfo;
import io.github.kirimikh.aircraft.entity.Flight;

public interface AircraftOperations {
    void inspect();

    void requireRepair();

    void repair();

    void refuel(int liters);

    Flight fly(String destination, int fuelRequired);

    AircraftInfo getInfo();

    void updateInfo(String registration, String model);
}
