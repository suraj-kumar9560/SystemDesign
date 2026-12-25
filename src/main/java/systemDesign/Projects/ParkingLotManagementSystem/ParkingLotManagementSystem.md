# Parking Lot Management System | Java LLD

A console-based, multi-floor parking management system built with Core Java to apply object-oriented design, SOLID principles, design patterns and Java Collections to a real-world business problem.

The system allocates compatible parking spots, issues unique tickets, calculates parking charges and releases spots when vehicles exit. Allocation and pricing policies can be switched at runtime without changing the core parking workflow.

**Author:** Suraj Kumar  
**Project:** 01 — Low-Level Design portfolio series  
**Status:** Working console application (in-memory, single-threaded)

## Features

- Multiple parking floors with small, medium and large spots.
- Bike, Car and Truck domain models.
- Automatic allocation with Nearest First, Farthest First and Best Fit strategies.
- Availability tracking by floor and spot size.
- Unique parking tickets with UUID, entry time, exit time and elapsed duration.
- Flat-rate and vehicle-based fee strategies with hourly rounding and BigDecimal arithmetic.
- Duplicate vehicle detection and duplicate floor/spot ID validation.
- Rejection of invalid or incompatible parking requests and invalid/closed tickets.
- Menu-driven console, runtime strategy switching and active ticket count.

## Technology and concepts

| Area | Implementation |
| --- | --- |
| Language | Core Java (Java 21 recommended) |
| OOP | Encapsulation, abstraction, inheritance, polymorphism |
| Patterns | Strategy, Singleton (eager initialization) |
| Collections | ArrayList, LinkedHashMap, HashMap, HashSet, EnumMap |
| Java APIs | Optional, UUID, Instant, Duration, BigDecimal, Scanner |
| Design | Layer separation, composition, interface-based dependencies, constructor injection |

## Architecture

```mermaid
flowchart TD
    Demo[ParkingLotDemo] --> UI[ParkingLotConsole]
    UI --> System[ParkingLotSystem]
    System --> Floors[ParkingFloor]
    Floors --> Spots[ParkingSpot]
    System --> Tickets[ParkingTicket]
    Tickets --> Spots
    Tickets --> Vehicles[Vehicle]
    Spots --> Vehicles
    System --> PS[ParkingStrategy]
    PS --> N[NearestFirst]
    PS --> BF[BestFit]
    PS --> F[FarthestFirst]
    System --> FS[FeeStrategy]
    FS --> Flat[FlatRate]
    FS --> VB[VehicleBased]
    Flat --> U[ParkingDurationUtil]
    VB --> U
```

### Project structure

Package layout (relative to the Java source root):

```text
systemDesign/Projects/ParkingLotManagementSystem/
├── enums/
│   └── VehicleSize.java
├── model/
│   ├── Vehicle.java
│   ├── Bike.java
│   ├── Car.java
│   ├── Truck.java
│   ├── ParkingSpot.java
│   ├── ParkingFloor.java
│   └── ParkingTicket.java
├── strategy/
│   ├── parking/
│   │   ├── ParkingStrategy.java
│   │   ├── NearestFirstStrategy.java
│   │   ├── FarthestFirstStrategy.java
│   │   └── BestFitStrategy.java
│   └── fee/
│       ├── FeeStrategy.java
│       ├── FlatRateFeeStrategy.java
│       └── VehicleBasedFeeStrategy.java
├── util/
│   └── ParkingDurationUtil.java
├── service/
│   └── ParkingLotSystem.java
├── ui/
│   └── ParkingLotConsole.java
└── ParkingLotDemo.java
```

### Class responsibilities

| Class | Responsibility |
| --- | --- |
| VehicleSize | Explicit capacity levels and size compatibility |
| Vehicle | Common license number, size and validation |
| Bike / Car / Truck | Concrete vehicle types with fixed sizes |
| ParkingSpot | Spot identity, compatibility, occupancy, park/unpark operations |
| ParkingFloor | Spot registration, lookup and availability counts |
| ParkingTicket | Ticket identity, vehicle/spot references, timestamps and lifecycle |
| ParkingStrategy | Contract for selecting a suitable spot |
| FeeStrategy | Contract for computing a parking fee |
| ParkingDurationUtil | Shared billable-hour rounding logic |
| ParkingLotSystem | Coordinates entry, exit, strategies and active parking records |
| ParkingLotConsole | User input, menus, error handling and output |
| ParkingLotDemo | Application entry point and initial configuration |

## Business rules

### Vehicle compatibility

| Vehicle | Small | Medium | Large |
| --- | :---: | :---: | :---: |
| Bike | Yes | Yes | Yes |
| Car | No | Yes | Yes |
| Truck | No | No | Yes |

A smaller vehicle may use a larger spot. A larger vehicle cannot use a smaller spot. The spot's occupancy is derived from its parked vehicle reference instead of maintaining a redundant boolean.

### Allocation strategies

| Strategy | Selection policy |
| --- | --- |
| Nearest First | First compatible spot on the lowest-numbered available floor |
| Farthest First | First compatible spot on the highest-numbered available floor |
| Best Fit | Smallest compatible available spot across floors |

Within a floor, insertion order determines the first match; Best Fit breaks equal-size ties by traversal order. Floor number is a simplified proxy for distance, not a physical distance measurement.

### Fee policies

