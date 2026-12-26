package systemDesign.Projects.SmartVendingMachine.model;

import systemDesign.Projects.SmartVendingMachine.enums.Denomination;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class Transaction {
    private final String transactionId;
    private final ProductSlot selectedSlot;
    private final Map<Denomination, Integer> insertedCash;

    public Transaction(ProductSlot selectedSlot){
        this.selectedSlot = Objects.requireNonNull(selectedSlot);

        if(!selectedSlot.isAvailable()){
            System.out.println(" Selected Product is out of Stock");
            throw new IllegalArgumentException(
                    "Selected product is out of Stock"
            );
        }
        this.transactionId = UUID.randomUUID().toString();
        this.insertedCash = new EnumMap<>(Denomination.class);
    }

    public int getBalance(){
        int balance = 0;
        for (Map.Entry<Denomination,Integer> entry : insertedCash.entrySet()){
            int amount = Math.multiplyExact(entry.getKey().getValue(), entry.getValue());
            balance = Math.addExact(balance,amount);
        }
        return balance;
    }
    public void addMoney(Denomination denomination){
        Objects.requireNonNull(denomination);
        Math.addExact(getBalance(),denomination.getValue());
        insertedCash.merge(
                denomination,1, Math::addExact
        );
    }
    public int getProductPrice(){
        return selectedSlot.getProduct().getPrice();
    }
    public boolean hasSufficientBalance(){
        return getBalance() >= getProductPrice();
    }
    public int getRemainingAmount(){
        return Math.max(0,getProductPrice()-getBalance());
    }
    public int calculateChange(){
        if(!hasSufficientBalance()){
            System.out.println("Insufficient balance");
            throw new IllegalArgumentException("Insufficient balance");
        }
        return getBalance()-getProductPrice();
    }
    public Map<Denomination, Integer> getInsertedCash(){
        return Map.copyOf(insertedCash);
    }
    public String getTransactionId(){
        return transactionId;
    }
    public ProductSlot getSelectedSlot(){
        return selectedSlot;
    }

}
