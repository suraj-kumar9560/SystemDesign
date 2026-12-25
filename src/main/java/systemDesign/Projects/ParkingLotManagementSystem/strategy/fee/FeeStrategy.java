package systemDesign.Projects.ParkingLotManagementSystem.strategy.fee;

import systemDesign.Projects.ParkingLotManagementSystem.model.ParkingTicket;

import java.math.BigDecimal;

public interface FeeStrategy {
    BigDecimal calculateFee(ParkingTicket ticket);

}
