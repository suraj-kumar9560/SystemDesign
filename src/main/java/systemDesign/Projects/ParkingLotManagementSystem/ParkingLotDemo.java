package systemDesign.Projects.ParkingLotManagementSystem;

import systemDesign.Projects.ParkingLotManagementSystem.enums.VehicleSize;
import systemDesign.Projects.ParkingLotManagementSystem.model.*;
import systemDesign.Projects.ParkingLotManagementSystem.service.ParkingLotSystem;

import systemDesign.Projects.ParkingLotManagementSystem.strategy.fee.VehicleBasedFeeStrategy;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.parking.BestFitStrategy;

import systemDesign.Projects.ParkingLotManagementSystem.ui.ParkingLotConsole;
public class ParkingLotDemo {

    public static void main(String[] args) {

        ParkingLotSystem system =
                ParkingLotSystem.getInstance();

        initializeParkingLot(system);

        ParkingLotConsole console =
                new ParkingLotConsole(system);

        console.start();
    }

    private static void initializeParkingLot(
            ParkingLotSystem system) {

        for (int i = 1; i <= 3; i++) {

            ParkingFloor floor = new ParkingFloor(i);

            for (int j = 1; j <= 3; j++) {

                floor.addSpot(new ParkingSpot(
                        "F" + i + "-S-" + j,
                        VehicleSize.SMALL
                ));

                floor.addSpot(new ParkingSpot(
                        "F" + i + "-M-" + j,
                        VehicleSize.MEDIUM
                ));

                floor.addSpot(new ParkingSpot(
                        "F" + i + "-L-" + j,
                        VehicleSize.LARGE
                ));
            }

            system.addFloor(floor);
        }

        system.setParkingStrategy(new BestFitStrategy());

        system.setFeeStrategy(new VehicleBasedFeeStrategy());
    }
}