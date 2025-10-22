package parking_lot;

import java.awt.*;
import javax.swing.*;
import java.sql.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.concurrent.TimeUnit;

public class CheckOutCar extends JFrame implements ActionListener {

    Choice currentParkedCarChoice;
    JLabel licensePlateLabel, checkInTimeLabel, parkingSlotLabel, totalCostLabel;
    JButton checkOutButton, backButton;

    private int currentTransactionId = -1;
    private int currentCarId = -1;
    private int currentSlotId = -1;
    private Timestamp currentCheckInTime = null;

    private final double HOURLY_RATE = 10000;
    private final double DAILY_RATE = 80000;
    private final double MEMBER_MONTHLY_RATE = 3000000;
    private final double GUEST_MONTHLY_RATE = 3500000;

    private final long MONTH_THRESHOLD_DAYS = 28;
    private final long ONE_DAY_IN_MINUTES = TimeUnit.DAYS.toMinutes(1);
    private final long ONE_HOUR_IN_MINUTES = TimeUnit.HOURS.toMinutes(1);


    public CheckOutCar() {
        setBounds(500, 200, 550, 420);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel l1 = new JLabel("CAR CHECK-OUT");
        l1.setFont(new Font("Tahoma", Font.PLAIN, 20));
        l1.setBounds(180, 25, 200, 30);
        add(l1);

        int labelX = 80;
        int valueX = 230;
        int startY = 80;
        int spacingY = 40;

        JLabel selectCarLabel = new JLabel("Select Parked Car:");
        selectCarLabel.setBounds(labelX, startY, 150, 30);
        add(selectCarLabel);
        currentParkedCarChoice = new Choice();
        currentParkedCarChoice.setBounds(valueX, startY, 250, 30);
        add(currentParkedCarChoice);

        checkOutButton = new JButton("Check-Out");
        checkOutButton.setBackground(Color.BLACK);
        checkOutButton.setForeground(Color.WHITE);
        checkOutButton.addActionListener(this);
        add(checkOutButton);

        populateParkedCars();

        currentParkedCarChoice.addItemListener(e -> loadCarDetailsForCheckOut(currentParkedCarChoice.getSelectedItem()));

        JLabel lpLabel = new JLabel("License Plate:");
        lpLabel.setBounds(labelX, startY + spacingY, 120, 30);
        add(lpLabel);
        licensePlateLabel = new JLabel("");
        licensePlateLabel.setBounds(valueX, startY + spacingY, 200, 30);
        add(licensePlateLabel);

        JLabel citLabel = new JLabel("Check-in Time:");
        citLabel.setBounds(labelX, startY + 2 * spacingY, 120, 30);
        add(citLabel);
        checkInTimeLabel = new JLabel("");
        checkInTimeLabel.setBounds(valueX, startY + 2 * spacingY, 200, 30);
        add(checkInTimeLabel);

        JLabel psLabel = new JLabel("Parking Slot:");
        psLabel.setBounds(labelX, startY + 3 * spacingY, 120, 30);
        add(psLabel);
        parkingSlotLabel = new JLabel("");
        parkingSlotLabel.setBounds(valueX, startY + 3 * spacingY, 200, 30);
        add(parkingSlotLabel);

        JLabel tcLabel = new JLabel("Total Cost:");
        tcLabel.setBounds(labelX, startY + 4 * spacingY, 120, 30);
        add(tcLabel);
        totalCostLabel = new JLabel("0 VND");
        totalCostLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        totalCostLabel.setForeground(Color.RED);
        totalCostLabel.setBounds(valueX, startY + 4 * spacingY, 200, 30);
        add(totalCostLabel);

        int buttonY = startY + 5 * spacingY + 30;
        int buttonWidth = 120;
        int buttonHeight = 30;
        int buttonSpacing = 40;
        int totalButtonsWidth = (2 * buttonWidth) + buttonSpacing;
        int buttonStartX = (this.getWidth() - totalButtonsWidth) / 2;

        checkOutButton.setBounds(buttonStartX, buttonY, buttonWidth, buttonHeight);

        backButton = new JButton("Back");
        backButton.setBackground(Color.BLACK);
        backButton.setForeground(Color.WHITE);
        backButton.setBounds(buttonStartX + buttonWidth + buttonSpacing, buttonY, buttonWidth, buttonHeight);
        backButton.addActionListener(this);
        add(backButton);

        setVisible(true);
        if (currentParkedCarChoice.getItemCount() > 0) {
            loadCarDetailsForCheckOut(currentParkedCarChoice.getItem(0));
        }
    }

