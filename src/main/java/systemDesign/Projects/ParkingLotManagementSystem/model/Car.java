package systemDesign.Projects.ParkingLotManagementSystem.model;

import systemDesign.Projects.ParkingLotManagementSystem.enums.VehicleSize;

public class Car extends Vehicle {

    public Car(String licencseNumber){
        super(licencseNumber, VehicleSize.MEDIUM);
    }
}
