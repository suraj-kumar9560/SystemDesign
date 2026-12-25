package systemDesign.Projects.ParkingLotManagementSystem.ui;

import systemDesign.Projects.ParkingLotManagementSystem.model.*;
import systemDesign.Projects.ParkingLotManagementSystem.service.ParkingLotSystem;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.fee.FeeStrategy;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.fee.FlatRateFeeStrategy;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.fee.VehicleBasedFeeStrategy;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.parking.BestFitStrategy;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.parking.FarthestFirstStrategy;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.parking.NearestFirstStrategy;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.parking.ParkingStrategy;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;
import java.util.Objects;

public class ParkingLotConsole {

    private final ParkingLotSystem system;
    private final Scanner scanner;

    public ParkingLotConsole(ParkingLotSystem system) {

        this.system = Objects.requireNonNull(system);
        this.scanner = new Scanner(System.in);
    }
    private void displayMenu() {

        System.out.println("""

            ====================================
               SMART PARKING MANAGEMENT SYSTEM
            ====================================
            1. Park Vehicle
            2. Unpark Vehicle
            3. Display Parking Availability
            4. Change Parking Strategy
            5. Change Fee Strategy
            6. View Active Ticket Count
            0. Exit
            ====================================
            """);

        System.out.print("Enter your choice: ");
    }

    public void start() {

        boolean running = true;

        while (running) {

            displayMenu();

            if (!scanner.hasNextLine()) {
                break;
            }

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1" -> parkVehicle();

                    case "2" -> unparkVehicle();

                    case "3" -> system.displayAvailability();

                    case "4" -> changeParkingStrategy();

                    case "5" -> changeFeeStrategy();

                    case "6" -> System.out.println(
                            "Active tickets: " +
                                    system.getActiveTicketCount()
                    );

                    case "0" -> running = false;

                    default -> System.out.println(
                            "Invalid choice. Please try again."
                    );
                }

            } catch (IllegalArgumentException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());

            }
        }

        System.out.println("Parking system closed.");
    }

    private void changeFeeStrategy() {

        System.out.println("""
            Select Fee Strategy:
            1. Flat Rate
            2. Vehicle Based
            """);

        System.out.print("Enter your choice: ");

        String choice = scanner.nextLine().trim();

        FeeStrategy strategy = switch (choice) {

            case "1" -> {

                System.out.print("Enter hourly rate: ");

                BigDecimal rate = new BigDecimal(
                        scanner.nextLine().trim()
                );

                yield new FlatRateFeeStrategy(rate);
            }

            case "2" -> new VehicleBasedFeeStrategy();

            default -> throw new IllegalArgumentException(
                    "Invalid fee strategy"
            );
        };

        system.setFeeStrategy(strategy);

        System.out.println(
                "Fee strategy updated successfully!"
        );
    }

    private void parkVehicle() {

        System.out.println("""
            Select vehicle type:
            1. Bike
            2. Car
            3. Truck
            """);

        System.out.print("Enter vehicle type: ");
        String type = scanner.nextLine().trim();

        System.out.print("Enter license number: ");

        String licenseNumber = scanner.nextLine()
                .trim()
                .toUpperCase(Locale.ROOT);

        Vehicle vehicle = switch (type) {

            case "1" -> new Bike(licenseNumber);

            case "2" -> new Car(licenseNumber);

            case "3" -> new Truck(licenseNumber);

            default -> throw new IllegalArgumentException(
                    "Invalid vehicle type"
            );
        };

        Optional<ParkingTicket> result =
                system.parkVehicle(vehicle);

        if (result.isEmpty()) {

            System.out.println(
                    "No compatible parking spot available."
            );

            return;
        }

        ParkingTicket ticket = result.get();

        System.out.println("\nVehicle parked successfully!");

        displayTicket(ticket);
    }
    private void displayTicket(ParkingTicket ticket) {

        System.out.println("------------------------------");

        System.out.println(
                "Ticket ID: " + ticket.getTicketId()
        );

        System.out.println(
                "Vehicle: " +
                        ticket.getVehicle().getLicenseNumber()
        );

        System.out.println(
                "Spot: " + ticket.getSpot().getSpotId()
        );

        System.out.println(
                "Entry time: " + ticket.getEntryTime()
        );

        System.out.println(
                "Status: " +
                        (ticket.isActive() ? "ACTIVE" : "CLOSED")
        );

        System.out.println("------------------------------");
    }
    private void unparkVehicle() {

        System.out.print("Enter ticket ID: ");

        String ticketId = scanner.nextLine().trim();

        Optional<BigDecimal> result =
                system.unparkVehicle(ticketId);

        if (result.isEmpty()) {

            System.out.println(
                    "Invalid or already closed ticket."
            );

            return;
        }

        BigDecimal fee = result.get();

        System.out.println("Vehicle unparked successfully!");

        System.out.println(
                "Total parking fee: INR " + fee.toPlainString()
        );
    }
    private void changeParkingStrategy() {

        System.out.println("""
            Select parking strategy:
            1. Nearest First
            2. Farthest First
            3. Best Fit
            """);

        String choice = scanner.nextLine().trim();

        ParkingStrategy strategy = switch (choice) {

            case "1" -> new NearestFirstStrategy();

            case "2" -> new FarthestFirstStrategy();

            case "3" -> new BestFitStrategy();

            default -> throw new IllegalArgumentException(
                    "Invalid parking strategy"
            );
        };

        system.setParkingStrategy(strategy);

        System.out.println(
                "Parking strategy updated successfully!"
        );
    }
}