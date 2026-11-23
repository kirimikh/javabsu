package io.github.kirimikh.airlines.factory;

import io.github.kirimikh.airlines.entity.Plane;

public abstract class PlaneFactory {
    public abstract Plane createPlane(String model, int flightRange,
            int fuelConsumption, int carryingCapacity, int specificCapacity);
}
