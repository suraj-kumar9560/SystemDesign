package systemDesign.Projects.SmartVendingMachine.state;

import systemDesign.Projects.SmartVendingMachine.enums.Denomination;

import java.util.Map;

public class AwaitingPaymentState implements VendingMachineState{
    @Override
    public void insertMoney(
            VendingMachineContext context, Denomination denomination
            ){
        context.acceptMoney(denomination);
        if(context.hasSufficientBalance()){
            context.transitionTo(new ReadyToDispenseState());
        }
    }
    @Override
    public Map<Denomination, Integer> cancelTransaction(VendingMachineContext context){
        Map<Denomination, Integer> refund = context.refundTransaction();
        context.transitionTo(new IdleState());
        return refund;
    }

}
