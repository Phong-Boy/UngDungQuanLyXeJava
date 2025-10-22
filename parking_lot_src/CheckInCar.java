package parking_lot;

import java.awt.*;
import javax.swing.*;
import java.sql.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Date;
import java.text.SimpleDateFormat;

public class CheckInCar extends JFrame implements ActionListener {

    Choice licensePlateChoice;
    JComboBox<String> parkingSlotComboBox;
    JButton checkInButton, backButton;

    public CheckInCar() {
        setBounds(500, 200, 600, 400);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel l1 = new JLabel("CAR CHECK-IN");
        l1.setFont(new Font("Tahoma", Font.PLAIN, 20));
        l1.setBounds(220, 30, 200, 30);
        add(l1);

        JLabel carLabel = new JLabel("Select Car:");
        carLabel.setBounds(60, 100, 120, 30);
        add(carLabel);
        licensePlateChoice = new Choice();
        licensePlateChoice.setBounds(200, 100, 200, 30);
        add(licensePlateChoice);
        populateCars();

        JLabel slotLabel = new JLabel("Select Parking Slot:");
        slotLabel.setBounds(60, 150, 150, 30);
        add(slotLabel);
        parkingSlotComboBox = new JComboBox<>();
        parkingSlotComboBox.setBounds(200, 150, 200, 30);
        add(parkingSlotComboBox);

        checkInButton = new JButton("Check-In");
        checkInButton.setBackground(Color.BLACK);
        checkInButton.setForeground(Color.WHITE);
        checkInButton.setBounds(150, 250, 120, 30); 
        checkInButton.addActionListener(this);
        add(checkInButton);

        populateAvailableParkingSlots(); 

        backButton = new JButton("Back");
        backButton.setBackground(Color.BLACK);
        backButton.setForeground(Color.WHITE);
        backButton.setBounds(300, 250, 100, 30);
        backButton.addActionListener(this);
        add(backButton);

        setVisible(true);
    }

