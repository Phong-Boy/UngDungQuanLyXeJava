package parking_lot;

import java.awt.*;
import javax.swing.*;
import java.sql.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

public class UpdateCar extends JFrame implements ActionListener, ItemListener {

    JTextField carTypeField, brandField, currentLicensePlateField;
    Choice carLicensePlateChoice;
    Choice customerChoice;
    JButton b1, b2;
    int selectedCarId = -1;

    public UpdateCar() {
        setBounds(500, 200, 700, 500);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel l1 = new JLabel("UPDATE CAR DETAILS");
        l1.setFont(new Font("Tahoma", Font.PLAIN, 20));
        l1.setBounds(250, 30, 250, 30);
        add(l1);

        JLabel selectCarLabel = new JLabel("Select License Plate:");
        selectCarLabel.setBounds(60, 80, 150, 30);
        add(selectCarLabel);
        carLicensePlateChoice = new Choice();
        carLicensePlateChoice.setBounds(220, 80, 200, 30);
        add(carLicensePlateChoice);
        carLicensePlateChoice.addItemListener(this);

        JLabel currentPlateLabel = new JLabel("Current License Plate:");
        currentPlateLabel.setBounds(60, 130, 150, 30);
        add(currentPlateLabel);
        currentLicensePlateField = new JTextField();
        currentLicensePlateField.setBounds(220, 130, 200, 30);
        currentLicensePlateField.setEditable(false);
        add(currentLicensePlateField);

        JLabel carTypeLabel = new JLabel("New Car Type:");
        carTypeLabel.setBounds(60, 180, 150, 30);
        add(carTypeLabel);
        carTypeField = new JTextField();
        carTypeField.setBounds(220, 180, 200, 30);
        add(carTypeField);

        JLabel brandLabel = new JLabel("New Brand:");
        brandLabel.setBounds(60, 230, 150, 30);
        add(brandLabel);
        brandField = new JTextField();
        brandField.setBounds(220, 230, 200, 30);
        add(brandField);

        JLabel customerLabel = new JLabel("New Customer (Optional):");
        customerLabel.setBounds(60, 280, 180, 30);
        add(customerLabel);
        customerChoice = new Choice();
        customerChoice.add("NONE");
        customerChoice.setBounds(220, 280, 200, 30);
        add(customerChoice);

        JButton loadDetailsButton = new JButton("Load Details");
        loadDetailsButton.setBackground(Color.BLACK);
        loadDetailsButton.setForeground(Color.WHITE);
        loadDetailsButton.setBounds(440, 80, 120, 30);
        loadDetailsButton.addActionListener(this);
        add(loadDetailsButton);


        b1 = new JButton("Update Car");
        b1.setBackground(Color.BLACK);
        b1.setForeground(Color.WHITE);
        b1.setBounds(200, 380, 120, 30);
        b1.addActionListener(this);
        add(b1);

        b2 = new JButton("Back");
        b2.setBackground(Color.BLACK);
        b2.setForeground(Color.WHITE);
        b2.setBounds(350, 380, 100, 30);
        b2.addActionListener(this);
        add(b2);

        populateCarLicensePlates();
        populateCustomers();
        setVisible(true);
    }

