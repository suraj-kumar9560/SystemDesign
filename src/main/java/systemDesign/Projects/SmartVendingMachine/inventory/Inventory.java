package systemDesign.Projects.SmartVendingMachine.inventory;

import systemDesign.Projects.SmartVendingMachine.model.ProductSlot;

import java.util.*;

public class Inventory {
    private final Map<String, ProductSlot> slots;
    public Inventory(){
        slots = new LinkedHashMap<>();

    }
    public void addSlot(ProductSlot slot){
        Objects.requireNonNull(slot);
        if(slots.putIfAbsent(slot.getSlotCode(),slot)!=null){
            System.out.println("Slot code already exists");
            throw  new IllegalArgumentException(
                    "Slot code already exists"
            );
        }
    }
    public Optional<ProductSlot>findSlot(String sloteCode){
        Objects.requireNonNull(sloteCode);

        String code = sloteCode.trim().toUpperCase(Locale.ROOT);
        return Optional.ofNullable(slots.get(code));
    }
    public void restock(String slotCode, int quantity) {

        ProductSlot slot = findSlot(slotCode)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid slot code"
                        )
                );

        slot.restock(quantity);
    }
    public Collection<ProductSlot> getSlots(){
        return Collections.unmodifiableCollection(slots.values());
    }
    public void displayInventory() {

        System.out.println("==============================================");

        System.out.printf(
                "%-8s %-15s %-10s %-10s%n",
                "Code", "Product", "Price", "Stock"
        );

        System.out.println("==============================================");

        for (ProductSlot slot : slots.values()) {

            System.out.printf(
                    "%-8s %-15s %-10d %-10s%n",
                    slot.getSlotCode(),
                    slot.getProduct().getName(),
                    slot.getProduct().getPrice(),
                    slot.isAvailable()
                            ? String.valueOf(slot.getQuantity())
                            : "SOLD OUT"
            );
        }

        System.out.println("==============================================");
    }
}