    private void populateParkedCars() {
        currentParkedCarChoice.removeAll();
        Conn c = null;
        Connection con = null;
        Statement s = null;
        ResultSet rs = null;
        try {
            c = new Conn();
            con = c.getConnection();
            s = con.createStatement();
            String query = "SELECT pt.transaction_id, car.license_plate_number, car.car_id, ps.slot_id, pt.check_in_time, ps.floor_number, ps.area_code, ps.slot_number " +
                           "FROM parking_transaction pt " +
                           "JOIN car ON pt.car_id = car.car_id " +
                           "JOIN parking_slot ps ON pt.slot_id = ps.slot_id " +
                           "WHERE pt.check_out_time IS NULL " +
                           "ORDER BY car.license_plate_number";
            rs = s.executeQuery(query);
            while (rs.next()) {
                String slotDisplay = rs.getInt("floor_number") + "-" +
                                     rs.getString("area_code") + "-" +
                                     rs.getInt("slot_number");
                currentParkedCarChoice.add(rs.getString("license_plate_number") + " (Slot: " + slotDisplay + ")");
            }
            if (currentParkedCarChoice.getItemCount() == 0) {
                JOptionPane.showMessageDialog(null, "No cars currently parked.", "Info", JOptionPane.INFORMATION_MESSAGE);
                checkOutButton.setEnabled(false);
            } else {
                checkOutButton.setEnabled(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading parked cars: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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

    private void loadCarDetailsForCheckOut(String selectedItem) {
        if (selectedItem == null || selectedItem.isEmpty()) {
            clearDetails();
            return;
        }

        String licensePlate = selectedItem.split(" ")[0].trim();

        Conn c = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            c = new Conn();
            con = c.getConnection();
            String query = "SELECT pt.transaction_id, car.car_id, ps.slot_id, pt.check_in_time, ps.floor_number, ps.area_code, ps.slot_number, car.customer_id " +
                           "FROM parking_transaction pt " +
                           "JOIN car ON pt.car_id = car.car_id " +
                           "JOIN parking_slot ps ON pt.slot_id = ps.slot_id " +
                           "WHERE car.license_plate_number = ? AND pt.check_out_time IS NULL";
            ps = con.prepareStatement(query);
            ps.setString(1, licensePlate);
            rs = ps.executeQuery();

            if (rs.next()) {
                currentTransactionId = rs.getInt("transaction_id");
                currentCarId = rs.getInt("car_id");
                currentSlotId = rs.getInt("slot_id");
                currentCheckInTime = rs.getTimestamp("check_in_time");
                Integer customerIdForCar = (Integer) rs.getObject("customer_id");

                licensePlateLabel.setText(licensePlate);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                checkInTimeLabel.setText(sdf.format(currentCheckInTime));

                String slotDisplay = rs.getInt("floor_number") + "-" +
                                     rs.getString("area_code") + "-" +
                                     rs.getInt("slot_number");
                parkingSlotLabel.setText(slotDisplay);

                calculateAndDisplayCost(currentCheckInTime, customerIdForCar != null);
            } else {
                clearDetails();
                JOptionPane.showMessageDialog(null, "Details not found for selected car.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading parked car details: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void clearDetails() {
        currentTransactionId = -1;
        currentCarId = -1;
        currentSlotId = -1;
        currentCheckInTime = null;
        licensePlateLabel.setText("");
        checkInTimeLabel.setText("");
        parkingSlotLabel.setText("");
        totalCostLabel.setText("0 VND");
    }

    private void calculateAndDisplayCost(Timestamp checkInTime, boolean isMember) {
        if (checkInTime == null) {
            totalCostLabel.setText("0 VND");
            return;
        }

        long checkInMillis = checkInTime.getTime();
        long currentMillis = System.currentTimeMillis();
        long durationMillis = currentMillis - checkInMillis;

        long totalDurationMinutes = TimeUnit.MILLISECONDS.toMinutes(durationMillis);
        long totalDurationDays = TimeUnit.MILLISECONDS.toDays(durationMillis);

        double calculatedCost = 0.0;

        if (totalDurationDays >= MONTH_THRESHOLD_DAYS) {
            if (isMember) {
                calculatedCost = MEMBER_MONTHLY_RATE;
            } else {
                calculatedCost = GUEST_MONTHLY_RATE;
            }
        } else {
            long days = totalDurationMinutes / ONE_DAY_IN_MINUTES;
            long remainingMinutes = totalDurationMinutes % ONE_DAY_IN_MINUTES;

            calculatedCost = days * DAILY_RATE;

            if (remainingMinutes > 0) {
                calculatedCost += Math.ceil((double) remainingMinutes / ONE_HOUR_IN_MINUTES) * HOURLY_RATE;
            }
        }

        totalCostLabel.setText(String.format("%,.0f VND", calculatedCost));
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == checkOutButton) {
            if (currentTransactionId == -1) {
                JOptionPane.showMessageDialog(null, "No car selected for check-out.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double finalCost = Double.parseDouble(totalCostLabel.getText().replace(" VND", "").replace(",", ""));

            int confirm = JOptionPane.showConfirmDialog(null, "Confirm check-out and pay " + String.format("%,.0f VND", finalCost) + "?", "Confirm Payment", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                Conn c = null;
                Connection con = null;
                PreparedStatement psUpdateTransaction = null;
                PreparedStatement psUpdateSlot = null;

                try {
                    c = new Conn();
                    con = c.getConnection();
                    con.setAutoCommit(false);

                    String updateTransactionSql = "UPDATE parking_transaction SET check_out_time = ?, total_cost = ? WHERE transaction_id = ?";
                    psUpdateTransaction = con.prepareStatement(updateTransactionSql);
                    psUpdateTransaction.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
                    psUpdateTransaction.setDouble(2, finalCost); 
                    psUpdateTransaction.setInt(3, currentTransactionId);
                    psUpdateTransaction.executeUpdate();

                    String updateSlotSql = "UPDATE parking_slot SET is_occupied = 0 WHERE slot_id = ?";
                    psUpdateSlot = con.prepareStatement(updateSlotSql);
                    psUpdateSlot.setInt(1, currentSlotId);
                    psUpdateSlot.executeUpdate();
                    
                    con.commit();

                    JOptionPane.showMessageDialog(null, "Car successfully checked-out! Total cost: " + String.format("%,.0f VND", finalCost));
                    this.setVisible(false);
                    
                } catch (Exception e) {
                    try {
                        if (con != null) {
                            con.rollback();
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Error during car check-out: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    try {
                        if (psUpdateTransaction != null) psUpdateTransaction.close();
                        if (psUpdateSlot != null) psUpdateSlot.close();
                        if (con != null) con.setAutoCommit(true);
                        if (con != null) con.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
        } else if (ae.getSource() == backButton) {
            this.setVisible(false);
        }
    }

    private String formatDuration(long totalMinutes) {
        if (totalMinutes < 0) return "N/A";
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        if (hours > 0) {
            return String.format("%d hours %d minutes", hours, minutes);
        } else {
            return String.format("%d minutes", minutes);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CheckOutCar());
    }
}