    private void populateCarLicensePlates() {
        carLicensePlateChoice.removeAll();
        Conn c = null;
        Connection con = null;
        Statement s = null;
        ResultSet rs = null;
        try {
            c = new Conn();
            con = c.getConnection();
            s = con.createStatement();
            rs = s.executeQuery("SELECT car_id, license_plate_number FROM car ORDER BY license_plate_number");
            while (rs.next()) {
                carLicensePlateChoice.add(rs.getString("license_plate_number"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading car license plates: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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

    private void populateCustomers() {
        customerChoice.removeAll();
        customerChoice.add("NONE");
        Conn c = null;
        Connection con = null;
        Statement s = null;
        ResultSet rs = null;
        try {
            c = new Conn();
            con = c.getConnection();
            s = con.createStatement();
            rs = s.executeQuery("SELECT customer_id, name FROM customer ORDER BY name");
            while (rs.next()) {
                customerChoice.add(rs.getInt("customer_id") + " - " + rs.getString("name"));
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading customers: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
    
    @Override
    public void itemStateChanged(ItemEvent e) {
        if (e.getSource() == carLicensePlateChoice) {
            loadCarDetails(carLicensePlateChoice.getSelectedItem());
        }
    }

    private void loadCarDetails(String licensePlate) {
        if (licensePlate == null || licensePlate.isEmpty()) {
            selectedCarId = -1;
            currentLicensePlateField.setText("");
            carTypeField.setText("");
            brandField.setText("");
            customerChoice.select("NONE");
            return;
        }

        Conn c = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        PreparedStatement psCustomer = null;
        ResultSet rsCustomer = null;

        try {
            c = new Conn();
            con = c.getConnection();
            String query = "SELECT car_id, car_type, brand, customer_id FROM car WHERE license_plate_number = ?";
            ps = con.prepareStatement(query);
            ps.setString(1, licensePlate);
            rs = ps.executeQuery();

            if (rs.next()) {
                selectedCarId = rs.getInt("car_id");
                currentLicensePlateField.setText(licensePlate);
                carTypeField.setText(rs.getString("car_type"));
                brandField.setText(rs.getString("brand"));

                int currentCustomerId = rs.getInt("customer_id");
                if (rs.wasNull()) {
                    customerChoice.select("NONE");
                } else {
                    String customerNameQuery = "SELECT name FROM customer WHERE customer_id = ?";
                    psCustomer = con.prepareStatement(customerNameQuery);
                    psCustomer.setInt(1, currentCustomerId);
                    rsCustomer = psCustomer.executeQuery();
                    if (rsCustomer.next()) {
                        customerChoice.select(currentCustomerId + " - " + rsCustomer.getString("name"));
                    } else {
                        customerChoice.select("NONE");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "Car details not found for license plate: " + licensePlate, "Error", JOptionPane.ERROR_MESSAGE);
                selectedCarId = -1;
                currentLicensePlateField.setText("");
                carTypeField.setText("");
                brandField.setText("");
                customerChoice.select("NONE");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading car details: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rsCustomer != null) rsCustomer.close();
                if (psCustomer != null) psCustomer.close();
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == b1) {
            if (selectedCarId == -1) {
                JOptionPane.showMessageDialog(null, "Please select a car to update.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String newCarType = carTypeField.getText().trim();
            String newBrand = brandField.getText().trim();
            String selectedCustomer = customerChoice.getSelectedItem();
            Integer newCustomerId = null;

            if (!selectedCustomer.equals("NONE")) {
                try {
                    newCustomerId = Integer.parseInt(selectedCustomer.split(" - ")[0]);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Invalid customer selection.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            Conn c = null;
            Connection con = null;
            PreparedStatement ps = null;

            try {
                c = new Conn();
                con = c.getConnection();
                String str = "UPDATE car SET car_type=?, brand=?, customer_id=? WHERE car_id = ?";
                ps = con.prepareStatement(str);
                ps.setString(1, newCarType);
                ps.setString(2, newBrand);
                if (newCustomerId != null) {
                    ps.setInt(3, newCustomerId);
                } else {
                    ps.setNull(3, java.sql.Types.INTEGER);
                }
                ps.setInt(4, selectedCarId);

                int rowsAffected = ps.executeUpdate();
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(null, "Car Details Updated Successfully");
                    this.setVisible(false);
                    new UpdateCar().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "Failed to update car details.", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error updating car details: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                try {
                    if (ps != null) ps.close();
                    if (con != null) con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        } else if (ae.getSource() == b2) {
            this.setVisible(false);
        } else if (ae.getActionCommand().equals("Load Details")) {
            loadCarDetails(carLicensePlateChoice.getSelectedItem());
        }
    }

    public static void main(String[] args) {
        new UpdateCar();
    }
}