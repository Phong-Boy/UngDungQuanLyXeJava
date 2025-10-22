package parking_lot;

import java.awt.*;
import javax.swing.*;
import java.sql.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DeleteCar extends JFrame implements ActionListener {

    Choice carLicensePlateChoice;
    JButton b1, b2;

    public DeleteCar() {
        setBounds(500, 200, 600, 300);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel l1 = new JLabel("DELETE CAR");
        l1.setFont(new Font("Tahoma", Font.PLAIN, 20));
        l1.setBounds(200, 30, 200, 30);
        add(l1);

        JLabel licensePlateLabel = new JLabel("Select License Plate:");
        licensePlateLabel.setBounds(60, 100, 150, 30);
        add(licensePlateLabel);

        carLicensePlateChoice = new Choice();
        carLicensePlateChoice.setBounds(220, 100, 200, 30);
        add(carLicensePlateChoice);

        populateCarLicensePlates();

        b1 = new JButton("Delete Car");
        b1.setBackground(Color.BLACK);
        b1.setForeground(Color.WHITE);
        b1.setBounds(150, 180, 120, 30);
        b1.addActionListener(this);
        add(b1);

        b2 = new JButton("Back");
        b2.setBackground(Color.BLACK);
        b2.setForeground(Color.WHITE);
        b2.setBounds(300, 180, 100, 30);
        b2.addActionListener(this);
        add(b2);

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
            rs = s.executeQuery("SELECT license_plate_number FROM car ORDER BY license_plate_number");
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

    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == b1) {
            String licensePlateToDelete = carLicensePlateChoice.getSelectedItem();
            if (licensePlateToDelete == null || licensePlateToDelete.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please select a car to delete.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete car: " + licensePlateToDelete + "?\nThis will also delete associated parking transactions!", "Confirm Deletion", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                Conn c = null;
                Connection con = null;
                PreparedStatement psGetId = null;
                ResultSet rsId = null;
                PreparedStatement psDeleteTransactions = null;
                PreparedStatement psDeleteCar = null;

                try {
                    c = new Conn();
                    con = c.getConnection();
                    con.setAutoCommit(false); 

                    String getCarIdSql = "SELECT car_id FROM car WHERE license_plate_number = ?";
                    psGetId = con.prepareStatement(getCarIdSql);
                    psGetId.setString(1, licensePlateToDelete);
                    rsId = psGetId.executeQuery();
                    int carId = -1;
                    if (rsId.next()) {
                        carId = rsId.getInt("car_id");
                    }

                    if (carId != -1) {
                        String deleteTransactionsSql = "DELETE FROM parking_transaction WHERE car_id = ?";
                        psDeleteTransactions = con.prepareStatement(deleteTransactionsSql);
                        psDeleteTransactions.setInt(1, carId);
                        psDeleteTransactions.executeUpdate();

                        String deleteCarSql = "DELETE FROM car WHERE car_id = ?";
                        psDeleteCar = con.prepareStatement(deleteCarSql);
                        psDeleteCar.setInt(1, carId);
                        psDeleteCar.executeUpdate();

                        con.commit();
                        JOptionPane.showMessageDialog(null, "Car and associated transactions deleted successfully!");
                        this.setVisible(false);
                        new DeleteCar().setVisible(true); 
                    } else {
                        JOptionPane.showMessageDialog(null, "Car not found.", "Error", JOptionPane.ERROR_MESSAGE);
                        con.rollback(); 
                    }

                } catch (Exception e) {
                    try {
                        if (con != null) {
                            con.rollback();
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Error deleting car: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    try {
                        if (rsId != null) rsId.close();
                        if (psGetId != null) psGetId.close();
                        if (psDeleteTransactions != null) psDeleteTransactions.close();
                        if (psDeleteCar != null) psDeleteCar.close();
                        if (con != null) con.setAutoCommit(true); 
                        if (con != null) con.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
        } else if (ae.getSource() == b2) {
            this.setVisible(false);
        }
    }

    public static void main(String[] args) {
        new DeleteCar();
    }
}