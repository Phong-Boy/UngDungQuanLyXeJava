package parking_lot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class ParkingMapViewer extends JFrame implements ActionListener {

    private JPanel cardPanel;
    private CardLayout cardLayout;
    private JButton prevFloorButton;
    private JButton nextFloorButton;
    private JButton refreshButton;
    private JButton backButton;
    private JLabel currentFloorLabel;

    private List<Integer> floorNumbers;
    private int currentFloorIndex = 0;

    class ParkingSlotInfo {
        int slotId;
        int floorNumber;
        String areaCode;
        int slotNumber;

        public ParkingSlotInfo(int slotId, int floorNumber, String areaCode, int slotNumber) {
            this.slotId = slotId;
            this.floorNumber = floorNumber;
            this.areaCode = areaCode;
            this.slotNumber = slotNumber;
        }
    }

    class CarInfo {
        String licensePlate;
        Timestamp checkInTime;

        public CarInfo(String licensePlate, Timestamp checkInTime) {
            this.licensePlate = licensePlate;
            this.checkInTime = checkInTime;
        }
    }

    public ParkingMapViewer() {
        setTitle("Parking Lot Map Viewer");
        setBounds(400, 150, 1000, 700);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Parking Lot Map", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        
        JScrollPane mainScrollPane = new JScrollPane(cardPanel);
        mainScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        mainScrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(mainScrollPane, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setBackground(Color.WHITE);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        navPanel.setBackground(Color.WHITE);

        prevFloorButton = new JButton("< Prev");
        prevFloorButton.setBackground(Color.BLACK);
        prevFloorButton.setForeground(Color.WHITE);
        prevFloorButton.addActionListener(this);
        navPanel.add(prevFloorButton);

        currentFloorLabel = new JLabel("Floor 1");
        currentFloorLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        navPanel.add(currentFloorLabel);

        nextFloorButton = new JButton("Next >");
        nextFloorButton.setBackground(Color.BLACK);
        nextFloorButton.setForeground(Color.WHITE);
        nextFloorButton.addActionListener(this);
        navPanel.add(nextFloorButton);
        
        controlPanel.add(navPanel, BorderLayout.WEST);

        JPanel actionButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 5));
        actionButtonPanel.setBackground(Color.WHITE);

        refreshButton = new JButton("Refresh Map");
        refreshButton.setBackground(Color.BLACK);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(this);
        actionButtonPanel.add(refreshButton);

        backButton = new JButton("Back to Dashboard");
        backButton.setBackground(Color.BLACK);
        backButton.setForeground(Color.WHITE);
        backButton.addActionListener(this);
        actionButtonPanel.add(backButton);

        controlPanel.add(actionButtonPanel, BorderLayout.EAST);

        add(controlPanel, BorderLayout.SOUTH);

        loadParkingLayout();
        updateNavigationButtons();
        setVisible(true);
    }

    private void loadParkingLayout() {
        cardPanel.removeAll();
        floorNumbers = new ArrayList<>();

        Conn c = null;
        Connection con = null;
        Statement s = null;
        ResultSet rs = null;

        try {
            c = new Conn();
            con = c.getConnection();
            s = con.createStatement();

            String query = "SELECT slot_id, floor_number, area_code, slot_number FROM parking_slot ORDER BY floor_number, area_code, slot_number";
            rs = s.executeQuery(query);

            Map<Integer, Map<String, List<ParkingSlotInfo>>> floorData = new HashMap<>();
            Set<Integer> uniqueFloorNumbers = new TreeSet<>();

            while (rs.next()) {
                int floor = rs.getInt("floor_number");
                String area = rs.getString("area_code");
                int slotNum = rs.getInt("slot_number");
                int slotId = rs.getInt("slot_id");

                uniqueFloorNumbers.add(floor);
                floorData.putIfAbsent(floor, new HashMap<>());
                floorData.get(floor).putIfAbsent(area, new ArrayList<>());
                floorData.get(floor).get(area).add(new ParkingSlotInfo(slotId, floor, area, slotNum));
            }

            floorNumbers.addAll(uniqueFloorNumbers);
            Collections.sort(floorNumbers);

            Map<Integer, CarInfo> parkedCars = getParkedCarInfo(con);

            if (floorNumbers.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No parking slots defined in the database.", "Info", JOptionPane.INFORMATION_MESSAGE);
                JPanel emptyPanel = new JPanel();
                emptyPanel.add(new JLabel("No parking data available."));
                cardPanel.add(emptyPanel, "Empty");
                cardLayout.show(cardPanel, "Empty");
                currentFloorLabel.setText("No Floors");
                return;
            }

            for (Integer floorNum : floorNumbers) {
                JPanel floorPanel = createFloorPanel(floorNum, floorData.get(floorNum), parkedCars);
                cardPanel.add(floorPanel, "Floor " + floorNum);
            }

            currentFloorIndex = 0;
            showCurrentFloor();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading parking layout: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            JPanel errorPanel = new JPanel();
            errorPanel.add(new JLabel("Error loading data. See console for details."));
            cardPanel.add(errorPanel, "Error");
            cardLayout.show(cardPanel, "Error");
            currentFloorLabel.setText("Error");
        } finally {
            try {
                if (rs != null) rs.close();
                if (s != null) s.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private JPanel createFloorPanel(int floorNumber, Map<String, List<ParkingSlotInfo>> areas, Map<Integer, CarInfo> parkedCars) {
        JPanel floorPanel = new JPanel(new GridBagLayout());
        floorPanel.setBackground(Color.LIGHT_GRAY);
        floorPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0); 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.weightx = 1.0; 

        List<String> sortedAreas = new ArrayList<>(areas.keySet());
        Collections.sort(sortedAreas);

        int gridY = 0;
        for (String areaCode : sortedAreas) {
            JLabel areaLabel = new JLabel("Area " + areaCode + ":");
            areaLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
            gbc.gridx = 0;
            gbc.gridy = gridY;
            gbc.gridwidth = 1;
            floorPanel.add(areaLabel, gbc);
            gridY++;

            JPanel areaContentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
            areaContentPanel.setBackground(Color.LIGHT_GRAY);

            List<ParkingSlotInfo> slots = areas.get(areaCode);
            Collections.sort(slots, (s1, s2) -> Integer.compare(s1.slotNumber, s2.slotNumber));

            for (ParkingSlotInfo slot : slots) {
                JPanel slotPanel = new JPanel();
                slotPanel.setPreferredSize(new Dimension(80, 50));
                slotPanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
                slotPanel.setLayout(new BorderLayout());
                slotPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

                JLabel slotLabel = new JLabel(String.valueOf(slot.slotNumber), SwingConstants.CENTER);
                slotLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
                slotPanel.add(slotLabel, BorderLayout.CENTER);

                if (parkedCars.containsKey(slot.slotId)) {
                    slotPanel.setBackground(new Color(255, 102, 102));
                    slotLabel.setForeground(Color.WHITE);
                } else {
                    slotPanel.setBackground(new Color(153, 255, 153));
                }

                slotPanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (parkedCars.containsKey(slot.slotId)) {
                            CarInfo car = parkedCars.get(slot.slotId);
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String message = "License Plate: " + car.licensePlate + "\n" +
                                             "Check-in Time: " + sdf.format(car.checkInTime) + "\n" +
                                             "Parking Slot: Floor " + slot.floorNumber + ", Area " + slot.areaCode + ", Slot " + slot.slotNumber;
                            JOptionPane.showMessageDialog(ParkingMapViewer.this, message, "Car Details", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(ParkingMapViewer.this, "This slot is empty.", "Slot Status", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                });
                areaContentPanel.add(slotPanel);
            }
            
            gbc.gridx = 0;
            gbc.gridy = gridY;
            gbc.gridwidth = GridBagConstraints.REMAINDER;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            floorPanel.add(areaContentPanel, gbc);
            gridY++;
        }
        
        gbc.gridx = 0;
        gbc.gridy = gridY;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weighty = 1.0; 
        gbc.fill = GridBagConstraints.BOTH;
        floorPanel.add(new JPanel(), gbc); 

        return floorPanel;
    }

    private Map<Integer, CarInfo> getParkedCarInfo(Connection con) throws SQLException {
        Map<Integer, CarInfo> parkedCars = new HashMap<>();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String query = "SELECT pt.slot_id, c.license_plate_number, pt.check_in_time " +
                           "FROM parking_transaction pt " +
                           "JOIN car c ON pt.car_id = c.car_id " +
                           "WHERE pt.check_out_time IS NULL";
            ps = con.prepareStatement(query);
            rs = ps.executeQuery();
            while (rs.next()) {
                int slotId = rs.getInt("slot_id");
                String licensePlate = rs.getString("license_plate_number");
                Timestamp checkInTime = rs.getTimestamp("check_in_time");
                parkedCars.put(slotId, new CarInfo(licensePlate, checkInTime));
            }
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
        }
        return parkedCars;
    }

    private void showCurrentFloor() {
        if (!floorNumbers.isEmpty()) {
            int floorToShow = floorNumbers.get(currentFloorIndex);
            cardLayout.show(cardPanel, "Floor " + floorToShow);
            currentFloorLabel.setText("Floor " + floorToShow);
            updateNavigationButtons();
        }
    }

    private void updateNavigationButtons() {
        prevFloorButton.setEnabled(currentFloorIndex > 0);
        nextFloorButton.setEnabled(currentFloorIndex < floorNumbers.size() - 1);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == prevFloorButton) {
            if (currentFloorIndex > 0) {
                currentFloorIndex--;
                showCurrentFloor();
            }
        } else if (e.getSource() == nextFloorButton) {
            if (currentFloorIndex < floorNumbers.size() - 1) {
                currentFloorIndex++;
                showCurrentFloor();
            }
        } else if (e.getSource() == refreshButton) {
            loadParkingLayout();
            updateNavigationButtons();
            JOptionPane.showMessageDialog(this, "Map refreshed!", "Refresh", JOptionPane.INFORMATION_MESSAGE);
        } else if (e.getSource() == backButton) {
            this.dispose();
        }
    }

    public static void main(String[] args) {
        new ParkingMapViewer();
    }
}