package io.github.kirimikh.aircraft;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import io.github.kirimikh.aircraft.api.AircraftOperations;
import io.github.kirimikh.aircraft.api.PassengerOperations;
import io.github.kirimikh.aircraft.entity.*;

class AircraftTest {
    @Test
    void managesFlightLifecycleThroughInterface() {
        AircraftOperations aircraft = new MilitaryAircraft("REG", "Model", 100);
        assertEquals(new AircraftInfo("REG", "Model", 0, 100,
                TechnicalStatus.NOT_INSPECTED), aircraft.getInfo());
        assertThrows(IllegalStateException.class,
                () -> aircraft.fly("Minsk", 10));
        aircraft.inspect();
        assertEquals(TechnicalStatus.READY, aircraft.getInfo().status());
        assertThrows(IllegalStateException.class,
                () -> aircraft.fly("Minsk", 10));
        aircraft.refuel(50);
        assertEquals(new Flight("REG", "Minsk", 20),
                aircraft.fly(" Minsk ", 20));
        assertEquals(30, aircraft.getInfo().fuelLiters());
        aircraft.fly("Brest", 30);
        assertEquals(0, aircraft.getInfo().fuelLiters());
        aircraft.requireRepair();
        assertEquals(TechnicalStatus.REQUIRES_REPAIR,
                aircraft.getInfo().status());
        assertThrows(IllegalStateException.class, aircraft::inspect);
        assertThrows(IllegalStateException.class,
                () -> aircraft.fly("Minsk", 1));
        aircraft.repair();
        assertEquals(TechnicalStatus.NOT_INSPECTED,
                aircraft.getInfo().status());
        aircraft.inspect();
        aircraft.updateInfo(" NEW ", " Updated ");
        assertEquals("NEW", aircraft.getInfo().registration());
        assertEquals("Updated", aircraft.getInfo().model());
    }

    @Test
    void rejectsInvalidFuelWithoutChangingTheTank() {
        AircraftOperations aircraft = new MilitaryAircraft("REG", "Model", 100);
        assertThrows(IllegalArgumentException.class, () -> aircraft.refuel(0));
        assertThrows(IllegalArgumentException.class, () -> aircraft.refuel(-1));
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.refuel(101));
        aircraft.refuel(100);
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.refuel(Integer.MAX_VALUE));
        assertEquals(100, aircraft.getInfo().fuelLiters());
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.fly("Minsk", 0));
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.fly("Minsk", -1));
        assertThrows(IllegalArgumentException.class,
                () -> new MilitaryAircraft("R", "M", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new MilitaryAircraft("R", "M", -1));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " " })
    void validatesTextAndUpdatesAtomically(String invalid) {
        assertThrows(IllegalArgumentException.class,
                () -> new MilitaryAircraft(invalid, "M", 100));
        assertThrows(IllegalArgumentException.class,
                () -> new MilitaryAircraft("R", invalid, 100));
        MilitaryAircraft aircraft = new MilitaryAircraft("R", "M", 100);
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.fly(invalid, 1));
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.assignMission(invalid));
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.updateInfo(invalid, "M"));
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.updateInfo("NEW", invalid));
        assertEquals("R", aircraft.getInfo().registration());
        assertEquals("M", aircraft.getInfo().model());
    }

    @Test
    void supportsCivilianAndMilitarySpecificOperations() {
        PassengerOperations aircraft = new CivilianAircraft("R", "M", 100, 3);
        assertThrows(IllegalArgumentException.class,
                () -> new CivilianAircraft("R", "M", 100, 0));
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.boardPassengers(0));
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.boardPassengers(-1));
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.boardPassengers(4));
        aircraft.boardPassengers(2);
        aircraft.boardPassengers(1);
        assertEquals(3, aircraft.getPassengerCount());
        assertEquals(3, aircraft.getSeatCapacity());
        assertThrows(IllegalArgumentException.class,
                () -> aircraft.boardPassengers(Integer.MAX_VALUE));
        assertEquals(3, aircraft.getPassengerCount());
        aircraft.disembarkPassengers();
        assertEquals(0, aircraft.getPassengerCount());
        MilitaryAircraft military = new MilitaryAircraft("R", "M", 100);
        assertEquals("Training", military.getMission());
        military.assignMission(" Patrol ");
        assertEquals("Patrol", military.getMission());
    }

    @Test
    void runsDemonstration() {
        assertDoesNotThrow(() -> Main.main(new String[0]));
    }
}
