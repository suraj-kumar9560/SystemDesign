package systemDesign.Projects.SmartVendingMachine.ui;


import systemDesign.Projects.SmartVendingMachine.enums.*;
import systemDesign.Projects.SmartVendingMachine.model.*;
import systemDesign.Projects.SmartVendingMachine.service.*;
import systemDesign.Projects.SmartVendingMachine.strategy.*;

import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

public class VendingMachineConsole {

    private final VendingMachine machine;
    private final Scanner scanner;

    public VendingMachineConsole(
            VendingMachine machine,
            Scanner scanner) {

        this.machine = Objects.requireNonNull(machine);
        this.scanner = Objects.requireNonNull(scanner);
    }
    private void displayMenu() {

        System.out.println("""

            ========================================
                   SMART VENDING MACHINE
            ========================================
            1. Display Products
            2. Select Product
            3. Insert Money
            4. Dispense Product
            5. Cancel Transaction / Refund
            6. View Current Transaction

            ------------ ADMINISTRATION ------------
            7. Restock Products
            8. Refill Machine Cash
            9. Change Return Strategy
            10. View Cash Inventory
            0. Exit
            ========================================
            """);
    }
    private String readInput(String message) {

        System.out.print(message);

        if (!scanner.hasNextLine()) {
            throw new EndOfInputException();
        }

        return scanner.nextLine().trim();
    }

    private int readInt(String message) {

        return Integer.parseInt(
                readInput(message)
        );
    }

    private static class EndOfInputException
            extends RuntimeException {
    }
    public void start() {

        try {

            while (true) {

                displayMenu();

                String choice = readInput(
                        "Enter your choice: "
                );

                try {

                    switch (choice) {

                        case "1" -> machine.displayInventory();

                        case "2" -> selectProduct();

                        case "3" -> insertMoney();

                        case "4" -> dispenseProduct();

                        case "5" -> cancelTransaction();

                        case "6" -> displayTransaction();

                        case "7" -> restockProduct();

                        case "8" -> refillCash();

                        case "9" -> changeStrategy();

                        case "10" -> displayCashInventory();

                        case "0" -> {
                            return;
                        }

                        default -> System.out.println(
                                "Invalid choice."
                        );
                    }

                } catch (IllegalArgumentException |
                         IllegalStateException |
                         ArithmeticException e) {

                    System.out.println(
                            "Error: " + e.getMessage()
                    );
                }
            }

        } catch (EndOfInputException e) {

            System.out.println("\nInput closed.");

        } finally {

            if (machine.getSelectedProduct().isPresent()) {
                cancelTransaction();
            }

            System.out.println(
                    "Thank you for using Smart Vending Machine!"
            );
        }
    }
    private void selectProduct() {

        machine.displayInventory();

        String slotCode = readInput(
                "Enter product code: "
        );

        machine.selectProduct(slotCode);

        Product product = machine.getSelectedProduct()
                .orElseThrow();

        System.out.println(
                "Product selected successfully!"
        );

        System.out.println(
                "Product: " + product.getName()
        );

        System.out.println(
                "Price: INR " + product.getPrice()
        );

        System.out.println(
                "State: " + machine.getStateName()
        );
    }
    private Denomination readDenomination() {

        System.out.println(
                "Supported denominations: 1, 2, 5, 10, 20, 50, 100"
        );

        int amount = readInt(
                "Enter denomination: "
        );

        for (Denomination denomination : Denomination.values()) {

            if (denomination.getValue() == amount) {
                return denomination;
            }
        }

        throw new IllegalArgumentException(
                "Unsupported denomination: " + amount
        );
    }
    private void insertMoney() {

        Denomination denomination = readDenomination();

        machine.insertMoney(denomination);

        System.out.println(
                "Inserted: INR " + denomination.getValue()
        );

        System.out.println(
                "Current balance: INR " + machine.getBalance()
        );

        System.out.println(
                "Remaining amount: INR " +
                        machine.getRemainingAmount()
        );

        System.out.println(
                "Current state: " + machine.getStateName()
        );
    }
    private void dispenseProduct() {

        PurchaseResult result = machine.dispenseProduct();

        System.out.println(
                "\nProduct dispensed successfully!"
        );

        displayReceipt(result);
    }
    private void displayReceipt(PurchaseResult result) {

        System.out.println(
                "========================================"
        );

        System.out.println("            PURCHASE RECEIPT");

        System.out.println(
                "========================================"
        );

        System.out.println(
                "Transaction ID: " + result.transactionId()
        );

        System.out.println(
                "Product: " + result.product().getName()
        );

        System.out.println(
                "Price: INR " + result.product().getPrice()
        );

        System.out.println(
                "Paid amount: INR " + result.paidAmount()
        );

        System.out.println(
                "Change: INR " + totalCash(result.change())
        );

        printCashBreakdown(result.change());

        System.out.println(
                "========================================"
        );

        System.out.println("Thank you for your purchase!");
    }
    private long totalCash(
            Map<Denomination, Integer> cash) {

        long total = 0;

        for (Map.Entry<Denomination, Integer> entry
                : cash.entrySet()) {

            total += (long) entry.getKey().getValue()
                    * entry.getValue();
        }

        return total;
    }
    private void printCashBreakdown(
            Map<Denomination, Integer> cash) {

        if (cash.isEmpty()) {
            System.out.println("No cash to return.");
            return;
        }

        for (Denomination denomination
                : Denomination.values()) {

            int count = cash.getOrDefault(
                    denomination, 0
            );

            if (count > 0) {

                System.out.println(
                        "INR " + denomination.getValue()
                                + " x " + count
                );
            }
        }
    }
    private void cancelTransaction() {

        Map<Denomination, Integer> refund =
                machine.cancelTransaction();

        System.out.println(
                "Transaction cancelled successfully!"
        );

        System.out.println(
                "Total refund: INR " + totalCash(refund)
        );

        printCashBreakdown(refund);

        System.out.println(
                "Current state: " + machine.getStateName()
        );
    }