    private void populateCars() {
        licensePlateChoice.removeAll();
        Conn c = null;
        Connection con = null;
        Statement s = null;
        ResultSet rs = null;
        try {
            c = new Conn();
            con = c.getConnection();
            s = con.createStatement();
            rs = s.executeQuery("SELECT license_plate_number FROM car ORDER BY license_plate_number");
            while (rs.next()) {
                licensePlateChoice.add(rs.getString("license_plate_number"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading cars: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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

    private void populateAvailableParkingSlots() {
        parkingSlotComboBox.removeAllItems();
        Conn c = null;
        Connection con = null;
        Statement s = null;
        ResultSet rs = null;
        try {
            c = new Conn();
            con = c.getConnection();
            s = con.createStatement();
            String query = "SELECT ps.slot_id, ps.floor_number, ps.area_code, ps.slot_number FROM parking_slot ps " +
                           "LEFT JOIN parking_transaction pt ON ps.slot_id = pt.slot_id AND pt.check_out_time IS NULL " +
                           "WHERE pt.transaction_id IS NULL " +
                           "ORDER BY ps.floor_number, ps.area_code, ps.slot_number";
            rs = s.executeQuery(query);
            while (rs.next()) {
                String slotDisplay = rs.getInt("floor_number") + "-" +
                                     rs.getString("area_code") + "-" +
                                     rs.getInt("slot_number");
                parkingSlotComboBox.addItem(slotDisplay);
            }
            if (parkingSlotComboBox.getItemCount() == 0) {
                JOptionPane.showMessageDialog(null, "No available parking slots. All slots are occupied or not defined.", "Info", JOptionPane.INFORMATION_MESSAGE);
                if (checkInButton != null) {
                     checkInButton.setEnabled(false);
                }
            } else {
                 if (checkInButton != null) {
                    checkInButton.setEnabled(true);
                 }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading available parking slots: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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

    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == checkInButton) {
            String licensePlate = licensePlateChoice.getSelectedItem();
            String selectedSlotDisplay = (String) parkingSlotComboBox.getSelectedItem();

            if (licensePlate == null || licensePlate.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please select a car.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (selectedSlotDisplay == null || selectedSlotDisplay.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please select a parking slot.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String[] slotParts = selectedSlotDisplay.split("-");
            int floorNumber = Integer.parseInt(slotParts[0]);
            String areaCode = slotParts[1];
            int slotNumber = Integer.parseInt(slotParts[2]);

            Conn c = null;
            Connection con = null;
            PreparedStatement psGetCarId = null;
            ResultSet rsCarId = null;
            PreparedStatement psGetSlotId = null;
            ResultSet rsSlotId = null;
            PreparedStatement psCheckParked = null;
            ResultSet rsCheckParked = null;
            PreparedStatement psCheckSlotOccupied = null;
            ResultSet rsCheckSlotOccupied = null;
            PreparedStatement psInsert = null;

            try {
                c = new Conn();
                con = c.getConnection();
                con.setAutoCommit(false);

                String getCarIdSql = "SELECT car_id FROM car WHERE license_plate_number = ?";
                psGetCarId = con.prepareStatement(getCarIdSql);
                psGetCarId.setString(1, licensePlate);
                rsCarId = psGetCarId.executeQuery();
                int carId = -1;
                if (rsCarId.next()) {
                    carId = rsCarId.getInt("car_id");
                }

                if (carId == -1) {
                    JOptionPane.showMessageDialog(null, "Selected car not found.", "Error", JOptionPane.ERROR_MESSAGE);
                    con.rollback();
                    return;
                }

                String getSlotIdSql = "SELECT slot_id FROM parking_slot WHERE floor_number = ? AND area_code = ? AND slot_number = ?";
                psGetSlotId = con.prepareStatement(getSlotIdSql);
                psGetSlotId.setInt(1, floorNumber);
                psGetSlotId.setString(2, areaCode);
                psGetSlotId.setInt(3, slotNumber);
                rsSlotId = psGetSlotId.executeQuery();
                int parkingSlotId = -1;
                if (rsSlotId.next()) {
                    parkingSlotId = rsSlotId.getInt("slot_id");
                }

                if (parkingSlotId == -1) {
                    JOptionPane.showMessageDialog(null, "Selected parking slot not found.", "Error", JOptionPane.ERROR_MESSAGE);
                    con.rollback();
                    return;
                }

                String checkAlreadyParkedSql = "SELECT COUNT(*) FROM parking_transaction WHERE car_id = ? AND check_out_time IS NULL";
                psCheckParked = con.prepareStatement(checkAlreadyParkedSql);
                psCheckParked.setInt(1, carId);
                rsCheckParked = psCheckParked.executeQuery();
                rsCheckParked.next();
                if (rsCheckParked.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(null, "This car is already checked-in.", "Error", JOptionPane.WARNING_MESSAGE);
                    con.rollback();
                    return;
                }
                
                String checkSlotOccupiedSql = "SELECT COUNT(*) FROM parking_transaction WHERE slot_id = ? AND check_out_time IS NULL";
                psCheckSlotOccupied = con.prepareStatement(checkSlotOccupiedSql);
                psCheckSlotOccupied.setInt(1, parkingSlotId);
                rsCheckSlotOccupied = psCheckSlotOccupied.executeQuery();
                rsCheckSlotOccupied.next();
                if (rsCheckSlotOccupied.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(null, "This parking slot is already occupied.", "Error", JOptionPane.WARNING_MESSAGE);
                    con.rollback();
                    return;
                }

                String insertTransactionSql = "INSERT INTO parking_transaction (car_id, slot_id, check_in_time, total_cost, payment_status) VALUES (?, ?, ?, ?, ?)";
                psInsert = con.prepareStatement(insertTransactionSql);
                psInsert.setInt(1, carId);
                psInsert.setInt(2, parkingSlotId);
                psInsert.setTimestamp(3, new Timestamp(System.currentTimeMillis()));

                psInsert.setDouble(4, 0.0); 
                psInsert.setString(5, "Pending"); 
                
                psInsert.executeUpdate();
                
                con.commit();
                JOptionPane.showMessageDialog(null, "Car checked-in successfully to slot " + selectedSlotDisplay + "!");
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
                JOptionPane.showMessageDialog(null, "Error during check-in: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                try {
                    if (rsCarId != null) rsCarId.close();
                    if (psGetCarId != null) psGetCarId.close();
                    if (rsSlotId != null) rsSlotId.close();
                    if (psGetSlotId != null) psGetSlotId.close();
                    if (rsCheckParked != null) rsCheckParked.close();
                    if (psCheckParked != null) psCheckParked.close();
                    if (rsCheckSlotOccupied != null) rsCheckSlotOccupied.close();
                    if (psCheckSlotOccupied != null) psCheckSlotOccupied.close();
                    if (psInsert != null) psInsert.close();
                    if (con != null) con.setAutoCommit(true);
                    if (con != null) con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        } else if (ae.getSource() == backButton) {
            this.setVisible(false);
        }
    }

    public static void main(String[] args) {
        new CheckInCar();
    }
}