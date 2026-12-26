package systemDesign.Projects.SmartVendingMachine.service;

import systemDesign.Projects.SmartVendingMachine.enums.Denomination;
import systemDesign.Projects.SmartVendingMachine.inventory.CashInventory;
import systemDesign.Projects.SmartVendingMachine.inventory.Inventory;
import systemDesign.Projects.SmartVendingMachine.model.Product;
import systemDesign.Projects.SmartVendingMachine.model.ProductSlot;
import systemDesign.Projects.SmartVendingMachine.model.PurchaseResult;
import systemDesign.Projects.SmartVendingMachine.model.Transaction;
import systemDesign.Projects.SmartVendingMachine.state.IdleState;
import systemDesign.Projects.SmartVendingMachine.state.VendingMachineContext;
import systemDesign.Projects.SmartVendingMachine.state.VendingMachineState;
import systemDesign.Projects.SmartVendingMachine.strategy.ChangeStrategy;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class VendingMachine {
    private final Inventory inventory;
    private final CashInventory cashInventory;

    private Transaction transaction;
    private VendingMachineState state;
    private ChangeStrategy changeStrategy;

    private final VendingMachineContext context = new MachineContext();

    public VendingMachine(Inventory inventory, CashInventory cashInventory, ChangeStrategy changeStrategy){
        this.inventory = Objects.requireNonNull(inventory);
        this.cashInventory = Objects.requireNonNull(cashInventory);
        this.changeStrategy = Objects.requireNonNull(changeStrategy);
        this.state = new IdleState();

    }

    public void displayInventory() {
        inventory.displayInventory();
    }

    public int getBalance() {

        return transaction == null
                ? 0
                : transaction.getBalance();
    }
    public int getRemainingAmount() {

        return transaction == null
                ? 0
                : transaction.getRemainingAmount();
    }
    public Optional<Product> getSelectedProduct() {

        if (transaction == null) {
            return Optional.empty();
        }

        return Optional.of(
                transaction.getSelectedSlot().getProduct()
        );
    }
    public String getStateName() {

        return state.getClass().getSimpleName();
    }
    public Map<Denomination, Integer> getCashSnapshot() {

        return cashInventory.getCashSnapshot();
    }
    private void ensureIdle() {

        if (transaction != null) {
            throw new IllegalStateException(
                    "Cannot modify machine during an active transaction"
            );
        }
    }
    public void restockProduct(
            String slotCode,
            int quantity) {

        ensureIdle();

        inventory.restock(slotCode, quantity);
    }
    public void refillCash(
            Denomination denomination,
            int quantity) {

        ensureIdle();

        cashInventory.addCash(denomination, quantity);
    }
    public void setChangeStrategy(ChangeStrategy strategy) {

        ensureIdle();

        this.changeStrategy =
                Objects.requireNonNull(strategy);
    }
    public void  selectProduct(String slotCode){
        state.selectProduct(context , slotCode);
    }
    public void  insertMoney(Denomination denomination){
        state.insertMoney(context , denomination);
    }
    public PurchaseResult dispenseProduct(){
        return state.dispenseProduct(context);
    }
    public Map<Denomination, Integer> cancelTransaction(){
        return state.cancelTransaction(context);
    }

    private Transaction requireTransaction(){
        if(transaction == null){
            throw  new IllegalArgumentException("No active transaction");
        }
        return transaction;
    }

    private class MachineContext implements  VendingMachineContext{

        @Override
        public void beginTransaction(String slotCode) {
            if(transaction != null){
                throw new IllegalStateException("Transaction already active");
            }
            ProductSlot slot = inventory.findSlot(slotCode).orElseThrow(()->new IllegalArgumentException("Invalid slot code"));
            if(!slot.isAvailable()){
                throw new IllegalStateException(
                        "Product is out of stock"
                );
            }
            transaction = new Transaction(slot);
        }

        @Override
        public void acceptMoney(Denomination denomination) {
            requireTransaction().addMoney(denomination);
        }

        @Override
        public boolean hasSufficientBalance() {

            return requireTransaction().hasSufficientBalance();
        }

        @Override
        public PurchaseResult completePurchase() {
            Transaction current = requireTransaction();
            ProductSlot slot = current.getSelectedSlot();

            if(!slot.isAvailable()){
                throw new IllegalStateException("Product is out of stock");
            }
            if(!current.hasSufficientBalance()){
                throw new IllegalStateException("Insufficient balance");
            }
            int changeAmount = current.calculateChange();
            Map<Denomination, Integer> insertedCash = current.getInsertedCash();
            Map<Denomination,Integer> availableCash = cashInventory.getAvailableCashWith(insertedCash);

            Map<Denomination, Integer> change = changeStrategy.calculateChange(changeAmount, availableCash).orElseThrow(()->new IllegalArgumentException("Exact change unavailable. "+ "please cancel for a refund"));

            change = Map.copyOf(change);

            validateChange(changeAmount, availableCash, change);
            int paidAmount = current.getBalance();

            cashInventory.settlePayment(insertedCash, change);
            Product product = slot.dispense();

            PurchaseResult result = new PurchaseResult(
                    current.getTransactionId(),
                    product,
                    paidAmount,
                    change
            );

            transaction = null;
            return result;

        }


        @Override
        public Map<Denomination, Integer> refundTransaction() {

            Transaction current = requireTransaction();

            Map<Denomination, Integer> refund =
                    current.getInsertedCash();

            transaction = null;

            return refund;
        }

        @Override
        public void transitionTo(VendingMachineState newState) {
            state = Objects.requireNonNull(newState);
        }
        private void validateChange(
                int requiredAmount,
                Map<Denomination, Integer> availableCash,
                Map<Denomination, Integer> change) {

            long total = 0;

            for (Map.Entry<Denomination, Integer> entry
                    : change.entrySet()) {

                Denomination denomination = entry.getKey();

                int count = entry.getValue();

                int available = availableCash.getOrDefault(
                        denomination, 0
                );

                if (count < 0 || count > available) {
                    throw new IllegalStateException(
                            "Invalid change denomination quantity"
                    );
                }

                total += (long) denomination.getValue() * count;
            }

            if (total != requiredAmount) {
                throw new IllegalStateException(
                        "Incorrect change calculation"
                );
            }
        }
    }
}
