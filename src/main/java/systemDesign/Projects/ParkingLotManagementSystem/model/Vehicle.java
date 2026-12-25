package systemDesign.Projects.ParkingLotManagementSystem.model;

import systemDesign.Projects.ParkingLotManagementSystem.enums.VehicleSize;

import java.util.Objects;

public abstract class Vehicle {
    private final String licenseNumber;
    private final VehicleSize size;

    protected Vehicle(String licenseNumber, VehicleSize size){
        if(licenseNumber == null || licenseNumber.isBlank()){
            throw new IllegalArgumentException(
                    "License Number cannot be Empty"
            );
        }
        this.licenseNumber = licenseNumber.trim();
        this.size = Objects.requireNonNull(size);
    }

    public String getLicenseNumber(){
        return licenseNumber;
    }
    public VehicleSize getSize(){
        return size;
    }
}
