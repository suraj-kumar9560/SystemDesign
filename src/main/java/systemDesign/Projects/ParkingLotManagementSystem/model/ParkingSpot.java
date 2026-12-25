package systemDesign.Projects.ParkingLotManagementSystem.model;

import systemDesign.Projects.ParkingLotManagementSystem.enums.VehicleSize;

import java.util.Objects;

public class ParkingSpot {
    private final String spotId;
    private final VehicleSize spotSize;
    private Vehicle parkedVehicle;

    public ParkingSpot(String spotId, VehicleSize spotSize){
        if(spotId == null || spotId.isBlank()){
            throw new IllegalArgumentException("Spot ID cannot be Empty");
        }
        this.spotId = spotId;
        this.spotSize = Objects.requireNonNull(spotSize);
    }
    public boolean isAvailable(){
        return parkedVehicle == null;
    }

    public boolean canFitVehicle(Vehicle vehicle){
        Objects.requireNonNull(vehicle);
        return spotSize.canFit(vehicle.getSize());
    }

    public void parkVehicle(Vehicle vehicle){
        Objects.requireNonNull(vehicle);
        if(!isAvailable()){
            throw new IllegalStateException("Parking spot is alread occupied");
        }
        if(!canFitVehicle(vehicle)){
            throw  new IllegalArgumentException("Vahical cannot fit in this parking spot");

        }
        this.parkedVehicle = vehicle;
    }
    public void unparkVehicle(){
        if(isAvailable()){
            throw  new IllegalArgumentException("Parking spot is already empty");
        }
        this.parkedVehicle = null;
    }
    public String getSpotId(){
        return spotId;
    }
    public VehicleSize getSpotSize(){
        return spotSize;
    }
    public Vehicle getParkedVehicle(){
        return parkedVehicle;
    }
}
