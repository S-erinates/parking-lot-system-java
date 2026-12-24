/** A normal car (INHERITANCE: extends Vehicle). */
public class Car extends Vehicle {
    public Car(String plateNumber) {
        super(plateNumber);
    }

    @Override
    public double getHourlyRate() {
        return 20.0;
    }

    @Override
    public VehicleType getType() {
        return VehicleType.CAR;
    }
}
