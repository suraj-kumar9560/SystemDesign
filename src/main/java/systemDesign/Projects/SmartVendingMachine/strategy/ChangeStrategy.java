package systemDesign.Projects.SmartVendingMachine.strategy;

import systemDesign.Projects.SmartVendingMachine.enums.Denomination;

import java.util.Map;
import java.util.Optional;

public interface ChangeStrategy {
    Optional<Map<Denomination, Integer>> calculateChange( int amount, Map<Denomination, Integer> availableCash);

}
