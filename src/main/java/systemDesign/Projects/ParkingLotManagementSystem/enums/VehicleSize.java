package systemDesign.Projects.ParkingLotManagementSystem.enums;

public enum VehicleSize {
    SMALL(1),
    MEDIUM(2),
    LARGE(3);

    private final int capacity;

    VehicleSize(int capacity){
        this.capacity = capacity;
    }
    public boolean canFit(VehicleSize vehicleSize){
        return  this.capacity >= vehicleSize.capacity;
    }
    public int getCapacity() {
        return capacity;
    }
}
