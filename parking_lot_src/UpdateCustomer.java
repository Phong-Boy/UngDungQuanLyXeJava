package parking_lot;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public class UpdateCustomer extends JFrame {

    private JPanel contentPane;
    private JTextField txtSearchNumber, txtName, txtGender, txtCountry, txtAddress, txtPhone, txtEmail;
    private JLabel lblLoadedIdNumber;
    
    private JList<CustomerLookupItem> customerSuggestionList;
    private JScrollPane customerSuggestionScrollPane;
    private DefaultListModel<CustomerLookupItem> customerListModel;

    private int customerId = -1;

    private boolean isAdjustingText = false;

    private static class CustomerLookupItem {
        private int id;
        private String customerIdNumber;
        private String name;

        public CustomerLookupItem(int id, String customerIdNumber, String name) {
            this.id = id;
            this.customerIdNumber = customerIdNumber;
            this.name = name;
        }

        public int getId() {
            return id;
        }
        public String getCustomerIdNumber() { return customerIdNumber; }
        public String getName() { return name; }

        @Override
        public String toString() {
            return String.format("ID No: %s (Name: %s)", customerIdNumber, name);
        }
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    UpdateCustomer frame = new UpdateCustomer();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public UpdateCustomer() {
        setTitle("Update Customer Details");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(500, 220, 850, 550);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("icons/update.png"));
        Image i3 = i1.getImage().getScaledInstance(200, 400, Image.SCALE_DEFAULT);
        ImageIcon i2 = new ImageIcon(i3);
        JLabel imageLabel = new JLabel(i2);
        imageLabel.setBounds(500, 40, 200, 400);
        contentPane.add(imageLabel);

        JLabel lblTitle = new JLabel("UPDATE CUSTOMER DETAILS");
        lblTitle.setFont(new Font("Yu Mincho", Font.PLAIN, 20));
        lblTitle.setBounds(118, 11, 300, 53);
        contentPane.add(lblTitle);

        int labelX = 35;
        int fieldX = 271;
        int startY = 70;
        int spacingY = 40;
        int fieldWidth = 250;
        int fieldHeight = 20;

        JLabel lblSearchNumber = new JLabel("Search by ID Number:");
        lblSearchNumber.setBounds(labelX, startY, 200, 14);
        contentPane.add(lblSearchNumber);
        txtSearchNumber = new JTextField();
        txtSearchNumber.setBounds(fieldX, startY, fieldWidth, fieldHeight);
        contentPane.add(txtSearchNumber);
        
        customerListModel = new DefaultListModel<>();
        customerSuggestionList = new JList<>(customerListModel);
        customerSuggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerSuggestionList.setFont(new Font("Arial", Font.PLAIN, 12));
        customerSuggestionList.setFixedCellHeight(20);

        customerSuggestionList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && customerSuggestionList.getSelectedValue() != null) {
                    CustomerLookupItem selected = customerSuggestionList.getSelectedValue();
                    customerId = selected.getId();
                    
                    isAdjustingText = true;
                    txtSearchNumber.setText(selected.getCustomerIdNumber());
                    isAdjustingText = false;
                    
                    loadCustomerDetails(customerId);
                    customerSuggestionScrollPane.setVisible(false);
                    customerSuggestionScrollPane.setBounds(
                        txtSearchNumber.getX(),
                        txtSearchNumber.getY() + txtSearchNumber.getHeight(),
                        txtSearchNumber.getWidth(),
                        0
                    );
                    txtName.requestFocusInWindow();
                }
            }
        });

        customerSuggestionScrollPane = new JScrollPane(customerSuggestionList);
        customerSuggestionScrollPane.setBounds(fieldX, startY + fieldHeight, fieldWidth, 0);
        customerSuggestionScrollPane.setVisible(false);
        contentPane.add(customerSuggestionScrollPane, 0);

        txtSearchNumber.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
                if (!isAdjustingText) performDynamicCustomerLookup();
            }
            public void removeUpdate(DocumentEvent e) {
                if (!isAdjustingText) performDynamicCustomerLookup();
            }
            public void insertUpdate(DocumentEvent e) {
                if (!isAdjustingText) performDynamicCustomerLookup();
            }
        });
        
        JLabel lblIdNumber = new JLabel("ID Number:");
        lblIdNumber.setBounds(labelX, startY + spacingY, 200, 14);
        contentPane.add(lblIdNumber);
        lblLoadedIdNumber = new JLabel("");
        lblLoadedIdNumber.setBounds(fieldX, startY + spacingY, fieldWidth, fieldHeight);
        lblLoadedIdNumber.setForeground(Color.BLUE);
        contentPane.add(lblLoadedIdNumber);


        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(labelX, startY + 2 * spacingY, 200, 14);
        contentPane.add(lblName);
        txtName = new JTextField();
        txtName.setBounds(fieldX, startY + 2 * spacingY, fieldWidth, fieldHeight);
        contentPane.add(txtName);

        JLabel lblGender = new JLabel("Gender:");
        lblGender.setBounds(labelX, startY + 3 * spacingY, 200, 14);
        contentPane.add(lblGender);
        txtGender = new JTextField();
        txtGender.setBounds(fieldX, startY + 3 * spacingY, fieldWidth, fieldHeight);
        contentPane.add(txtGender);

        JLabel lblCountry = new JLabel("Country:");
        lblCountry.setBounds(labelX, startY + 4 * spacingY, 200, 14);
        contentPane.add(lblCountry);
        txtCountry = new JTextField();
        txtCountry.setBounds(fieldX, startY + 4 * spacingY, fieldWidth, fieldHeight);
        contentPane.add(txtCountry);

        JLabel lblAddress = new JLabel("Permanent Address:");
        lblAddress.setBounds(labelX, startY + 5 * spacingY, 200, 14);
        contentPane.add(lblAddress);
        txtAddress = new JTextField();
        txtAddress.setBounds(fieldX, startY + 5 * spacingY, fieldWidth, fieldHeight);
        contentPane.add(txtAddress);

        JLabel lblPhone = new JLabel("Phone:");
        lblPhone.setBounds(labelX, startY + 6 * spacingY, 200, 14);
        contentPane.add(lblPhone);
        txtPhone = new JTextField();
        txtPhone.setBounds(fieldX, startY + 6 * spacingY, fieldWidth, fieldHeight);
        contentPane.add(txtPhone);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(labelX, startY + 7 * spacingY, 200, 14);
        contentPane.add(lblEmail);
        txtEmail = new JTextField();
        txtEmail.setBounds(fieldX, startY + 7 * spacingY, fieldWidth, fieldHeight);
        contentPane.add(txtEmail);

        JButton btnUpdate = new JButton("Update");
        btnUpdate.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateCustomerDetails();
            }
        });
        btnUpdate.setBounds(100, startY + 8 * spacingY + 30, 120, 30);
        btnUpdate.setBackground(Color.BLACK);
        btnUpdate.setForeground(Color.WHITE);
        contentPane.add(btnUpdate);

        JButton btnBack = new JButton("Back");
        btnBack.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        });
        btnBack.setBounds(260, startY + 8 * spacingY + 30, 120, 30);
        btnBack.setBackground(Color.BLACK);
        btnBack.setForeground(Color.WHITE);
        contentPane.add(btnBack);

        setLocationRelativeTo(null);
        
        clearCustomerDetailsFields();
    }
    
    private void clearCustomerDetailsFields() {
        customerId = -1;
        lblLoadedIdNumber.setText("");
        txtName.setText("");
        txtGender.setText("");
        txtCountry.setText("");
        txtAddress.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
    }

    private void performDynamicCustomerLookup() {
        String input = txtSearchNumber.getText().trim();
        customerListModel.clear();
        customerSuggestionScrollPane.setVisible(false);
        
        if (input.isEmpty()) {
            clearCustomerDetailsFields();
            customerSuggestionScrollPane.setBounds(
                txtSearchNumber.getX(),
                txtSearchNumber.getY() + txtSearchNumber.getHeight(),
                txtSearchNumber.getWidth(),
                0
            );
            return;
        }

        Conn c = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerLookupItem> foundCustomers = new ArrayList<>();

        try {
            c = new Conn();
            if (c.getConnection() == null) {
                JOptionPane.showMessageDialog(this, "Failed to connect to database.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String searchQuery = "SELECT customer_id, name, number FROM customer WHERE number LIKE ?";
            ps = c.getConnection().prepareStatement(searchQuery);
            ps.setString(1, input + "%");
            
            rs = ps.executeQuery();
            while (rs.next()) {
                foundCustomers.add(new CustomerLookupItem(
                    rs.getInt("customer_id"),
                    rs.getString("number"),
                    rs.getString("name")
                ));
            }
            
            if (!foundCustomers.isEmpty()) {
                for (CustomerLookupItem item : foundCustomers) {
                    customerListModel.addElement(item);
                }
                int listHeight = Math.min(foundCustomers.size() * customerSuggestionList.getFixedCellHeight() + 10, 150);
                customerSuggestionScrollPane.setBounds(
                    txtSearchNumber.getX(),
                    txtSearchNumber.getY() + txtSearchNumber.getHeight(),
                    txtSearchNumber.getWidth(),
                    listHeight
                );
                customerSuggestionScrollPane.setVisible(true);
            } else {
                customerSuggestionScrollPane.setVisible(false);
                customerSuggestionScrollPane.setBounds(
                    txtSearchNumber.getX(),
                    txtSearchNumber.getY() + txtSearchNumber.getHeight(),
                    txtSearchNumber.getWidth(),
                    0
                );
                clearCustomerDetailsFields();
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error during dynamic customer lookup: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            customerSuggestionScrollPane.setVisible(false);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (c != null && c.getConnection() != null) c.getConnection().close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void loadCustomerDetails(int custId) {
        if (custId == -1) {
            clearCustomerDetailsFields();
            return;
        }

        Conn c = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            c = new Conn();
            if (c.getConnection() == null) {
                JOptionPane.showMessageDialog(this, "Failed to connect to database.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String query = "SELECT customer_id, name, number, gender, country, address, phone, email FROM customer WHERE customer_id = ?";
            ps = c.getConnection().prepareStatement(query);
            ps.setInt(1, custId);
            
            rs = ps.executeQuery();

            if (rs.next()) {
                customerId = rs.getInt("customer_id");
                lblLoadedIdNumber.setText(rs.getString("number"));
                txtName.setText(rs.getString("name"));
                txtGender.setText(rs.getString("gender"));
                txtCountry.setText(rs.getString("country"));
                txtAddress.setText(rs.getString("address"));
                txtPhone.setText(rs.getString("phone"));
                txtEmail.setText(rs.getString("email"));
            } else {
                JOptionPane.showMessageDialog(this, "Customer details not found for ID: " + custId, "Error", JOptionPane.ERROR_MESSAGE);
                clearCustomerDetailsFields();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error loading customer details: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (c != null && c.getConnection() != null) c.getConnection().close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void updateCustomerDetails() {
        if (customerId == -1) {
            JOptionPane.showMessageDialog(this, "No customer selected to update.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = txtName.getText().trim();
        String idNumber = lblLoadedIdNumber.getText().trim(); 
        String gender = txtGender.getText().trim();
        String country = txtCountry.getText().trim();
        String address = txtAddress.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        if (name.isEmpty() || gender.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Gender are required fields.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.isEmpty() && !email.matches("^[\\w!#$%&'*+/=?`{|}~^-]+(?:\\.[\\w!#$%&'*+/=?`{|}~^-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,6}$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!phone.isEmpty() && !phone.matches("\\d+")) {
             JOptionPane.showMessageDialog(this, "Phone number must contain only digits.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }


        Conn c = null;
        PreparedStatement ps = null;

        try {
            c = new Conn();
            if (c.getConnection() == null) {
                JOptionPane.showMessageDialog(this, "Failed to connect to database.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!phone.isEmpty()) {
                String checkDuplicatePhone = "SELECT customer_id FROM customer WHERE phone = ? AND customer_id <> ?";
                ps = c.getConnection().prepareStatement(checkDuplicatePhone);
                ps.setString(1, phone);
                ps.setInt(2, customerId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Phone number already exists for another customer.", "Duplicate Phone", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                rs.close();
                ps.close();
            }

            String query = "UPDATE customer SET name = ?, number = ?, gender = ?, country = ?, address = ?, phone = ?, email = ? WHERE customer_id = ?";
            ps = c.getConnection().prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, idNumber); 
            ps.setString(3, gender);
            ps.setString(4, country.isEmpty() ? null : country); 
            ps.setString(5, address.isEmpty() ? null : address); 
            ps.setString(6, phone.isEmpty() ? null : phone);     
            ps.setString(7, email.isEmpty() ? null : email);     
            ps.setInt(8, customerId);

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Customer details updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                setVisible(false);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update customer details. No changes made or customer not found.", "Update Failed", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error updating customer details: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (ps != null) ps.close();
                if (c != null && c.getConnection() != null) {
                    c.getConnection().close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}