    private void displayTransaction() {

        System.out.println(
                "Current state: " + machine.getStateName()
        );

        if (machine.getSelectedProduct().isEmpty()) {

            System.out.println(
                    "No active transaction."
            );

            return;
        }

        Product product = machine.getSelectedProduct()
                .orElseThrow();

        System.out.println(
                "Selected product: " + product.getName()
        );

        System.out.println(
                "Product price: INR " + product.getPrice()
        );

        System.out.println(
                "Balance: INR " + machine.getBalance()
        );

        System.out.println(
                "Remaining: INR " + machine.getRemainingAmount()
        );
    }
    private void restockProduct() {

        machine.displayInventory();

        String slotCode = readInput(
                "Enter slot code: "
        );

        int quantity = readInt(
                "Enter restock quantity: "
        );

        machine.restockProduct(slotCode, quantity);

        System.out.println(
                "Product restocked successfully!"
        );
    }

    private void refillCash() {

        Denomination denomination = readDenomination();

        int quantity = readInt(
                "Enter cash quantity: "
        );

        machine.refillCash(denomination, quantity);

        System.out.println(
                "Machine cash refilled successfully!"
        );
    }
    private void changeStrategy() {

        System.out.println("""

            Select Change Strategy:
            1. Bounded Change Strategy
            2. Exact Payment Only Strategy
            """);

        String choice = readInput(
                "Enter your choice: "
        );

        ChangeStrategy strategy = switch (choice) {

            case "1" -> new BoundedChangeStrategy();

            case "2" -> new ExactPaymentStrategy();

            default -> throw new IllegalArgumentException(
                    "Invalid strategy choice"
            );
        };

        machine.setChangeStrategy(strategy);

        System.out.println(
                "Change strategy updated successfully!"
        );
    }
    private void displayCashInventory() {

        Map<Denomination, Integer> cash =
                machine.getCashSnapshot();

        System.out.println(
                "========== CASH INVENTORY =========="
        );

        System.out.printf(
                "%-15s %-10s %-10s%n",
                "Denomination", "Quantity", "Value"
        );

        for (Denomination denomination
                : Denomination.values()) {

            int quantity = cash.getOrDefault(
                    denomination, 0
            );

            System.out.printf(
                    "%-15d %-10d %-10d%n",
                    denomination.getValue(),
                    quantity,
                    (long) denomination.getValue() * quantity
            );
        }

        System.out.println(
                "Total cash reserve: INR " + totalCash(cash)
        );

        System.out.println(
                "===================================="
        );
    }
}