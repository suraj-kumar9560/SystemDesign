package systemDesign.Projects.ParkingLotManagementSystem.strategy.fee;

import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingTicket;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.utils.ParkingDurationUtil;

import java.math.BigDecimal;
import java.util.Objects;

public class FlatRateFeeStrategy implements FeeStrategy {

    private final BigDecimal ratePerHour;

    public FlatRateFeeStrategy(BigDecimal ratePerHour) {

        Objects.requireNonNull(ratePerHour);

        if (ratePerHour.signum() < 0) {
            throw new IllegalArgumentException(
                    "Hourly rate cannot be negative"
            );
        }

        this.ratePerHour = ratePerHour;
    }

    @Override
    public BigDecimal calculateFee(ParkingTicket ticket) {

        Objects.requireNonNull(ticket);

        long hours = ParkingDurationUtil
                .calculateBillableHours(
                        ticket.getParkingDuration()
                );

        return ratePerHour.multiply(
                BigDecimal.valueOf(hours)
        );
    }
}
