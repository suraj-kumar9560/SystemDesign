package systemDesign.Projects.ParkingLotManagementSystem.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class ParkingTicket {
    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSpot spot;
    private final Instant entryTime;

    private Instant exitTime;

    public ParkingTicket(Vehicle vehicle, ParkingSpot spot){
        this.vehicle = Objects.requireNonNull(vehicle);
        this.spot = Objects.requireNonNull(spot);
        this.ticketId = UUID.randomUUID().toString();
        this.entryTime = Instant.now();
    }
    public boolean isActive(){
        return exitTime ==null;
    }
    public void closeTicket(){
        if(!isActive()){
            throw new IllegalStateException("Ticket is alread closed");
        }
        this.exitTime = Instant.now();
    }

    public Duration getParkingDuration(){
        Instant endTime = isActive() ? Instant.now() : exitTime;
        return Duration.between(entryTime,endTime);
    }

    public String getTicketId(){
        return ticketId;
    }
    public Vehicle getVehicle(){
        return vehicle;
    }
    public ParkingSpot getSpot(){
        return spot;
    }
    public Instant getEntryTime(){
        return entryTime;
    }
    public Instant getExitTime(){
        return exitTime;
    }



}
