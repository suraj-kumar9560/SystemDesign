package systemDesign.Projects.SmartVendingMachine.state;

public class IdleState implements VendingMachineState{
    @Override
    public void selectProduct(VendingMachineContext context , String slotCode){
        context.beginTransaction(slotCode);
        context.transitionTo(new AwaitingPaymentState());
    }
}
