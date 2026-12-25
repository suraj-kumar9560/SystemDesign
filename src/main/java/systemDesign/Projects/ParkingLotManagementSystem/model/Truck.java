package systemDesign.Projects.ParkingLotManagementSystem.model;

import systemDesign.Projects.ParkingLotManagementSystem.enums.VehicleSize;

public class Truck extends Vehicle{

    public Truck(String licenseNumber){
        super(licenseNumber, VehicleSize.LARGE);
    }
}
