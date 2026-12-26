package systemDesign.Projects.SmartVendingMachine;


import systemDesign.Projects.SmartVendingMachine.enums.*;
import systemDesign.Projects.SmartVendingMachine.model.*;
import systemDesign.Projects.SmartVendingMachine.inventory.*;
import systemDesign.Projects.SmartVendingMachine.strategy.*;
import systemDesign.Projects.SmartVendingMachine.service.*;
import systemDesign.Projects.SmartVendingMachine.ui.*;

import java.util.Scanner;

public class VendingMachineDemo {

    public static void main(String[] args) {

        Inventory inventory = initializeInventory();

        CashInventory cashInventory = initializeCash();

        VendingMachine machine = new VendingMachine(
                inventory,
                cashInventory,
                new BoundedChangeStrategy()
        );

        try (Scanner scanner = new Scanner(System.in)) {

            VendingMachineConsole console =
                    new VendingMachineConsole(
                            machine, scanner
                    );

            console.start();
        }
    }

    private static Inventory initializeInventory() {

        Inventory inventory = new Inventory();

        inventory.addSlot(new ProductSlot(
                "A1",
                new Product("P001", "Water", 20),
                5
        ));

        inventory.addSlot(new ProductSlot(
                "A2",
                new Product("P002", "Chocolate", 35),
                3
        ));

        inventory.addSlot(new ProductSlot(
                "A3",
                new Product("P003", "Chips", 30),
                4
        ));

        inventory.addSlot(new ProductSlot(
                "B1",
                new Product("P004", "Juice", 40),
                3
        ));

        inventory.addSlot(new ProductSlot(
                "B2",
                new Product("P005", "Cookies", 25),
                2
        ));

        inventory.addSlot(new ProductSlot(
                "B3",
                new Product("P006", "Cola", 50),
                0
        ));

        return inventory;
    }

    private static CashInventory initializeCash() {

        CashInventory cash = new CashInventory();

        cash.addCash(Denomination.ONE, 10);
        cash.addCash(Denomination.TWO, 10);
        cash.addCash(Denomination.FIVE, 10);
        cash.addCash(Denomination.TEN, 5);
        cash.addCash(Denomination.TWENTY, 5);

        return cash;
    }
}