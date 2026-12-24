import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SimulationCanvas extends JPanel {
    private final ParkingSimulationGUI gui;
    private final Map<ParkingSlot, Rectangle> slotBounds = new LinkedHashMap<>();

    public SimulationCanvas(ParkingSimulationGUI gui) {
        this.gui = gui;
        setBackground(new Color(18, 25, 38));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                for (Map.Entry<ParkingSlot, Rectangle> entry : slotBounds.entrySet()) {
                    if (entry.getValue().contains(e.getPoint()) && entry.getKey().isOccupied()) {
                        gui.setExitPlateField(entry.getKey().getParkedVehicle().getPlateNumber());
                        break;
                    }
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        slotBounds.clear();
        List<ParkingSlot> slots = gui.getLot().getAllSlots();

        g2.setColor(new Color(240, 200, 75));
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("ENTRANCE -> FIFO QUEUES", 30, 35);

        int laneY = 65;
        for (VehicleType type : VehicleType.values()) {
            List<Vehicle> q = gui.getLot().getWaitingVehicles(type);
            g2.setColor(new Color(40, 52, 72));
            g2.fillRoundRect(30, laneY, getWidth() - 60, 36, 8, 8);
            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            StringBuilder sb = new StringBuilder(type + " QUEUE: ");
            for (Vehicle v : q) {
                sb.append("[").append(v.getPlateNumber()).append("] ");
            }
            g2.drawString(sb.toString(), 42, laneY + 23);
            laneY += 46;
        }

        int startX = 30;
        int startY = 235;
        int slotW = 110;
        int slotH = 85;
        int gap = 14;

        for (int i = 0; i < slots.size(); i++) {
            ParkingSlot slot = slots.get(i);
            int x = startX + i * (slotW + gap);
            Rectangle rect = new Rectangle(x, startY, slotW, slotH);
            slotBounds.put(slot, rect);

            g2.setColor(slot.isOccupied() ? new Color(145, 42, 42) : new Color(34, 46, 66));
            g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);

            g2.setColor(Color.WHITE);
            g2.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString("#" + slot.getSlotId() + " " + slot.getType().name().substring(0, 1), rect.x + 8, rect.y + 18);

            if (slot.isOccupied()) {
                g2.setColor(new Color(255, 225, 130));
                g2.drawString(slot.getParkedVehicle().getPlateNumber(), rect.x + 8, rect.y + 48);
            } else {
                g2.setColor(new Color(140, 160, 185));
                g2.drawString("FREE", rect.x + 8, rect.y + 48);
            }
        }

        g2.setColor(new Color(90, 215, 140));
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString("Tip: click an occupied slot to fill Exit plate.", 30, startY + slotH + 35);
    }
}
