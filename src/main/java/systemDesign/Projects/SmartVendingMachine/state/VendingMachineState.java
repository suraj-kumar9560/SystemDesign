package systemDesign.Projects.SmartVendingMachine.state;

import systemDesign.Projects.SmartVendingMachine.enums.Denomination;
import systemDesign.Projects.SmartVendingMachine.model.PurchaseResult;

import java.util.Map;

public interface VendingMachineState {

    default void selectProduct(
            VendingMachineContext context,
            String slotCode) {

        throw new IllegalStateException(
                "Cannot select product in " +
                        getClass().getSimpleName()
        );
    }

    default void insertMoney(
            VendingMachineContext context,
            Denomination denomination) {

        throw new IllegalStateException(
                "Cannot insert money in " +
                        getClass().getSimpleName()
        );
    }

    default PurchaseResult dispenseProduct(
            VendingMachineContext context) {

        throw new IllegalStateException(
                "Cannot dispense product in " +
                        getClass().getSimpleName()
        );
    }

    default Map<Denomination, Integer> cancelTransaction(
            VendingMachineContext context) {

        throw new IllegalStateException(
                "Cannot cancel transaction in " +
                        getClass().getSimpleName()
        );
    }
}
