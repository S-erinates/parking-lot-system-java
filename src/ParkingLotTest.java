import java.time.LocalDateTime;

public class ParkingLotTest {
    public static void main(String[] args) {
        testParkingAndFee();
        testQueueAndPromotion();
        testDuplicatePlate();
        System.out.println("ALL TESTS PASSED");
    }

    private static void testParkingAndFee() {
        ParkingLot lot = new ParkingLot(2, 3, 2);
        assert lot.enter(new Car("34ABC123")) == ParkingLot.EntryResult.PARKED;
        Ticket active = lot.findTicket("34ABC123");
        assert active != null && active.getSlot().getSlotId() == 3;
        Ticket done = lot.exit("34ABC123", active.getEntryTime().plusHours(3));
        assert done != null && done.getFee() == 40.0;
        assert lot.getTotalRevenue() == 40.0;
    }

    private static void testQueueAndPromotion() {
        ParkingLot lot = new ParkingLot(1, 0, 0);
        assert lot.enter(new Motorcycle("M1")) == ParkingLot.EntryResult.PARKED;
        assert lot.enter(new Motorcycle("M2")) == ParkingLot.EntryResult.QUEUED;
        Ticket t1 = lot.findTicket("M1");
        lot.exit("M1", t1.getEntryTime().plusHours(1));
        assert lot.findTicket("M2") != null;
        assert lot.getWaitingVehicles(VehicleType.MOTORCYCLE).isEmpty();
    }

    private static void testDuplicatePlate() {
        ParkingLot lot = new ParkingLot(1, 1, 1);
        assert lot.enter(new Truck("TRK1")) == ParkingLot.EntryResult.PARKED;
        assert lot.enter(new Truck("TRK1")) == ParkingLot.EntryResult.DUPLICATE;
    }
}
