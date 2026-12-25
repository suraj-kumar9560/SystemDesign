package systemDesign.Projects.ParkingLotManagementSystem.strategy.utils;

import java.time.Duration;
import java.util.Objects;

public class ParkingDurationUtil {
    private ParkingDurationUtil(){

    }
    public static long calculateBillableHours(Duration duration){
        Objects.requireNonNull(duration);
        if(duration.isNegative()){
            throw new IllegalStateException("Parking duration cannot be negatvie");
        }
        long hours = duration.toHours();
        if(!duration.minusHours(hours).isZero()){
            hours++;
        }
        return Math.max(1,hours);
    }
}
