package systemDesign.Projects.ParkingLotManagementSystem.strategy.parking;

import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingFloor;
import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingSpot;
import systemDesign.Projects.ParkingLotManagementSystem.model.Vehicle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class FarthestFirstStrategy implements ParkingStrategy {

    @Override
    public Optional<ParkingSpot> findSpot(
            List<ParkingFloor> floors,
            Vehicle vehicle) {

        List<ParkingFloor> sortedFloors =
                new ArrayList<>(floors);

        sortedFloors.sort(
                Comparator.comparingInt(
                        ParkingFloor::getFloorNumber
                ).reversed()
        );

        for (ParkingFloor floor : sortedFloors) {

            Optional<ParkingSpot> spot =
                    floor.findAvailableSpot(vehicle);

            if (spot.isPresent()) {
                return spot;
            }
        }

        return Optional.empty();
    }
}