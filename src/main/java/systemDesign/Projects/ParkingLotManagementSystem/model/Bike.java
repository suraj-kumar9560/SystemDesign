package systemDesign.Projects.ParkingLotManagementSystem.model;

import systemDesign.Projects.ParkingLotManagementSystem.enums.VehicleSize;

public class Bike extends Vehicle{
    public Bike(String licenseNumber) {
        super(licenseNumber, VehicleSize.SMALL);
    }
}
