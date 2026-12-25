package systemDesign.Projects.ParkingLotManagementSystem.strategy.parking;

import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingFloor;
import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingSpot;
import systemDesign.Projects.ParkingLotManagementSystem.model.Vehicle;

import java.util.List;
import java.util.Optional;

public interface ParkingStrategy {

    Optional<ParkingSpot> findSpot(
            List<ParkingFloor> floors, Vehicle vehicle
    );
}
