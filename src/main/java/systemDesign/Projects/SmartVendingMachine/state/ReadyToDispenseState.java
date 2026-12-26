package systemDesign.Projects.SmartVendingMachine.state;

import systemDesign.Projects.SmartVendingMachine.enums.Denomination;
import systemDesign.Projects.SmartVendingMachine.model.PurchaseResult;

import java.util.Map;

public class ReadyToDispenseState implements VendingMachineState{
    @Override
    public PurchaseResult dispenseProduct(VendingMachineContext context){
        PurchaseResult purchaseResult = context.completePurchase();
        context.transitionTo(new IdleState());
        return purchaseResult;
    }
    @Override
    public Map<Denomination, Integer> cancelTransaction(VendingMachineContext context){
        Map<Denomination, Integer> refund = context.refundTransaction();
        context.transitionTo(new IdleState());
        return refund;
    }
}
