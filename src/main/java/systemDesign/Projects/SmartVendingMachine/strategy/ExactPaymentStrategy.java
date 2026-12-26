package systemDesign.Projects.SmartVendingMachine.strategy;

import systemDesign.Projects.SmartVendingMachine.enums.Denomination;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class ExactPaymentStrategy implements ChangeStrategy {
    @Override
    public Optional<Map<Denomination, Integer>> calculateChange(int amount, Map<Denomination, Integer> availableCash) {
        Objects.requireNonNull(availableCash);
        if(amount<0){
            throw new IllegalArgumentException(
                    "Change amount cannot be negative"
            );

        }
        if(amount == 0){
            return Optional.of(Map.of());
        }
        return Optional.empty();
    }
}
