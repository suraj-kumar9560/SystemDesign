package systemDesign.Projects.ParkingLotManagementSystem.strategy.fee;

import systemDesign.Projects.ParkingLotManagementSystem.enums.VehicleSize;
import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingTicket;
import systemDesign.Projects.ParkingLotManagementSystem.strategy.utils.ParkingDurationUtil;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class VehicleBasedFeeStrategy implements FeeStrategy {

    private final Map<VehicleSize, BigDecimal> hourlyRates;

    public VehicleBasedFeeStrategy() {

        hourlyRates = new EnumMap<>(VehicleSize.class);

        hourlyRates.put(
                VehicleSize.SMALL,
                new BigDecimal("20")
        );

        hourlyRates.put(
                VehicleSize.MEDIUM,
                new BigDecimal("40")
        );

        hourlyRates.put(
                VehicleSize.LARGE,
                new BigDecimal("60")
        );
    }

    @Override
    public BigDecimal calculateFee(ParkingTicket ticket) {

        Objects.requireNonNull(ticket);

        VehicleSize size = ticket.getVehicle().getSize();

        BigDecimal rate = hourlyRates.get(size);

        long hours = ParkingDurationUtil
                .calculateBillableHours(
                        ticket.getParkingDuration()
                );

        return rate.multiply(BigDecimal.valueOf(hours));
    }
}