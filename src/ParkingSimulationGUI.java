import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;

public class ParkingSimulationGUI extends JFrame {
    private ParkingLot lot;
    private final SimulationCanvas canvas;
    private final JLabel statsLabel;
    private final JTextArea logArea;
    private final JTextField plateField;
    private final JComboBox<VehicleType> typeCombo;
    private final JTextField exitPlateField;
    private final JSpinner hoursSpinner;

    public ParkingSimulationGUI() {
        super("Parking Lot Simulation");
        this.lot = new ParkingLot(2, 3, 2);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        statsLabel = new JLabel();
        statsLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        add(statsLabel, BorderLayout.NORTH);

        canvas = new SimulationCanvas(this);
        add(canvas, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout(6, 6));
        rightPanel.setPreferredSize(new Dimension(280, 0));

        JTextArea priceArea = new JTextArea(
                "Price list\n"
                + "Motorcycle    10 TL / hour\n"
                + "Car           20 TL / hour\n"
                + "Truck         40 TL / hour\n"
                + "First 1 hour is FREE\n"
                + "Fee = (hours - 1) x hourly rate"
        );
        priceArea.setEditable(false);
        priceArea.setBorder(BorderFactory.createTitledBorder("Pricing"));
        rightPanel.add(priceArea, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        rightPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        plateField = new JTextField(8);
        typeCombo = new JComboBox<>(VehicleType.values());
        JButton enterBtn = new JButton("Enter lot");

        exitPlateField = new JTextField(8);
        hoursSpinner = new JSpinner(new SpinnerNumberModel(3, 0, 240, 1));
        JButton exitBtn = new JButton("Vehicle exit");
        JButton demoBtn = new JButton("Auto Demo");
        JButton resetBtn = new JButton("Reset");

        bottomPanel.add(new JLabel("Plate:"));
        bottomPanel.add(plateField);
        bottomPanel.add(typeCombo);
        bottomPanel.add(enterBtn);
        bottomPanel.add(new JSeparator(SwingConstants.VERTICAL));
        bottomPanel.add(new JLabel("Exit plate:"));
        bottomPanel.add(exitPlateField);
        bottomPanel.add(new JLabel("Parked hours (0 = real time):"));
        bottomPanel.add(hoursSpinner);
        bottomPanel.add(exitBtn);
        bottomPanel.add(demoBtn);
        bottomPanel.add(resetBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        enterBtn.addActionListener(e -> handleEnter());
        exitBtn.addActionListener(e -> handleExit());
        demoBtn.addActionListener(e -> handleAutoDemo());
        resetBtn.addActionListener(e -> handleReset());

        appendLog("New empty lot: 2 motorcycle, 3 car, 2 truck slots.\nEvery vehicle type has its own FIFO queue.");
        refresh();

        setSize(1120, 660);
        setLocationRelativeTo(null);
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> new ParkingSimulationGUI().setVisible(true));
    }

    public ParkingLot getLot() {
        return lot;
    }

    public void setExitPlateField(String plate) {
        exitPlateField.setText(plate);
    }

    private void handleEnter() {
        String plate = plateField.getText().trim().toUpperCase();
        if (plate.isEmpty()) {
            appendLog("Enter a plate number first.");
            return;
        }
        VehicleType type = (VehicleType) typeCombo.getSelectedItem();
        Vehicle v = switch (type) {
            case MOTORCYCLE -> new Motorcycle(plate);
            case CAR -> new Car(plate);
            case TRUCK -> new Truck(plate);
        };
        ParkingLot.EntryResult result = lot.enter(v);
        if (result == ParkingLot.EntryResult.PARKED) {
            Ticket t = lot.findTicket(plate);
            appendLog("PARKED " + v + " -> slot " + t.getSlot().getSlotId());
            plateField.setText("");
        } else if (result == ParkingLot.EntryResult.QUEUED) {
            appendLog("QUEUED " + v + " (FIFO waiting queue)");
            plateField.setText("");
        } else {
            appendLog("DUPLICATE plate: " + plate);
        }
        refresh();
    }

    private void handleExit() {
        String plate = exitPlateField.getText().trim().toUpperCase();
        Ticket active = lot.findTicket(plate);
        if (active == null) {
            appendLog("No active ticket for " + plate);
            return;
        }
        int hours = (Integer) hoursSpinner.getValue();
        LocalDateTime exitTime = hours > 0 ? active.getEntryTime().plusHours(hours) : LocalDateTime.now();
        Ticket done = lot.exit(plate, exitTime);
        appendLog("EXIT " + done);
        exitPlateField.setText("");
        refresh();
    }

    private void handleAutoDemo() {
        handleReset();
        lot.enter(new Motorcycle("MOTO-1"));
        lot.enter(new Car("CAR-1"));
        lot.enter(new Truck("TRK-1"));
        appendLog("Auto Demo: added MOTO-1, CAR-1, TRK-1.");
        refresh();
    }

    private void handleReset() {
        this.lot = new ParkingLot(2, 3, 2);
        logArea.setText("");
        appendLog("Reset: new empty lot (2M, 3C, 2T).");
        refresh();
    }

    private void appendLog(String msg) {
        logArea.append(msg + "\n");
    }

    private void refresh() {
        long occupied = lot.getAllSlots().stream().filter(ParkingSlot::isOccupied).count();
        int mQ = lot.getWaitingVehicles(VehicleType.MOTORCYCLE).size();
        int cQ = lot.getWaitingVehicles(VehicleType.CAR).size();
        int tQ = lot.getWaitingVehicles(VehicleType.TRUCK).size();
        statsLabel.setText(String.format(
                "Occupied: %d/%d   Queues M:%d C:%d T:%d   Revenue: %.0f TL",
                occupied, lot.getAllSlots().size(), mQ, cQ, tQ, lot.getTotalRevenue()
        ));
        canvas.repaint();
    }
}
