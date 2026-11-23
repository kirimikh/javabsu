package io.github.kirimikh.aircraft.entity;

import io.github.kirimikh.aircraft.api.MissionOperations;

public final class MilitaryAircraft extends AbstractAircraft
        implements MissionOperations {
    private String mission = "Training";

    public MilitaryAircraft(String registration, String model,
            int tankCapacity) {
        super(registration, model, tankCapacity);
    }

    @Override
    public void assignMission(String mission) {
        this.mission = requireText(mission);
    }

    @Override
    public String getMission() {
        return mission;
    }
}
