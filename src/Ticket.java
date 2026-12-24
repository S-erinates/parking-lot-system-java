import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Created when a vehicle parks. Stores entry/exit time and calculates the fee.
 */
public class Ticket {
    /** The first hour of every stay is free. */
    public static final int FREE_HOURS = 1;
    private static int idCounter = 1;

    private final int ticketId;
    private final Vehicle vehicle;
    private final ParkingSlot slot;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private long parkedHours;
    private long billableHours;
    private double fee;

    public Ticket(Vehicle vehicle, ParkingSlot slot, LocalDateTime entryTime) {
        this.ticketId = idCounter++;
        this.vehicle = vehicle;
        this.slot = slot;
        this.entryTime = entryTime;
    }

    /**
     * Fee = (parked hours rounded up - free hours) * hourly rate of the vehicle.
     */
    public double calculateFee(LocalDateTime exitTime) {
        this.exitTime = exitTime;
        long minutes = Duration.between(entryTime, exitTime).toMinutes();
        this.parkedHours = Math.max(1, (long) Math.ceil(minutes / 60.0));
        this.billableHours = Math.max(0, parkedHours - FREE_HOURS);
        this.fee = billableHours * vehicle.getHourlyRate();
        return fee;
    }

    public int getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSlot getSlot() {
        return slot;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public long getParkedHours() {
        return parkedHours;
    }

    public long getBillableHours() {
        return billableHours;
    }

    public double getFee() {
        return fee;
    }

    @Override
    public String toString() {
        return "Ticket#" + ticketId + " " + vehicle
                + " | Slot " + slot.getSlotId()
                + " | Entry: " + entryTime.withNano(0)
                + (exitTime != null ? " | Exit: " + exitTime.withNano(0) + " | Fee: " + fee : "");
    }
}
