package systemDesign.Projects.SmartVendingMachine.model;

import systemDesign.Projects.SmartVendingMachine.enums.Denomination;

import java.util.Map;

public record PurchaseResult (
        String transactionId,
        Product product,
        int paidAmount,
        Map<Denomination, Integer> change
) {
    public PurchaseResult{
        change = Map.copyOf(change);
    }
}
