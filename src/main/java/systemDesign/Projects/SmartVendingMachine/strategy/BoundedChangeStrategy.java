package systemDesign.Projects.SmartVendingMachine.strategy;

import systemDesign.Projects.SmartVendingMachine.enums.Denomination;

import java.util.*;

public class BoundedChangeStrategy implements ChangeStrategy{

    @Override
    public Optional<Map<Denomination, Integer>> calculateChange(int amount, Map<Denomination, Integer> availableCash) {

        Objects.requireNonNull(availableCash);
        if(amount < 0){
            throw new IllegalArgumentException("Change amount cannot be negative");
        }
        availableCash.forEach((denomination, count)->{
            Objects.requireNonNull(denomination);
            Objects.requireNonNull(count);
            if(count<0){
                throw new IllegalArgumentException(
                        "Cash quantity cannot be negative"
                );
            }
        });
        Denomination[] denominations = Denomination.values();
        Arrays.sort(denominations, Comparator.comparingInt(Denomination::getValue).reversed());

        Map<Denomination, Integer> result = new EnumMap<>(Denomination.class);
        boolean found = findCombination(
                amount,
                0,
                denominations,
                availableCash,
                result
        );
        return found
                ?
                Optional.of(Map.copyOf(result)):Optional.empty();
    }
    private boolean findCombination(int remaining , int index, Denomination[] denominations, Map<Denomination, Integer> availableCash, Map<Denomination, Integer> result){
        // Base case: exact change found
        if(remaining == 0){
            return true;
        }
        // No denomination remaining
        if(index == denominations.length){
            return false;
        }
        Denomination denomination = denominations[index];
        int value = denomination.getValue();
        int available = availableCash.getOrDefault(denomination, 0);
        int maxCount = Math.min(
                available,
                remaining / value
        );

        for(int count = maxCount; count >=0; count--){
            // Choose
            if(count > 0){
                result.put(denomination,count);
            } else {
                result.remove(denomination);
            }
            // Explore
            if(findCombination(
                    remaining - count * value,
                    index+1,
                    denominations,
                    availableCash,
                    result
            )){
                return true;
            }

        }
        // Backtrack
        result.remove(denomination);
        return false;

    }
}
