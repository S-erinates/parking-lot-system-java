/**
 * Abstract base class for all vehicles (ABSTRACTION).
 * Subclasses decide their own hourly rate and type (POLYMORPHISM).
 */
public abstract class Vehicle {
    private final String plateNumber; // ENCAPSULATION: private, read-only

    protected Vehicle(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    /** Price per hour; every subclass defines its own value. */
    public abstract double getHourlyRate();

    public abstract VehicleType getType();

    @Override
    public String toString() {
        return getType() + " [" + plateNumber + "]";
    }
}
