package systemDesign.Projects.ParkingLotManagementSystem.strategy.parking;

import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingFloor;
import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingSpot;
import systemDesign.Projects.ParkingLotManagementSystem.model.Vehicle;

import java.util.List;
import java.util.Optional;

public class BestFitStrategy implements ParkingStrategy {

    @Override
    public Optional<ParkingSpot> findSpot(
            List<ParkingFloor> floors,
            Vehicle vehicle) {

        ParkingSpot bestSpot = null;

        for (ParkingFloor floor : floors) {

            for (ParkingSpot spot : floor.getSpots()) {

                if (!spot.isAvailable() ||
                        !spot.canFitVehicle(vehicle)) {
                    continue;
                }

                if (bestSpot == null ||
                        spot.getSpotSize().getCapacity() <
                                bestSpot.getSpotSize().getCapacity()) {

                    bestSpot = spot;
                }
            }
        }

        return Optional.ofNullable(bestSpot);
    }
}
