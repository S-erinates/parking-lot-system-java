import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Scanner;

/**
 * Console menu for the Parking Lot Management System.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ParkingLot lot = new ParkingLot(2, 3, 2);

    public static void main(String[] args) {
        printInfo();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> vehicleEntry();
                case 2 -> vehicleExit();
                case 3 -> lot.printStatus();
                case 4 -> lot.printAllSlots();
                case 5 -> showWaiting();
                case 6 -> showActiveTickets();
                case 7 -> showReport();
                case 8 -> runDemo();
                case 9 -> ParkingSimulationGUI.launch();
                case 10 -> printInfo();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye!");
    }

    static void printInfo() {
        System.out.println("\n===== LOT INFO AND RULES =====");
        System.out.println("Slot layout (same as the simulation window):");
        for (VehicleType type : VehicleType.values()) {
            int first = -1;
            int last = -1;
            int count = 0;
            for (ParkingSlot slot : lot.getAllSlots()) {
                if (slot.getType() == type) {
                    if (first == -1) {
                        first = slot.getSlotId();
                    }
                    last = slot.getSlotId();
                    count++;
                }
            }
            String slots = count == 1 ? "slot " + first : "slots " + first + "-" + last;
            System.out.println(String.format("  %-11s %d x %-10s rate: %.0f TL / hour",
                    type, count, "(" + slots + ")", rateOf(type)));
        }
        System.out.println("Rules:");
        System.out.println(" - A vehicle can only use slots of its own type.");
        System.out.println(" - When you enter a vehicle you can choose a slot number or 0 for automatic.");
        System.out.println(" - The first " + Ticket.FREE_HOURS + " hour is FREE. After that: (hours - "
                + Ticket.FREE_HOURS + ") x hourly rate.");
        System.out.println(" - If all slots of a type are full, the vehicle waits in the FIFO queue of its OWN type.");
        System.out.println(" - When a vehicle exits, the first vehicle of that type's queue parks automatically.");
        System.out.println(" - The same plate cannot enter twice.");
        System.out.println(" - Menu 9 opens the simulation, menu 8 runs a small console demo.");
    }

    private static double rateOf(VehicleType type) {
        return switch (type) {
            case MOTORCYCLE -> new Motorcycle("-").getHourlyRate();
            case CAR -> new Car("-").getHourlyRate();
            case TRUCK -> new Truck("-").getHourlyRate();
        };
    }

    private static void printMenu() {
        System.out.println("\n===== PARKING LOT MANAGEMENT SYSTEM =====");
        System.out.println("1) Vehicle entry");
        System.out.println("2) Vehicle exit");
        System.out.println("3) Lot status");
        System.out.println("4) Show all slots");
        System.out.println("5) Show waiting queue");
        System.out.println("6) Show active tickets");
        System.out.println("7) Revenue report");
        System.out.println("8) Run demo scenario");
        System.out.println("9) Open visual simulation window");
        System.out.println("10) Show lot info and rules");
        System.out.println("0) Exit");
    }

    private static void vehicleEntry() {
        String plate = readLine("Plate number: ").toUpperCase();
        if (plate.isEmpty()) {
            System.out.println("Plate cannot be empty.");
            return;
        }
        System.out.println("Type: 1) Motorcycle  2) Car  3) Truck");
        int type = readInt("Choose type: ");
        Vehicle vehicle = switch (type) {
            case 1 -> new Motorcycle(plate);
            case 2 -> new Car(plate);
            case 3 -> new Truck(plate);
            default -> {
                System.out.println("Invalid vehicle type.");
                yield null;
            }
        };
        if (vehicle == null) {
            return;
        }

        int slotId = readInt("Slot number (0 = automatic, 1-" + lot.getAllSlots().size() + "): ");
        if (slotId != 0) {
            ParkingSlot chosen = findSlot(slotId);
            if (chosen == null) {
                System.out.println("There is no slot " + slotId + ".");
                return;
            }
            if (chosen.getType() != vehicle.getType()) {
                System.out.println("NOT ALLOWED: slot " + slotId + " is a " + chosen.getType() + " slot.");
                return;
            }
            if (chosen.isOccupied()) {
                System.out.println("Slot " + slotId + " is already occupied by " + chosen.getParkedVehicle() + ".");
                List<Integer> free = freeSlotIds(vehicle.getType());
                System.out.println(free.isEmpty()
                        ? "No free " + vehicle.getType() + " slot. Enter 0 to join the queue."
                        : "Free " + vehicle.getType() + " slots: " + free);
                return;
            }
        }

        ParkingLot.EntryResult result = lot.enter(vehicle);
        if (result == ParkingLot.EntryResult.PARKED) {
            Ticket ticket = lot.findTicket(plate);
            if (slotId != 0 && ticket != null && ticket.getSlot().getSlotId() != slotId) {
                System.out.println("Slots are given in order (closest first): slot "
                        + ticket.getSlot().getSlotId() + " was used instead of slot " + slotId + ".");
            }
            System.out.println("Parked: " + ticket);
        } else if (result == ParkingLot.EntryResult.QUEUED) {
            System.out.println("Lot is full for " + vehicle.getType() + ". Added to FIFO waiting queue.");
        } else {
            System.out.println("This plate is already in the system.");
        }
    }

    private static ParkingSlot findSlot(int slotId) {
        for (ParkingSlot slot : lot.getAllSlots()) {
            if (slot.getSlotId() == slotId) {
                return slot;
            }
        }
        return null;
    }

    private static List<Integer> freeSlotIds(VehicleType type) {
        List<Integer> ids = new ArrayList<>();
        for (ParkingSlot slot : lot.getAllSlots()) {
            if (slot.getType() == type && !slot.isOccupied()) {
                ids.add(slot.getSlotId());
            }
        }
        return ids;
    }

    private static void vehicleExit() {
        String plate = readLine("Plate number: ").toUpperCase();
        Ticket active = lot.findTicket(plate);
        if (active == null) {
            System.out.println("No active ticket for this plate.");
            return;
        }
        int hours = readInt("Simulated parked hours (0 = use real time): ");
        LocalDateTime exitTime = hours > 0 ? active.getEntryTime().plusHours(hours) : LocalDateTime.now();
        Ticket done = lot.exit(plate, exitTime);
        System.out.println("Vehicle left. " + done);
    }

    private static void showWaiting() {
        boolean any = false;
        for (VehicleType type : VehicleType.values()) {
            List<Vehicle> queue = lot.getWaitingVehicles(type);
            if (queue.isEmpty()) {
                continue;
            }
            any = true;
            System.out.println(type + " queue (first in line first):");
            int position = 1;
            for (Vehicle v : queue) {
                System.out.println("  " + position++ + ") " + v);
            }
        }
        if (!any) {
            System.out.println("All waiting queues are empty.");
        }
    }

    private static void showActiveTickets() {
        Collection<Ticket> tickets = lot.getActiveTickets();
        if (tickets.isEmpty()) {
            System.out.println("No active tickets.");
            return;
        }
        for (Ticket t : tickets) {
            System.out.println(t);
        }
    }

    private static void showReport() {
        System.out.println("Completed tickets: " + lot.getHistory().size());
        for (Ticket t : lot.getHistory()) {
            System.out.println(t);
        }
        System.out.println("Total revenue: " + lot.getTotalRevenue());
    }

    private static void runDemo() {
        System.out.println("\n--- DEMO: lot with 1 motorcycle, 1 car, 1 truck slot ---");
        ParkingLot demo = new ParkingLot(1, 1, 1);
        System.out.println("Enter CAR1: " + demo.enter(new Car("CAR1")));
        System.out.println("Enter CAR2: " + demo.enter(new Car("CAR2")));
        System.out.println("Enter CAR3: " + demo.enter(new Car("CAR3")));
        System.out.println("Enter MOTO1: " + demo.enter(new Motorcycle("MOTO1")));
        System.out.println("Enter TRK1: " + demo.enter(new Truck("TRK1")));
        System.out.println("Enter CAR1 again: " + demo.enter(new Car("CAR1")));
        demo.printStatus();

        Ticket t = demo.findTicket("CAR1");
        System.out.println("\nCAR1 leaves after 3 hours...");
        System.out.println(demo.exit("CAR1", t.getEntryTime().plusHours(3)));
        demo.printStatus();
        demo.printAllSlots();
        System.out.println("Waiting now: " + demo.getWaitingVehicles());
        System.out.println("Revenue: " + demo.getTotalRevenue());
    }

    private static int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
