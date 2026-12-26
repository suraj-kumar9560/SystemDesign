package systemDesign.Projects.SmartVendingMachine.model;

import java.util.Objects;

public class ProductSlot {
    String slotCode;
    Product product;
    int quantity;
    public ProductSlot(String slotCode, Product product , int quantity){
        if(slotCode == null || slotCode.isBlank()){
            System.out.println("Slot Code cannot be empty");
            throw new IllegalArgumentException("Slot code cannot b empty");

        }
        if(quantity<0){
            System.out.println("quantity cannot be negative");
            throw new IllegalArgumentException("Quantity cannot be negateive");

        }

        this.product = Objects.requireNonNull(product);
        this.slotCode = slotCode;
        this.quantity = quantity;
    }

    public boolean isAvailable(){
        return quantity >0;
    }
    public void restock(int quantity){
        if(quantity<=0){
            System.out.println("Restock quantity must be positive");
            throw  new IllegalArgumentException("Restock quantity must be positive");
        }
        this.quantity = Math.addExact(this.quantity,quantity);
    }
    public Product dispense(){
        if(!isAvailable()){
            System.out.println("Product is out of stock");
            throw new IllegalStateException("Product is out of stock");
        }
        quantity--;
        return product;
    }

    public String getSlotCode() {
        return slotCode;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }
}
