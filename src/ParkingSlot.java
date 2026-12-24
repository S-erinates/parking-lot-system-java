/**
 * One parking slot. Comparable by slot id so that a PriorityQueue (min-heap)
 * always returns the free slot with the smallest id (the closest one).
 */
public class ParkingSlot implements Comparable<ParkingSlot> {
    private final int slotId;
    private final VehicleType type;
    private Vehicle parkedVehicle; // null means the slot is free

    public ParkingSlot(int slotId, VehicleType type) {
        this.slotId = slotId;
        this.type = type;
    }

    public int getSlotId() {
        return slotId;
    }

    public VehicleType getType() {
        return type;
    }

    public boolean isOccupied() {
        return parkedVehicle != null;
    }

    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }

    public void park(Vehicle vehicle) {
        this.parkedVehicle = vehicle;
    }

    public void removeVehicle() {
        this.parkedVehicle = null;
    }

    @Override
    public int compareTo(ParkingSlot other) {
        return Integer.compare(this.slotId, other.slotId);
    }

    @Override
    public String toString() {
        String state = isOccupied() ? "occupied by " + parkedVehicle : "free";
        return "Slot " + slotId + " (" + type + "): " + state;
    }
}
