package io.github.kirimikh.aircraft.api;

public interface MissionOperations extends AircraftOperations {
    void assignMission(String mission);

    String getMission();
}
