package systemDesign.Projects.SmartVendingMachine.state;

import systemDesign.Projects.SmartVendingMachine.enums.Denomination;
import systemDesign.Projects.SmartVendingMachine.model.PurchaseResult;

import java.util.Map;


public interface VendingMachineContext {

    void beginTransaction(String slotCode);

    void acceptMoney(Denomination denomination);

    boolean hasSufficientBalance();

    PurchaseResult completePurchase();

    Map<Denomination, Integer> refundTransaction();

    void transitionTo(VendingMachineState state);
}
