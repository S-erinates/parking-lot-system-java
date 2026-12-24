/** A truck (INHERITANCE: extends Vehicle). */
public class Truck extends Vehicle {
    public Truck(String plateNumber) {
        super(plateNumber);
    }

    @Override
    public double getHourlyRate() {
        return 40.0;
    }

    @Override
    public VehicleType getType() {
        return VehicleType.TRUCK;
    }
}
