
package parking_lot;

import java.awt.*;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Image;
import java.sql.*;
import javax.swing.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class AddCustomer extends JFrame {
    Connection conn = null;
    PreparedStatement pst = null;
    private JPanel contentPane;
    private JTextField t1, t2, t3, t5, t6, t8;
    JComboBox comboBox;
    JRadioButton r1, r2;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    AddCustomer frame = new AddCustomer("");
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public AddCustomer(String username) throws SQLException {
        setBounds(500, 220, 850, 550);
        contentPane = new JPanel();
        setContentPane(contentPane);
        contentPane.setLayout(null);

        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("icons/newcustomer.jpg"));
        Image i3 = i1.getImage().getScaledInstance(450, 500, Image.SCALE_DEFAULT);
        ImageIcon i2 = new ImageIcon(i3);
        JLabel l1 = new JLabel(i2);
        l1.setBounds(450, 40, 450, 420);
        add(l1);

        JLabel lblName = new JLabel("NEW CUSTOMER REGISTRATION");
        lblName.setFont(new Font("Yu Mincho", Font.PLAIN, 20));
        lblName.setBounds(90, 11, 300, 53);
        contentPane.add(lblName);

        JLabel lblCustomerName = new JLabel("Name :");
        lblCustomerName.setBounds(35, 70, 200, 14);
        contentPane.add(lblCustomerName);

        t2 = new JTextField();
        t2.setBounds(271, 70, 150, 20);
        contentPane.add(t2);
        t2.setColumns(10);

        JLabel lblGender = new JLabel("Gender :");
        lblGender.setBounds(35, 110, 200, 14);
        contentPane.add(lblGender);

        r1 = new JRadioButton("Male");
        r1.setFont(new Font("Raleway", Font.BOLD, 14));
        r1.setBackground(Color.WHITE);
        r1.setBounds(271, 110, 80, 12);
        add(r1);

        r2 = new JRadioButton("Female");
        r2.setFont(new Font("Raleway", Font.BOLD, 14));
        r2.setBackground(Color.WHITE);
        r2.setBounds(350, 110, 100, 12);
        add(r2);

        ButtonGroup bg = new ButtonGroup();
        bg.add(r1);
        bg.add(r2);

        JLabel lblId = new JLabel("ID Type :");
        lblId.setBounds(35, 150, 200, 14);
        contentPane.add(lblId);

        comboBox = new JComboBox(new String[]{"Passport", "Aadhar Card", "Voter Id", "Driving license"});
        comboBox.setBounds(271, 150, 150, 20);
        contentPane.add(comboBox);

        JLabel l2 = new JLabel("ID Number :");
        l2.setBounds(35, 190, 200, 14);
        contentPane.add(l2);

        t1 = new JTextField();
        t1.setBounds(271, 190, 150, 20);
        contentPane.add(t1);
        t1.setColumns(10);

        JLabel lblCountry = new JLabel("Country :");
        lblCountry.setBounds(35, 230, 200, 14);
        contentPane.add(lblCountry);

        t3 = new JTextField();
        t3.setBounds(271, 230, 150, 20);
        contentPane.add(t3);
        t3.setColumns(10);

        JLabel lblReserveRoomNumber = new JLabel("Permanent Address :");
        lblReserveRoomNumber.setBounds(35, 270, 200, 14);
        contentPane.add(lblReserveRoomNumber);

        t5 = new JTextField();
        t5.setBounds(271, 270, 150, 20);
        contentPane.add(t5);
        t5.setColumns(10);

        JLabel lblCheckInStatus = new JLabel("Phone :");
        lblCheckInStatus.setBounds(35, 310, 200, 14);
        contentPane.add(lblCheckInStatus);

        t6 = new JTextField();
        t6.setBounds(271, 310, 150, 20);
        contentPane.add(t6);
        t6.setColumns(10);

        JLabel lblDeposite = new JLabel("Email :");
        lblDeposite.setBounds(35, 350, 200, 14);
        contentPane.add(lblDeposite);

        t8 = new JTextField();
        t8.setBounds(271, 350, 150, 20);
        contentPane.add(t8);
        t8.setColumns(10);

        JButton btnNext = new JButton("Register Customer");
        btnNext.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String radio = null;
                if (r1.isSelected()) {
                    radio = "Male";
                } else if (r2.isSelected()) {
                    radio = "Female";
                }

                String s3 = t2.getText().trim();
                String s2 = t1.getText().trim();

                if (s3.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Name is required.");
                    return;
                }
                if (radio == null) {
                    JOptionPane.showMessageDialog(null, "Gender is required.");
                    return;
                }
                if (s2.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "ID Number is required.");
                    return;
                }

                Conn c_obj = null;
                PreparedStatement ps = null;
                ResultSet rs = null;
                int customerId = -1;

                try {
                    c_obj = new Conn();
                    Connection dbConnection = c_obj.getConnection();
                    if (dbConnection == null) {
                        JOptionPane.showMessageDialog(null, "Failed to connect to database.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    String s1 = (String) comboBox.getSelectedItem();
                    String s4 = radio;
                    String s5 = t3.getText().trim();
                    String s7 = t5.getText().trim();
                    String s8 = t6.getText().trim();
                    String s10 = t8.getText().trim();

                    String checkCustomerExists = "SELECT COUNT(*) FROM customer WHERE id_type = ? AND number = ?";
                    PreparedStatement psCheck = dbConnection.prepareStatement(checkCustomerExists);
                    psCheck.setString(1, s1);
                    psCheck.setString(2, s2);
                    ResultSet rsCheck = psCheck.executeQuery();
                    rsCheck.next();
                    if (rsCheck.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(null, "A customer with the same ID Type and Number already exists.", "Duplicate Entry", JOptionPane.ERROR_MESSAGE);
                        rsCheck.close();
                        psCheck.close();
                        dbConnection.close();
                        return;
                    }
                    rsCheck.close();
                    psCheck.close();

                    String insertCustomerQuery = "INSERT INTO customer (id_type, number, name, gender, country, address, phone, email) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                    ps = dbConnection.prepareStatement(insertCustomerQuery, Statement.RETURN_GENERATED_KEYS);

                    ps.setString(1, s1);
                    ps.setString(2, s2);
                    ps.setString(3, s3);
                    ps.setString(4, s4);
                    ps.setString(5, s5);
                    ps.setString(6, s7);
                    ps.setString(7, s8);
                    ps.setString(8, s10);

                    ps.executeUpdate();

                    rs = ps.getGeneratedKeys();
                    if (rs.next()) {
                        customerId = rs.getInt(1);
                    }
                    rs.close();
                    ps.close();
                    dbConnection.close();

                    if (customerId != -1) {
                        JOptionPane.showMessageDialog(null, "Customer '" + s3 + "' registered successfully. Now add car details for this customer.");
                        setVisible(false);
                        new AddCarInfo(customerId).setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(null, "Failed to retrieve Customer ID after registration.", "Error", JOptionPane.ERROR_MESSAGE);
                    }

                } catch (SQLException e1) {
                    System.out.println("SQL Error: " + e1.getMessage());
                    if (e1.getMessage().contains("UNIQUE constraint failed") || e1.getMessage().contains("Duplicate entry") || e1.getMessage().contains("Cannot insert duplicate key")) {
                           JOptionPane.showMessageDialog(null, "Error: A customer with the same ID Type and Number might already exist.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(null, "Error registering customer: " + e1.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException s_num) {
                    JOptionPane.showMessageDialog(null, "Please enter valid numbers for relevant fields.");
                } catch (Exception ex) {
                    System.out.println("General Error: " + ex.getMessage());
                    JOptionPane.showMessageDialog(null, "An unexpected error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    try {
                        if (c_obj != null && c_obj.getConnection() != null) {
                        }
                    } catch (Exception closeEx) {
                        System.err.println("Error closing connection in finally block: " + closeEx.getMessage());
                    }
                }
            }
        });
        btnNext.setBounds(100, 430, 150, 30);
        btnNext.setBackground(Color.BLACK);
        btnNext.setForeground(Color.WHITE);
        contentPane.add(btnNext);

        JButton btnExit = new JButton("Back");
        btnExit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        });
        btnExit.setBounds(260, 430, 120, 30);
        btnExit.setBackground(Color.BLACK);
        btnExit.setForeground(Color.WHITE);
        contentPane.add(btnExit);

        getContentPane().setBackground(Color.WHITE);
    }
}