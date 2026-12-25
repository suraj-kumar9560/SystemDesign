package systemDesign.Projects.ParkingLotManagementSystem.model;

import systemDesign.Projects.ParkingLotManagementSystem.enums.VehicleSize;

import java.util.*;

public class ParkingFloor {
    private final int floorNumber;
    private final Map<String ,ParkingSpot> spots;

    public ParkingFloor(int floorNumber){
        if(floorNumber<0){
            throw new IllegalArgumentException("Invalid floor number");
        }

        this.floorNumber = floorNumber;
        this.spots = new LinkedHashMap<>();

    }

    public int getFloorNumber(){
        return floorNumber;
    }
    public void addSpot(ParkingSpot spot){
        Objects.requireNonNull(spot);
        if(spots.containsKey(spot.getSpotId())){
            throw new IllegalArgumentException("Parking spot ID already exists");
        }
        spots.put(spot.getSpotId(), spot);
    }

    public Optional<ParkingSpot> findAvailableSpot(Vehicle vehicle){

        Objects.requireNonNull(vehicle);

        for(ParkingSpot spot: spots.values()){
            if(spot.isAvailable() && spot.canFitVehicle(vehicle)){
                return Optional.of(spot);
            }
        }
        return Optional.empty();

    }
    public Map<VehicleSize , Integer> getAvailableSpotCounts(){
        Map<VehicleSize, Integer> counts = new EnumMap<>(VehicleSize.class);
        for(VehicleSize size : VehicleSize.values()){
            counts.put(size,0);
        }
        for(ParkingSpot spot : spots.values()){
            if(spot.isAvailable()){
                counts.merge(spot.getSpotSize(),1,Integer::sum);
            }
        }
        return counts;
    }
    public void displayAvailabiltiy(){
        System.out.println("Floor: " + floorNumber);
        getAvailableSpotCounts().forEach((size,count)-> System.out.println(size + ": "+count));
    }

    public Collection<ParkingSpot> getSpots() {
        return spots.values();
    }
}
