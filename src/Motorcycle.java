/** A motorcycle (INHERITANCE: extends Vehicle). */
public class Motorcycle extends Vehicle {
    public Motorcycle(String plateNumber) {
        super(plateNumber);
    }

    @Override
    public double getHourlyRate() {
        return 10.0;
    }

    @Override
    public VehicleType getType() {
        return VehicleType.MOTORCYCLE;
    }
}
