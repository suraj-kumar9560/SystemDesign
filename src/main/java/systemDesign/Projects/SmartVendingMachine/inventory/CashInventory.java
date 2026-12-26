package systemDesign.Projects.SmartVendingMachine.inventory;

import systemDesign.Projects.SmartVendingMachine.enums.Denomination;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class CashInventory {
    private final Map<Denomination, Integer> cash;
    public CashInventory(){
        cash= new EnumMap<>(Denomination.class);
    }
    public void addCash(Denomination denomination ,int quantity){
        Objects.requireNonNull(denomination);
        if(quantity<=0){
            System.out.println("Cash quantity must be positive");
            throw new IllegalArgumentException("Cash quantity must be positive");
        }
        cash.merge(denomination, quantity, Math::addExact);
    }
    public Map<Denomination, Integer> getCashSnapshot() {

        return Map.copyOf(cash);
    }
    public Map<Denomination, Integer> getAvailableCashWith(
            Map<Denomination, Integer> insertedCash) {

        Objects.requireNonNull(insertedCash);

        Map<Denomination, Integer> available =
                new EnumMap<>(Denomination.class);

        available.putAll(cash);

        insertedCash.forEach((denomination, quantity) -> {

            Objects.requireNonNull(denomination);
            Objects.requireNonNull(quantity);

            if (quantity < 0) {
                throw new IllegalArgumentException(
                        "Cash quantity cannot be negative"
                );
            }
            available.merge(
                    denomination,
                    quantity,
                    Math::addExact
            );
        });

        return Map.copyOf(available);
    }
    public void settlePayment(
            Map<Denomination, Integer> insertedCash,
            Map<Denomination, Integer> change) {

        Objects.requireNonNull(change);

        Map<Denomination, Integer> updatedCash =
                new EnumMap<>(Denomination.class);

        updatedCash.putAll(
                getAvailableCashWith(insertedCash)
        );

        for (Map.Entry<Denomination, Integer> entry
                : change.entrySet()) {

            Denomination denomination =
                    Objects.requireNonNull(entry.getKey());

            int required =
                    Objects.requireNonNull(entry.getValue());

            int available =
                    updatedCash.getOrDefault(denomination, 0);

            if (required < 0 || required > available) {

                throw new IllegalStateException(
                        "Insufficient cash for settlement"
                );
            }

            int remaining = available - required;

            if (remaining == 0) {
                updatedCash.remove(denomination);
            } else {
                updatedCash.put(denomination, remaining);
            }
        }
        // Commit only after all validations succeed
        cash.clear();
        cash.putAll(updatedCash);
    }
}