| Vehicle | Flat rate (default) | Vehicle-based rate |
| --- | ---: | ---: |
| Bike | INR 30/hour | INR 20/hour |
| Car | INR 30/hour | INR 40/hour |
| Truck | INR 30/hour | INR 60/hour |

The flat hourly rate is configurable. The minimum charge is one hour; any started hour is billed as a full hour. For example, parking a car for 61 minutes under vehicle-based pricing costs INR 80. Vehicle-based pricing uses the vehicle's size, not the allocated spot size.

## Workflows

### Vehicle entry

1. Validate the vehicle and check its license against the active vehicle set.
2. Ask the selected parking strategy to find an available, compatible spot.
3. If none is available, return an empty Optional.
4. Create a parking ticket and occupy the selected spot.
5. Store the ticket by ID and register the license as parked.
6. Return the ticket to the caller.

### Vehicle exit

1. Find the active ticket by its ID; return an empty Optional if missing.
2. Calculate the fee using the selected fee strategy and current elapsed duration.
3. Close the ticket and release its parking spot.
4. Remove the ticket and license from active records.
5. Return the calculated fee.

The current model uses the fee strategy selected at exit. Completed tickets are not persisted, and the program calculates charges rather than processing payments.

## Design decisions

- **Abstract class for Vehicle:** shares immutable fields, getters and constructor validation across related subclasses.
- **Interfaces for strategies:** expose common contracts for interchangeable algorithms rather than hardcoding allocation or price rules in the service.
- **Encapsulation:** parking and ticket state changes occur through business methods rather than unrestricted setters.
- **Single source of truth:** spot availability is derived from parkedVehicle; ticket activity is derived from exitTime.
- **Collections:** LinkedHashMap provides predictable traversal of spots, HashMap supports ticket lookup, HashSet supports duplicate detection, and EnumMap is suited to vehicle-size keys.
- **Optional:** communicates normal absence (full parking lot or unknown active ticket) explicitly.
- **BigDecimal:** represents decimal prices accurately; rates are constructed from strings.
- **Singleton:** provides one shared coordinator for this application. A production service may favor injected instances instead.
- **Layer separation:** console input/output does not implement pricing or allocation algorithms.

### SOLID principles applied

- **SRP:** models, strategies, orchestration and presentation have distinct responsibilities.
- **OCP:** new allocation and pricing strategies can implement the existing contracts.
- **LSP:** compatible vehicle subclasses can be used through the Vehicle abstraction.
- **ISP:** allocation and pricing have small, separate interfaces.
- **DIP:** orchestration delegates to strategy abstractions; the console receives its service dependency through a constructor.

## Complexity

Let F be the number of floors, N the total number of spots, S the spots on one floor, and A the active tickets.

| Operation | Time (worst-case unless noted) | Auxiliary space |
| --- | --- | --- |
| Add floor (duplicate search) | O(F) | O(1) amortized for list append |
| Add spot / ticket lookup / duplicate check | O(1) average | O(1) per added record |
| Find spot on one floor | O(S) | O(1) |
| Nearest / Farthest First | O(F log F + N) | O(F) |
| Best Fit | O(F + N) | O(1) |
| Display all availability | O(F + N) | O(1) per floor for fixed sizes |
| Exit by ticket ID | O(1) average, excluding general BigDecimal operand costs | O(1) for bounded values |

Core in-memory storage: O(F + N + A).

## Run locally

1. Install JDK 21 (or a compatible JDK supporting the project's Java syntax).
2. Open the repository in IntelliJ IDEA.
3. Select the configured JDK and mark the Java source directory as a source root if necessary.
4. Run the `main()` method in `ParkingLotDemo.java`.
5. Use the console menu to park vehicles, copy ticket IDs, view availability, change strategies and unpark vehicles.

The demonstrated configuration initializes three floors, each with three small, three medium and three large spots (27 total).

```text
1. Park Vehicle
2. Unpark Vehicle
3. Display Parking Availability
4. Change Parking Strategy
5. Change Fee Strategy
6. View Active Ticket Count
0. Exit
```

## Suggested demo and validation scenarios

- Park a bike, car and truck; verify compatible allocation.
- Switch allocation and pricing strategies at runtime.
- Attempt to park the same license twice.
- Fill compatible spots and verify graceful rejection.
- Exit with a valid ticket; verify the fee and released spot.
- Reuse a closed ticket or enter an unknown ticket ID.
- Verify hourly boundaries: 0, 59, 60, 61 and 120 minutes.

These are recommended manual regression scenarios, not a claim of automated test coverage.

## Current limitations and next steps

- The application stores data in memory; restarting loses parking sessions and configuration.
- Operations are not yet thread-safe. Concurrent entry gates can race during selection and allocation.
- Singleton initialization safety does not guarantee business-operation safety.
- Ticket closure and spot release are not transactional; fee duration and recorded exit time may differ slightly.
- Active tickets and mutable spot references require stronger ownership boundaries.
- License normalization currently occurs at console entry; a service-level invariant would be stronger.
- Add deterministic JUnit tests using an injected Clock, concurrency protection, ticket history, persistent storage and an optional REST API.

## Author

Suraj Kumar — Computer Science undergraduate and Java backend engineering enthusiast.

Built as a hands-on low-level design project to practice designing maintainable systems, defending architectural decisions and converting class diagrams into working software.
