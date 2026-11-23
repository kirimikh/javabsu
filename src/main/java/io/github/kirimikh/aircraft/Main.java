/* Лабораторная работа 6, вариант 9.
 * Разработать управление процессами на основе интерфейсов.
 * Самолёты: пройти техосмотр; отремонтировать; осуществить рейс;
 * заправить; получить/изменить информацию о транспортном средстве.
 * Добавить возможности для военного и гражданского самолётов.
 */
package io.github.kirimikh.aircraft;

import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.kirimikh.aircraft.api.AircraftOperations;
import io.github.kirimikh.aircraft.api.MissionOperations;
import io.github.kirimikh.aircraft.api.PassengerOperations;
import io.github.kirimikh.aircraft.entity.CivilianAircraft;
import io.github.kirimikh.aircraft.entity.MilitaryAircraft;

/** Lab 6, variant 9: aircraft processes are managed through interfaces. */
public final class Main {
    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    private Main() {
    }

    public static void main(String[] args) {
        PassengerOperations civilian = new CivilianAircraft("EW-001",
                "Airbus A320", 24000, 180);
        MissionOperations military = new MilitaryAircraft("TRAINING-01",
                "Training aircraft", 6000);
        civilian.boardPassengers(120);
        military.assignMission("Training flight");

        List<AircraftOperations> fleet = List.of(civilian, military);
        for (AircraftOperations aircraft : fleet) {
            aircraft.refuel(2000);
            aircraft.inspect();
            aircraft.fly("Minsk", 1000);
            LOGGER.info("Информация о самолёте: {}", aircraft.getInfo());
        }
        LOGGER.info("Пассажиров на борту: {} из {}",
                civilian.getPassengerCount(), civilian.getSeatCapacity());
        civilian.disembarkPassengers();
        LOGGER.info("Задание военного самолёта: {}", military.getMission());
        military.requireRepair();
        military.repair();
        military.inspect();
        military.updateInfo("TRAINING-02", "Training aircraft, updated");
        LOGGER.info("После обслуживания: {}", military.getInfo());
    }
}
