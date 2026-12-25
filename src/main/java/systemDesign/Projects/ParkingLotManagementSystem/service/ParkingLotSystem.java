package systemDesign.Projects.ParkingLotManagementSystem.service;

import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingFloor;
import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingSpot;
import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingTicket;
import systemDesign.Projects.ParkingLotManagementSystem.model.Vehicle;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.fee.FeeStrategy;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.fee.FlatRateFeeStrategy;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.parking.NearestFirstStrategy;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.parking.ParkingStrategy;

import java.math.BigDecimal;
import java.util.*;

public class ParkingLotSystem {

    private static final ParkingLotSystem INSTANCE =
            new ParkingLotSystem();

    private final List<ParkingFloor> floors;

    private final Map<String, ParkingTicket> activeTickets;

    private final Set<String> parkedVehicles;

    private ParkingStrategy parkingStrategy;

    private FeeStrategy feeStrategy;

    private ParkingLotSystem() {

        floors = new ArrayList<>();
        activeTickets = new HashMap<>();
        parkedVehicles = new HashSet<>();

        parkingStrategy = new NearestFirstStrategy();

        feeStrategy = new FlatRateFeeStrategy(
                new BigDecimal("30")
        );
    }

    public static ParkingLotSystem getInstance() {
        return INSTANCE;
    }

    public void addFloor(ParkingFloor floor) {

        Objects.requireNonNull(floor);

        for (ParkingFloor existingFloor : floors) {

            if (existingFloor.getFloorNumber() ==
                    floor.getFloorNumber()) {

                throw new IllegalArgumentException(
                        "Floor number already exists"
                );
            }
        }

        floors.add(floor);
    }
    public void setParkingStrategy(ParkingStrategy strategy) {

        this.parkingStrategy = Objects.requireNonNull(strategy);
    }

    public void setFeeStrategy(FeeStrategy strategy) {

        this.feeStrategy = Objects.requireNonNull(strategy);
    }
    public Optional<ParkingTicket> parkVehicle(Vehicle vehicle) {

        Objects.requireNonNull(vehicle);

        String licenseNumber = vehicle.getLicenseNumber();

        // 1. Check for duplicate parking
        if (parkedVehicles.contains(licenseNumber)) {

            throw new IllegalStateException(
                    "Vehicle is already parked"
            );
        }

        // 2. Find a suitable parking spot
        Optional<ParkingSpot> availableSpot =
                parkingStrategy.findSpot(
                        Collections.unmodifiableList(floors),
                        vehicle
                );

        // 3. Handle unavailable parking
        if (availableSpot.isEmpty()) {
            return Optional.empty();
        }

        ParkingSpot spot = availableSpot.get();

        // 4. Create ticket and occupy spot
        ParkingTicket ticket = new ParkingTicket(vehicle, spot);

        spot.parkVehicle(vehicle);

        // 5. Register active parking
        activeTickets.put(ticket.getTicketId(), ticket);

        parkedVehicles.add(licenseNumber);

        // 6. Return the ticket
        return Optional.of(ticket);
    }
    public Optional<BigDecimal> unparkVehicle(String ticketId) {

        Objects.requireNonNull(ticketId);

        // 1. Find the ticket
        ParkingTicket ticket = activeTickets.get(ticketId);

        if (ticket == null) {
            return Optional.empty();
        }

        // 2. Calculate fee using the current duration
        BigDecimal fee = feeStrategy.calculateFee(ticket);

        // 3. Close the ticket
        ticket.closeTicket();

        // 4. Release the parking spot
        ticket.getSpot().unparkVehicle();

        // 5. Remove active parking records
        activeTickets.remove(ticketId);

        parkedVehicles.remove(
                ticket.getVehicle().getLicenseNumber()
        );

        // 6. Return the calculated fee
        return Optional.of(fee);
    }
    public void displayAvailability() {

        for (ParkingFloor floor : floors) {
            floor.displayAvailabiltiy();
        }
    }
    public int getActiveTicketCount() {
        return activeTickets.size();
    }
    public Optional<ParkingTicket> findActiveTicket(
            String ticketId) {

        return Optional.ofNullable(
                activeTickets.get(ticketId)
        );
    }
}
