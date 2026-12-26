# Smart Vending Machine | Java LLD

> **Day 02/30 — 30 Days, 30 Low-Level Design Projects**

A menu-driven smart vending machine designed in Core Java to demonstrate how a state-driven application manages products, inventory, cash payments, exact change, refunds and purchase sessions while keeping business rules separate from presentation.

**Author:** Suraj Kumar  
**Repository:** [SystemDesign](https://github.com/suraj-kumar9560/SystemDesign)  
**Scope:** In-memory, single-threaded cash-payment simulation.

## Table of contents

- [Features](#features)
- [Business requirements](#business-requirements)
- [Architecture and UML](#architecture-and-uml)
- [Project structure](#project-structure)
- [Class responsibilities](#class-responsibilities)
- [State Design Pattern](#state-design-pattern)
- [Strategy Design Pattern](#strategy-design-pattern)
- [Bounded change calculation](#bounded-change-calculation)
- [Purchase and refund workflows](#purchase-and-refund-workflows)
- [Engineering decisions](#engineering-decisions)
- [SOLID principles](#solid-principles)
- [Complexity analysis](#complexity-analysis)
- [Run locally](#run-locally)
- [Manual validation scenarios](#manual-validation-scenarios)
- [Limitations and future improvements](#limitations-and-future-improvements)
- [Interview revision](#interview-revision)

## Features

- Product selection by unique slot code.
- Live product availability and stock management.
- Support for cash denominations of INR 1, 2, 5, 10, 20, 50 and 100.
- Unique purchase-session IDs using UUID.
- Balance, remaining payment and required change calculation.
- State-controlled product selection, payment, dispensing and cancellation.
- Exact change using bounded backtracking over available cash denominations.
- Configurable exact-payment-only policy.
- Refund of original deposited denominations on cancellation.
- Validation of invalid inputs, unavailable products and unsupported state operations.
- Cash reserve management and validate-before-commit settlement.
- Purchase receipts with transaction ID, product, price, paid amount and change.
- Restocking, cash refilling, changing the return strategy and inspecting cash inventory.
- Menu-driven console with automatic cancellation of an active transaction on normal exit or end of input.

## Business requirements

### Initial demo configuration

| Slot | Product | Price (INR) | Initial quantity |
| --- | --- | ---: | ---: |
| A1 | Water | 20 | 5 |
| A2 | Chocolate | 35 | 3 |
| A3 | Chips | 30 | 4 |
| B1 | Juice | 40 | 3 |
| B2 | Cookies | 25 | 2 |
| B3 | Cola | 50 | 0 |

The example contains six slots, 17 products and an initial cash reserve of INR 230.

### Rules

1. A customer must select an existing, in-stock slot before inserting money.
2. A machine supports only one active customer transaction at a time.
3. Payment must reach the product price before dispensing.
4. Once sufficient money has been inserted, additional deposits are rejected.
5. A purchase succeeds only when the machine can return the exact required change under the current policy.
6. A failed change calculation leaves the transaction active, product stock unchanged and cash uncommitted.
7. Cancellation returns the original inserted cash; the machine's permanent cash reserve is unchanged.
8. A successful purchase reduces the selected stock by one and increases the cash reserve by the product price.
9. Restocking, cash refilling and policy changes are permitted only when no transaction is active.
10. Prices are expressed in positive, whole rupees. Physical cash handling and hardware dispensing are simulated.

## Architecture and UML

### Layered architecture

```mermaid
flowchart TD
    Demo[VendingMachineDemo] --> UI[VendingMachineConsole]
    UI --> VM[VendingMachine service]
    VM --> States[VendingMachineState]
    States --> Context[Private MachineContext]
    Context --> TX[Transaction]
    Context --> INV[Inventory]
    Context --> Cash[CashInventory]
    Context --> Strategy[ChangeStrategy]
    INV --> Slot[ProductSlot]
    Slot --> Product[Product]
    TX --> Slot
    TX --> D[Denomination]
    Cash --> D
    Strategy --> Bounded[BoundedChangeStrategy]
    Strategy --> Exact[ExactPaymentOnlyStrategy]
    Context --> Result[PurchaseResult]
```

- **Presentation:** Input, output, menu and receipts.
- **Application/service:** Purchase orchestration, state transitions through state objects, validation and settlement.
- **Domain:** Immutable products, mutable stock, active transaction and purchase result.
- **Inventory:** Product lookup and machine cash reserve.
- **Policy:** Interchangeable state behaviour and change-calculation algorithms.

### UML class diagram

```mermaid
classDiagram
    class VendingMachine {
        -Inventory inventory
        -CashInventory cashInventory
        -Transaction transaction
        -VendingMachineState state
        -ChangeStrategy changeStrategy
        -VendingMachineContext context
        +selectProduct(String slotCode) void
        +insertMoney(Denomination denomination) void
        +dispenseProduct() PurchaseResult
        +cancelTransaction() Map
        +getBalance() int
        +getRemainingAmount() int
        +getSelectedProduct() Optional
        +getStateName() String
        +restockProduct(String code, int quantity) void
        +refillCash(Denomination denomination, int quantity) void
        +setChangeStrategy(ChangeStrategy strategy) void
    }

    class VendingMachineContext {
        <<interface>>
        +beginTransaction(String code) void
        +acceptMoney(Denomination denomination) void
        +hasSufficientBalance() boolean
        +completePurchase() PurchaseResult
        +refundTransaction() Map
        +transitionTo(VendingMachineState state) void
    }

    class MachineContext {
        <<private inner class>>
    }

    class VendingMachineState {
        <<interface>>
        +selectProduct(context, code) void
        +insertMoney(context, denomination) void
        +dispenseProduct(context) PurchaseResult
        +cancelTransaction(context) Map
    }
    class IdleState
    class AwaitingPaymentState
    class ReadyToDispenseState

    class Product {
        -String productId
        -String name
        -int price
        +getProductId() String
        +getName() String
        +getPrice() int
    }

    class ProductSlot {
        -String slotCode
        -Product product
        -int quantity
        +isAvailable() boolean
        +restock(int quantity) void
        +dispense() Product
    }

    class Inventory {
        -Map~String,ProductSlot~ slots
        +addSlot(ProductSlot slot) void
        +findSlot(String code) Optional
        +restock(String code, int quantity) void
        +displayInventory() void
    }

    class Transaction {
        -String transactionId
        -ProductSlot selectedSlot
        -Map~Denomination,Integer~ insertedCash
        +addMoney(Denomination denomination) void
        +getBalance() int
        +hasSufficientBalance() boolean
        +getRemainingAmount() int
        +calculateChange() int
        +getInsertedCash() Map
    }

    class Denomination {
        <<enumeration>>
        ONE
        TWO
        FIVE
        TEN
        TWENTY
        FIFTY
        HUNDRED
        +getValue() int
    }

    class CashInventory {
        -Map~Denomination,Integer~ cash
        +addCash(Denomination denomination, int quantity) void
        +getCashSnapshot() Map
        +getAvailableCashWith(Map insertedCash) Map
        +settlePayment(Map insertedCash, Map change) void
    }

    class PurchaseResult {
        <<record>>
        +String transactionId
        +Product product
        +int paidAmount
        +Map change
    }

    class ChangeStrategy {
        <<interface>>
        +calculateChange(int amount, Map availableCash) Optional
    }
    class BoundedChangeStrategy
    class ExactPaymentOnlyStrategy
    class VendingMachineConsole
    class VendingMachineDemo

    VendingMachineDemo ..> VendingMachineConsole : starts
    VendingMachineConsole --> VendingMachine : calls
    VendingMachine *-- MachineContext
    MachineContext ..|> VendingMachineContext
    VendingMachine --> VendingMachineState : current state
    VendingMachine --> ChangeStrategy : selected policy
    VendingMachine --> Inventory
    VendingMachine --> CashInventory
    VendingMachine --> Transaction : active session
    VendingMachineState ..> VendingMachineContext
    VendingMachineState <|.. IdleState
    VendingMachineState <|.. AwaitingPaymentState
    VendingMachineState <|.. ReadyToDispenseState
    ChangeStrategy <|.. BoundedChangeStrategy
    ChangeStrategy <|.. ExactPaymentOnlyStrategy
    Inventory --> ProductSlot : contains
    ProductSlot --> Product
    Transaction --> ProductSlot
    Transaction ..> Denomination
    CashInventory ..> Denomination
    PurchaseResult --> Product
    PurchaseResult ..> Denomination
    MachineContext ..> PurchaseResult
```

The diagram uses associations for injected dependencies and shared product references. The private context object is owned by its vending machine. Exclusive ownership of injected inventories is assumed rather than enforced.

## Project structure

Relative to the Java source root:

```text
systemDesign/Projects/SmartVendingMachine/
├── enums/
│   └── Denomination.java
├── model/
│   ├── Product.java
│   ├── ProductSlot.java
│   ├── Transaction.java
│   └── PurchaseResult.java
├── inventory/
│   ├── Inventory.java
│   └── CashInventory.java
├── state/
│   ├── VendingMachineState.java
│   ├── VendingMachineContext.java
│   ├── IdleState.java
│   ├── AwaitingPaymentState.java
│   └── ReadyToDispenseState.java
├── strategy/
│   ├── ChangeStrategy.java
│   ├── BoundedChangeStrategy.java
│   └── ExactPaymentOnlyStrategy.java
├── service/
│   └── VendingMachine.java
├── ui/
│   └── VendingMachineConsole.java
├── VendingMachineDemo.java
└── overview.md
```

## Class responsibilities

| Class | Responsibility and design rationale |
| --- | --- |
| Product | Immutable identity, name and positive whole-rupee price. No unnecessary subclasses for individual snacks. |
| ProductSlot | A compartment with fixed code and product; validates and manages stock changes. |
| Inventory | Registers unique slot codes in a LinkedHashMap, finds slots and reports availability. |
| Denomination | Enum defining accepted cash values with type-safe representation. |
| Transaction | Unique UUID, selected slot, inserted denomination counts, balance and payment calculations. |
| CashInventory | Permanent machine reserve, combined cash snapshot and validated settlement. |
| PurchaseResult | Record containing purchase details and a defensive copy of returned cash. |
| VendingMachineState | Common state-dependent operations; default methods reject invalid operations. |
| VendingMachineContext | Narrow internal operation contract used by the state objects. |
| IdleState | Starts a transaction after valid product selection. |
| AwaitingPaymentState | Accepts deposits, moves to ReadyToDispenseState when sufficient and permits refunds. |
| ReadyToDispenseState | Requests purchase completion or refunds; returns to IdleState only after success. |
| ChangeStrategy | Contract for calculating an exact denomination combination without modifying cash. |
| BoundedChangeStrategy | Backtracking with available denomination quantities. |
| ExactPaymentOnlyStrategy | Succeeds only when the required change is zero. |
| VendingMachine | Coordinates dependent components and protects the public business-operation boundary. |
| MachineContext | Private inner implementation of internal operations, avoiding exposure of transition and settlement helpers. |
| VendingMachineConsole | Reads and validates input, invokes service operations, prints results and handles expected errors. |
| VendingMachineDemo | Initializes sample products, cash, strategy and console. |

## State Design Pattern

The State Pattern is a behavioral pattern that encapsulates behavior dependent on an object's internal state. Instead of duplicating state checks in every public operation, VendingMachine delegates operations to its current state instance.

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> AwaitingPayment: Select valid in-stock product
    AwaitingPayment --> AwaitingPayment: Insert insufficient amount
    AwaitingPayment --> ReadyToDispense: Sufficient payment
    AwaitingPayment --> Idle: Cancel and refund
    ReadyToDispense --> ReadyToDispense: Change unavailable
    ReadyToDispense --> Idle: Purchase successful
    ReadyToDispense --> Idle: Cancel and refund
```

| Operation | Idle | Awaiting payment | Ready to dispense |
| --- | :---: | :---: | :---: |
| Select product | Yes | No | No |
| Insert cash | No | Yes | No |
| Dispense | No | No | Yes |
| Cancel / refund | No | Yes | Yes |

Example delegation:

```java
public void insertMoney(Denomination denomination) {
    state.insertMoney(context, denomination);
}
```

The actual implementation is selected through runtime polymorphism. Default interface methods reject unsupported operations, while each state overrides the operations it permits. Transitions occur after successful internal operations, so a failure does not incorrectly reset the state.

## Strategy Design Pattern

The Strategy Pattern encapsulates interchangeable algorithms behind a common interface.

```java
public interface ChangeStrategy {
    Optional<Map<Denomination, Integer>> calculateChange(
        int amount,
        Map<Denomination, Integer> availableCash
    );
}
```

| Strategy | Behavior |
| --- | --- |
| BoundedChangeStrategy | Searches for exact change from available denominations and counts. |
| ExactPaymentOnlyStrategy | Returns success only when required change is zero. |

The machine can change policies while idle without modifying the purchase workflow.

- `Optional.of(Map.of())` means successful calculation with zero change required.
- `Optional.of(nonEmptyMap)` represents a valid change combination.
- `Optional.empty()` means exact change cannot be produced using the selected policy.

**State vs Strategy:** State determines when an operation is valid; Strategy determines how an algorithm is executed.

## Bounded change calculation

Greedy change selection is not reliable when cash quantities are limited.

Example: return INR 6 with one INR 5 coin and three INR 2 coins, but no INR 1 coins.

- Greedy picks INR 5 and cannot form the remaining INR 1.
- Backtracking skips INR 5 when needed and finds three INR 2 coins.

```mermaid
flowchart TD
    A[Remaining change = 6] --> B[Use one 5]
    A --> C[Skip 5]
    B --> D[Remaining 1]
    D --> E[Failure: no 1 coin]
    C --> F[Use three 2 coins]
    F --> G[Remaining 0: success]
```

The recursive implementation sorts denominations from largest to smallest and tries counts from the maximum feasible quantity down to zero:

```java
int maxCount = Math.min(
    available,
    remaining / denomination.getValue()
);
```

When a branch fails, the algorithm explores alternative counts. It returns the first valid exact solution, not necessarily a minimum-coin solution. The available cash snapshot remains unchanged during the search.

## Purchase and refund workflows

### Purchase flowchart

```mermaid
flowchart TD
    A[Display products] --> B[Select slot]
    B --> C{Valid and in stock?}
    C -- No --> D[Reject; remain idle]
    C -- Yes --> E[Create active transaction]
    E --> F[Insert cash]
    F --> G{Sufficient balance?}
    G -- No --> F
    G -- Yes --> H[Ready to dispense]
    H --> I[Request dispense]
    I --> J[Compute change from available cash]
    J --> K{Valid exact change?}
    K -- No --> L[Keep transaction active]
    K -- Yes --> M[Validate stock and change plan]
    M --> N[Settle cash and dispense product]
    N --> O[Return receipt and clear transaction]
    O --> P[Idle]
    E --> R[Cancel]
    H --> R
    L --> R
    R --> S[Refund original deposited denominations]
    S --> P
```

### End-to-end example

1. Select Chocolate (A2), priced at INR 35.
2. Machine enters AwaitingPaymentState.
3. Insert INR 50; machine enters ReadyToDispenseState.
4. Required change is INR 15.
5. BoundedChangeStrategy finds one INR 10 and one INR 5.
6. The machine validates denomination availability and verifies that the change total equals INR 15.
7. It settles the cash, dispenses the product, returns a PurchaseResult and returns to IdleState.

### Cash settlement invariant

| Item | Amount (INR) |
| --- | ---: |
| Initial reserve | 230 |
| Inserted cash | +50 |
| Change returned | -15 |
| Final reserve | 265 |
| Net increase | 35 (product price) |

Customer money remains in the Transaction until purchase completion. CashInventory prepares an updated denomination map before committing it. Failed change validation does not modify the reserve, and cancellation can return the customer's original cash.

Cash settlement and stock decrement are coordinated in sequence; they do not represent a database transaction or a hardware-level atomic operation.

## Engineering decisions

- **Product vs ProductSlot:** Product describes what is sold; the slot owns stock and location. Several slots can reference the same immutable product.
- **Integer money:** Whole-rupee pricing supports exact integer arithmetic. Fractional prices would require paise-based integers or BigDecimal.
- **EnumMap for cash:** All keys belong to Denomination; a compact enum-specific map represents counts.
- **LinkedHashMap for inventory:** Average constant-time slot lookup and predictable insertion-order display.
- **Derived balance:** Transaction calculates the balance from the cash map, avoiding duplicated state and preserving original denominations.
- **Optional for expected absence:** Unknown slot and unavailable exact change are communicated explicitly.
- **Defensive copies:** Map.copyOf provides an unmodifiable snapshot rather than exposing the mutable cash map.
- **Records:** PurchaseResult is a data carrier with generated accessors and defensive copying of the change map.
- **Constructor injection:** Independent vending machine instances receive their own dependencies and selected change strategy.
- **No Singleton:** Multiple machines should be able to maintain separate inventory, reserve and transaction state.
- **Private context:** Internal operations cannot be called directly through the public machine interface.
- **Validation before mutation:** Invalid state, insufficient stock and unavailable change should be rejected before committing a purchase.
- **Exception handling:** The console handles expected invalid inputs and business-rule exceptions.

## SOLID principles

| Principle | Application |
| --- | --- |
| SRP | ProductSlot manages stock; Transaction manages session data; CashInventory manages reserve; strategies calculate change; console handles interaction. |
| OCP | Additional change policies can implement ChangeStrategy without modifying purchase orchestration. New transitions may still require updating existing states. |
| LSP | State and strategy implementations follow their contracts, including defined rejection and absence behavior. |
| ISP | State-dependent operations, internal context operations and change calculation are separated into focused interfaces. |
| DIP | VendingMachine delegates to state and strategy abstractions; dependencies are supplied by constructors. |

## Complexity analysis

Let N be the number of slots, D the number of supported denominations, A the required change amount, and c_i the available quantity for denomination v_i.

| Operation | Time complexity | Auxiliary space |
| --- | --- | --- |
| Add / find / restock a slot | O(1) average | O(1) per entry |
| Display inventory | O(N) | O(1) excluding output |
| Dispense from slot | O(1) | O(1) |
| Add denomination and derive total balance | O(D) | O(1) |
| Cash snapshot, combination, settlement | O(D) | O(D) |
| ExactPaymentOnlyStrategy | O(1) | O(1) |
| BoundedChangeStrategy | O(D log D + D × product of (min(c_i, floor(A/v_i)) + 1)) upper bound | O(D) |

The bounded search can revisit equivalent subproblems and may become expensive with larger values and counts. Memoization or bounded dynamic programming can improve it. For the fixed seven denominations and small demo amounts, the search is intentionally simple.

Overall in-memory storage is O(N + D) for one machine with one active transaction, excluding Java object constants.

## Run locally

1. Clone the [SystemDesign repository](https://github.com/suraj-kumar9560/SystemDesign).
2. Open the repository in IntelliJ IDEA and load the existing Maven project.
3. Use a compatible JDK (Java 21 or 22 recommended; the project uses records, text blocks and switch expressions).
4. Run the `main()` method in `VendingMachineDemo.java`.

```text
1. Display Products
2. Select Product
3. Insert Money
4. Dispense Product
5. Cancel Transaction / Refund
6. View Current Transaction

----------- ADMINISTRATION -----------
7. Restock Products
8. Refill Machine Cash
9. Change Return Strategy
10. View Cash Inventory
0. Exit
```

## Manual validation scenarios

These are suggested regression cases and expected outcomes; automated JUnit testing has not been included in this version.

| Scenario | Expected behavior |
| --- | --- |
| Select invalid slot | Selection rejected; remains idle |
| Select B3 before restocking | Out-of-stock rejection |
| Insert cash while idle | Invalid-state rejection |
| Insert less than price and dispense | Invalid-state rejection; payment preserved |
| Pay exact price | Successful purchase, zero change |
| Pay extra with a valid change combination | Correct change and one unit of stock consumed |
| Exact change unavailable | Failed purchase; stock and reserve unchanged |
| Cancel before or after sufficient payment | Original cash refunded and state reset |
| Select a second product mid-transaction | Rejected |
| Dispense twice after successful purchase | Second dispense rejected |
| Switch policy or restock while active | Rejected |
| Refill cash while idle | Reserve increases by the added denominations |
| Exit with an active transaction | Active purchase cancelled and simulated refund displayed |
| Bounded change counterexample: 6, one 5 and three 2s | Returns three 2s |
| Cash settlement invariant | Final reserve minus initial reserve equals product price |

## Limitations and future improvements

- Data is in memory; restarting loses state.
- The project is single-threaded and assumes trusted ownership of injected dependencies.
- Cash settlement and stock decrement are not jointly atomic across components.
- No physical cash escrow, hardware dispenser, UPI/card payment gateway or administrator authentication.
- No physical slot capacity limit, persistent purchase history or machine telemetry.
- Automated unit/integration tests are a planned improvement rather than a completed deliverable.
- Possible enhancements include bounded memoized change search, concurrency protection, persistence, payment abstractions, role-based admin operations, transaction receipts in storage and a Spring Boot REST adapter.

## Interview revision

**Why was State selected instead of an enum plus switch?**  
State objects separate state-specific behavior, transitions and invalid operations. A simple enum may still be preferable for very small machines.

**Why use Strategy separately?**  
Change calculation can evolve independently of purchase state and business workflow.

**Why not use greedy change calculation?**  
Limited denomination counts can make a locally optimal choice lead to a dead end.

**Why is a failed purchase not automatically reset?**  
The customer still owns the deposited cash. Keeping the active transaction lets them request a refund.

**Why keep temporary deposits apart from permanent cash?**  
Refunds return exactly the original denomination quantities, without needing to reverse a partially committed purchase.

**Why use a private context?**  
It allows state classes to request internal operations without exposing settlement and raw state transitions as public machine methods.

**Why is Singleton inappropriate?**  
Each vending machine needs independent product stock, cash and transaction state.

**How would the system become production-ready?**  
Add explicit transaction ownership and concurrency controls, durable data, hardware/payment integration, authentication and deterministic automated tests.

---

**Suraj Kumar** | Computer Science Undergraduate | Java Backend Engineering

Built as a hands-on Low-Level Design project to understand state-driven software, algorithmic policies, object responsibilities and reliable business workflows.
