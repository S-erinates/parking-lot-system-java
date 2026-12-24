import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

/**
 * Main manager of the system (COMPOSITION: it owns slots, tickets and the waiting queues).
 */
public class ParkingLot {
    public enum EntryResult { PARKED, QUEUED, DUPLICATE }

    private final List<ParkingSlot> allSlots = new ArrayList<>();
    private final Map<VehicleType, PriorityQueue<ParkingSlot>> freeSlots = new EnumMap<>(VehicleType.class);
    private final Map<VehicleType, Integer> totalSlots = new EnumMap<>(VehicleType.class);
    private final Map<String, Ticket> activeTickets = new HashMap<>();
    private final Map<VehicleType, Queue<Vehicle>> waitingQueues = new EnumMap<>(VehicleType.class);
    private final Set<String> waitingPlates = new HashSet<>();
    private final List<Ticket> history = new ArrayList<>();
    private double totalRevenue = 0;

    public ParkingLot(int motorcycleSlots, int carSlots, int truckSlots) {
        for (VehicleType type : VehicleType.values()) {
            freeSlots.put(type, new PriorityQueue<>());
            waitingQueues.put(type, new LinkedList<>());
        }
        int id = 1;
        id = createSlots(VehicleType.MOTORCYCLE, motorcycleSlots, id);
        id = createSlots(VehicleType.CAR, carSlots, id);
        createSlots(VehicleType.TRUCK, truckSlots, id);
    }

    private int createSlots(VehicleType type, int count, int startId) {
        for (int i = 0; i < count; i++) {
            ParkingSlot slot = new ParkingSlot(startId++, type);
            allSlots.add(slot);
            freeSlots.get(type).add(slot);
        }
        totalSlots.put(type, count);
        return startId;
    }

    public EntryResult enter(Vehicle vehicle) {
        String plate = vehicle.getPlateNumber();
        if (activeTickets.containsKey(plate) || waitingPlates.contains(plate)) {
            return EntryResult.DUPLICATE;
        }
        PriorityQueue<ParkingSlot> free = freeSlots.get(vehicle.getType());
        if (!free.isEmpty()) {
            park(vehicle, free.poll(), LocalDateTime.now());
            return EntryResult.PARKED;
        }
        waitingQueues.get(vehicle.getType()).add(vehicle);
        waitingPlates.add(plate);
        return EntryResult.QUEUED;
    }

    private Ticket park(Vehicle vehicle, ParkingSlot slot, LocalDateTime time) {
        slot.park(vehicle);
        Ticket ticket = new Ticket(vehicle, slot, time);
        activeTickets.put(vehicle.getPlateNumber(), ticket);
        return ticket;
    }

    public Ticket exit(String plate, LocalDateTime exitTime) {
        Ticket ticket = activeTickets.remove(plate);
        if (ticket == null) {
            return null;
        }
        double fee = ticket.calculateFee(exitTime);
        totalRevenue += fee;
        history.add(ticket);

        ParkingSlot slot = ticket.getSlot();
        slot.removeVehicle();
        freeSlots.get(slot.getType()).add(slot);

        promoteWaitingVehicle(slot.getType());
        return ticket;
    }

    private void promoteWaitingVehicle(VehicleType freedType) {
        Vehicle next = waitingQueues.get(freedType).poll();
        if (next == null) {
            return;
        }
        waitingPlates.remove(next.getPlateNumber());
        ParkingSlot slot = freeSlots.get(freedType).poll();
        Ticket t = park(next, slot, LocalDateTime.now());
        System.out.println(">> Waiting vehicle " + next + " was parked automatically in slot "
                + slot.getSlotId() + " (Ticket #" + t.getTicketId() + ")");
    }

    public Ticket findTicket(String plate) {
        return activeTickets.get(plate);
    }

    public Collection<Ticket> getActiveTickets() {
        return activeTickets.values();
    }

    public List<Vehicle> getWaitingVehicles() {
        List<Vehicle> all = new ArrayList<>();
        for (VehicleType type : VehicleType.values()) {
            all.addAll(waitingQueues.get(type));
        }
        return all;
    }

    public List<Vehicle> getWaitingVehicles(VehicleType type) {
        return new ArrayList<>(waitingQueues.get(type));
    }

    public List<Ticket> getHistory() {
        return history;
    }

    public List<ParkingSlot> getAllSlots() {
        return allSlots;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public void printStatus() {
        System.out.println("---- Parking Lot Status ----");
        for (VehicleType type : VehicleType.values()) {
            int total = totalSlots.get(type);
            int free = freeSlots.get(type).size();
            System.out.println(type + " slots: " + (total - free) + "/" + total + " occupied, "
                    + waitingQueues.get(type).size() + " waiting");
        }
    }

    public void printAllSlots() {
        System.out.println("---- All Slots ----");
        for (ParkingSlot slot : allSlots) {
            System.out.println(slot);
        }
    }
}
