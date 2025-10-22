package parking_lot;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class AddCarInfo extends JFrame {

    private JPanel contentPane;
    private JTextField tLicensePlate, tBrand;
    private JComboBox<String> carTypeComboBox;
    private int customerId; 
    private boolean isCheckInMode;

    private JRadioButton rbCustomer, rbWalkIn;
    private ButtonGroup customerTypeGroup;

    private JTextField tCustomerIdLookup;
    private JLabel lblCustomerIdLookup;
    private JList<CustomerLookupItem> customerSuggestionList;
    private JScrollPane customerSuggestionScrollPane;
    private DefaultListModel<CustomerLookupItem> customerListModel;

    private JTextField tCustomerName;
    private JLabel lblCustomerName;

    private static final Pattern LICENSE_PLATE_PATTERN = Pattern.compile("[A-Z]{2}-\\d{4}");

    private boolean isAdjustingText = false;

    private static class CustomerLookupItem {
        private int id;
        private String customerNumber;
        private String name;

        public CustomerLookupItem(int id, String customerNumber, String name) {
            this.id = id;
            this.customerNumber = customerNumber;
            this.name = name;
        }

        public int getId() {
            return id;
        }
        public String getCustomerNumber() { return customerNumber; }
        public String getName() { return name; }

        @Override
        public String toString() {
            return String.format("Cust. No.: %s (Name: %s)", customerNumber, name);
        }
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    AddCarInfo frame = new AddCarInfo(-1); 
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public AddCarInfo(int customerId) {
        this.customerId = customerId;
        this.isCheckInMode = (customerId == -1);

        setTitle("Car Information");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(600, 250, 600, 480);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("ADD CAR DETAILS");
        if (isCheckInMode) {
            lblTitle.setText("CAR CHECK-IN");
        }
        lblTitle.setFont(new Font("Yu Mincho", Font.PLAIN, 20));
        lblTitle.setBounds(200, 20, 200, 30);
        contentPane.add(lblTitle);

        JLabel lblLicensePlate = new JLabel("License Plate (XX-YYYY):");
        lblLicensePlate.setHorizontalAlignment(SwingConstants.RIGHT);
        lblLicensePlate.setBounds(50, isCheckInMode ? 150 : 80, 180, 20);
        contentPane.add(lblLicensePlate);

        tLicensePlate = new JTextField();
        tLicensePlate.setBounds(240, isCheckInMode ? 150 : 80, 200, 20);
        contentPane.add(tLicensePlate);
        tLicensePlate.setColumns(10);

        JLabel lblCarType = new JLabel("Car Type:");
        lblCarType.setHorizontalAlignment(SwingConstants.RIGHT);
        lblCarType.setBounds(50, isCheckInMode ? 190 : 120, 180, 20);
        contentPane.add(lblCarType);

        String[] carTypes = {"Fuel", "Electric"};
        carTypeComboBox = new JComboBox<>(carTypes);
        carTypeComboBox.setBounds(240, isCheckInMode ? 190 : 120, 200, 20);
        contentPane.add(carTypeComboBox);

        JLabel lblBrand = new JLabel("Brand:");
        lblBrand.setHorizontalAlignment(SwingConstants.RIGHT);
        lblBrand.setBounds(50, isCheckInMode ? 230 : 160, 180, 20);
        contentPane.add(lblBrand);

        tBrand = new JTextField();
        tBrand.setBounds(240, isCheckInMode ? 230 : 160, 200, 20);
        contentPane.add(tBrand);
        tBrand.setColumns(10);


        if (isCheckInMode) {
            JLabel lblCustomerType = new JLabel("Customer Type:");
            lblCustomerType.setHorizontalAlignment(SwingConstants.RIGHT);
            lblCustomerType.setBounds(20, 60, 150, 20);
            contentPane.add(lblCustomerType);

            rbCustomer = new JRadioButton("Customer");
            rbCustomer.setBounds(180, 60, 100, 20);
            rbCustomer.setBackground(Color.WHITE);
            contentPane.add(rbCustomer);

            rbWalkIn = new JRadioButton("Walk-in");
            rbWalkIn.setBounds(290, 60, 100, 20);
            rbWalkIn.setBackground(Color.WHITE);
            contentPane.add(rbWalkIn);
            
            customerTypeGroup = new ButtonGroup();
            customerTypeGroup.add(rbCustomer);
            customerTypeGroup.add(rbWalkIn);

            rbCustomer.setSelected(true);
            
            lblCustomerIdLookup = new JLabel("Search Customer (Number):");
            lblCustomerIdLookup.setHorizontalAlignment(SwingConstants.RIGHT);
            lblCustomerIdLookup.setBounds(20, 90, 210, 20);
            contentPane.add(lblCustomerIdLookup);

            tCustomerIdLookup = new JTextField();
            tCustomerIdLookup.setBounds(240, 90, 250, 20);
            contentPane.add(tCustomerIdLookup);
            tCustomerIdLookup.setColumns(10);

            customerListModel = new DefaultListModel<>();
            customerSuggestionList = new JList<>(customerListModel);
            customerSuggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            customerSuggestionList.setFont(new Font("Arial", Font.PLAIN, 12));
            customerSuggestionList.setFixedCellHeight(20);

            customerSuggestionList.addListSelectionListener(new ListSelectionListener() {
                @Override
                public void valueChanged(ListSelectionEvent e) {
                    if (!e.getValueIsAdjusting() && customerSuggestionList.getSelectedValue() != null) {
                        System.out.println("DEBUG: ListSelectionListener triggered.");
                        System.out.println("DEBUG: getValueIsAdjusting: " + e.getValueIsAdjusting());
                        CustomerLookupItem selected = customerSuggestionList.getSelectedValue();
                        
                        AddCarInfo.this.customerId = selected.getId(); 
                        System.out.println("DEBUG: Inside ListSelectionListener, customerId set to: " + AddCarInfo.this.customerId + " for customer: " + selected.getCustomerNumber());
                        
                        isAdjustingText = true; 
                        tCustomerIdLookup.setText(selected.getCustomerNumber()); 
                        isAdjustingText = false; 

                        tCustomerName.setText(selected.getName()); 
                        
                        loadCarDetailsForCustomer(AddCarInfo.this.customerId); 

                        customerSuggestionScrollPane.setVisible(false);
                        customerSuggestionScrollPane.setBounds(
                            tCustomerIdLookup.getX(),
                            tCustomerIdLookup.getY() + tCustomerIdLookup.getHeight(),
                            tCustomerIdLookup.getWidth(),
                            0
                        );
                        tLicensePlate.requestFocusInWindow(); 
                        System.out.println("DEBUG: ListSelectionListener finished.");
                    }
                }
            });

            customerSuggestionScrollPane = new JScrollPane(customerSuggestionList);
            customerSuggestionScrollPane.setBounds(240, 110, 250, 0);
            customerSuggestionScrollPane.setVisible(false);
            contentPane.add(customerSuggestionScrollPane, 0); 

            tCustomerIdLookup.getDocument().addDocumentListener(new DocumentListener() {
                public void changedUpdate(DocumentEvent e) {
                    if (!isAdjustingText) { 
                        System.out.println("DEBUG: DocumentListener changedUpdate triggered.");
                        performDynamicCustomerLookup();
                    } else {
                        System.out.println("DEBUG: DocumentListener changedUpdate skipped (isAdjustingText is true).");
                    }
                }
                public void removeUpdate(DocumentEvent e) {
                    if (!isAdjustingText) {
                        System.out.println("DEBUG: DocumentListener removeUpdate triggered.");
                        performDynamicCustomerLookup();
                    } else {
                        System.out.println("DEBUG: DocumentListener removeUpdate skipped (isAdjustingText is true).");
                    }
                }
                public void insertUpdate(DocumentEvent e) {
                    if (!isAdjustingText) {
                        System.out.println("DEBUG: DocumentListener insertUpdate triggered.");
                        performDynamicCustomerLookup();
                    } else {
                        System.out.println("DEBUG: DocumentListener insertUpdate skipped (isAdjustingText is true).");
                    }
                }
            });
            
            lblCustomerName = new JLabel("Customer Name:");
            lblCustomerName.setHorizontalAlignment(SwingConstants.RIGHT);
            lblCustomerName.setBounds(20, 120, 210, 20);
            contentPane.add(lblCustomerName);
            tCustomerName = new JTextField();
            tCustomerName.setEditable(false);
            tCustomerName.setBounds(240, 120, 250, 20);
            contentPane.add(tCustomerName);

            rbCustomer.addActionListener(e -> toggleCustomerFields(true));
            rbWalkIn.addActionListener(e -> toggleCustomerFields(false));
            
            toggleCustomerFields(true); 

        } else {
            JLabel lblCurrentCustomer = new JLabel("Associated Customer ID: " + customerId);
            lblCurrentCustomer.setForeground(Color.GRAY);
            lblCurrentCustomer.setBounds(240, 60, 250, 20);
            contentPane.add(lblCurrentCustomer);
            
            this.customerId = customerId;
            loadCarDetailsForCustomer(this.customerId); 
        }

        JButton btnAction = new JButton(isCheckInMode ? "Check-in Car" : "Add Car & Finish");
        btnAction.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (isCheckInMode) {
                    performCarCheckIn();
                } else {
                    addCarDetailsOnly();
                }
            }
        });
        btnAction.setBounds(190, isCheckInMode ? 310 : 220, 200, 30);
        btnAction.setBackground(Color.BLACK);
        btnAction.setForeground(Color.WHITE);
        contentPane.add(btnAction);

        JButton btnBack = new JButton("Back");
        btnBack.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        });
        btnBack.setBounds(190, isCheckInMode ? 350 : 260, 200, 30);
        btnBack.setBackground(Color.BLACK);
        btnBack.setForeground(Color.WHITE);
        contentPane.add(btnBack);

        setLocationRelativeTo(null); 
    }

    private void toggleCustomerFields(boolean isCustomer) {
        lblCustomerIdLookup.setVisible(isCustomer);
        tCustomerIdLookup.setVisible(isCustomer);
        customerSuggestionScrollPane.setVisible(false);
        customerListModel.clear();

        lblCustomerName.setVisible(isCustomer);
        tCustomerName.setVisible(isCustomer);

        isAdjustingText = true; 
        tCustomerName.setText("");
        tCustomerIdLookup.setText("");
        isAdjustingText = false;

        this.customerId = -1; 
        
        tLicensePlate.setText("");
        carTypeComboBox.setSelectedIndex(0);
        tBrand.setText("");
        System.out.println("toggleCustomerFields: Cleared car fields and customer ID set to -1."); 
    }

    private void performDynamicCustomerLookup() {
        String input = tCustomerIdLookup.getText().trim();
        customerListModel.clear();
        customerSuggestionScrollPane.setVisible(false);
        
        if (input.isEmpty()) {
            this.customerId = -1; 
            tCustomerName.setText("");
            tLicensePlate.setText("");
            carTypeComboBox.setSelectedIndex(0);
            tBrand.setText("");

            customerSuggestionScrollPane.setBounds(
                tCustomerIdLookup.getX(),
                tCustomerIdLookup.getY() + tCustomerIdLookup.getHeight(),
                tCustomerIdLookup.getWidth(),
                0
            );
            System.out.println("performDynamicCustomerLookup: Input is empty, suggestions hidden, customerId reset."); 
            return;
        }

        Conn c_obj = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerLookupItem> foundCustomers = new ArrayList<>();

        try {
            c_obj = new Conn();
            if (c_obj.getConnection() == null) {
                JOptionPane.showMessageDialog(this, "Failed to connect to database.", "Error", JOptionPane.ERROR_MESSAGE);
                System.err.println("performDynamicCustomerLookup: Failed to connect to database.");
                return;
            }

            String searchQuery = "SELECT customer_id, name, number FROM customer WHERE number LIKE ?";
            System.out.println("performDynamicCustomerLookup: Executing query: " + searchQuery + " with input: " + input + "%"); 
            ps = c_obj.getConnection().prepareStatement(searchQuery);
            ps.setString(1, input + "%"); 
            
            rs = ps.executeQuery();
            while (rs.next()) {
                foundCustomers.add(new CustomerLookupItem(
                    rs.getInt("customer_id"),
                    rs.getString("number"),
                    rs.getString("name")
                ));
            }
            
            for (CustomerLookupItem item : foundCustomers) {
                customerListModel.addElement(item);
                System.out.println("performDynamicCustomerLookup: Found customer: " + item.toString()); 
            }
            
            if (!foundCustomers.isEmpty()) {
                int listHeight = Math.min(foundCustomers.size() * customerSuggestionList.getFixedCellHeight() + 10, 150); 
                customerSuggestionScrollPane.setBounds(
                    tCustomerIdLookup.getX(),
                    tCustomerIdLookup.getY() + tCustomerIdLookup.getHeight(),
                    tCustomerIdLookup.getWidth(),
                    listHeight
                );
                customerSuggestionScrollPane.setVisible(true);
                System.out.println("performDynamicCustomerLookup: Suggestions displayed. Found " + foundCustomers.size() + " customers."); 
            } else {
                customerSuggestionScrollPane.setVisible(false);
                customerSuggestionScrollPane.setBounds(
                    tCustomerIdLookup.getX(),
                    tCustomerIdLookup.getY() + tCustomerIdLookup.getHeight(),
                    tCustomerIdLookup.getWidth(),
                    0
                );
                this.customerId = -1; 
                tCustomerName.setText(""); 
                tLicensePlate.setText(""); 
                carTypeComboBox.setSelectedIndex(0);
                tBrand.setText("");
                System.out.println("performDynamicCustomerLookup: No customers found, suggestions hidden, customerId reset."); 
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            System.err.println("Error during dynamic customer lookup: " + ex.getMessage()); 
            customerSuggestionScrollPane.setVisible(false);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (c_obj != null && c_obj.getConnection() != null) c_obj.getConnection().close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void loadCarDetailsForCustomer(int custId) {
        System.out.println("loadCarDetailsForCustomer: Called with Customer ID: " + custId);
        if (custId == -1) {
            System.out.println("loadCarDetailsForCustomer: Customer ID is -1, clearing car fields."); 
            tLicensePlate.setText("");
            carTypeComboBox.setSelectedIndex(0);
            tBrand.setText("");
            return;
        }

        Conn c_obj = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            c_obj = new Conn();
            if (c_obj.getConnection() == null) {
                System.err.println("loadCarDetailsForCustomer: Failed to connect to database for car details lookup."); 
                return;
            }

            String selectCarQuery = "SELECT TOP 1 license_plate_number, car_type, brand FROM car WHERE customer_id = ? ORDER BY car_id DESC";
            System.out.println("loadCarDetailsForCustomer: Executing query: " + selectCarQuery + " for custId = " + custId); 
            ps = c_obj.getConnection().prepareStatement(selectCarQuery);
            ps.setInt(1, custId);
            
            rs = ps.executeQuery();

            if (rs.next()) {
                String licensePlate = rs.getString("license_plate_number");
                String carType = rs.getString("car_type");
                String brand = rs.getString("brand");
                System.out.println("loadCarDetailsForCustomer: Car found! License Plate: " + licensePlate + ", Car Type: " + carType + ", Brand: " + brand); 

                tLicensePlate.setText(licensePlate);
                carTypeComboBox.setSelectedItem(carType); 
                tBrand.setText(brand);
            } else {
                System.out.println("loadCarDetailsForCustomer: No car found for Customer ID: " + custId + ". Clearing car fields."); 
                tLicensePlate.setText("");
                carTypeComboBox.setSelectedIndex(0);
                tBrand.setText("");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            System.err.println("Error loading car details for customer: " + ex.getMessage()); 
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (c_obj != null && c_obj.getConnection() != null) c_obj.getConnection().close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void addCarDetailsOnly() {
        String licensePlate = tLicensePlate.getText().trim();
        String carType = (String) carTypeComboBox.getSelectedItem();
        String brand = tBrand.getText().trim();

        if (licensePlate.isEmpty()) {
            JOptionPane.showMessageDialog(null, "License Plate is required.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!LICENSE_PLATE_PATTERN.matcher(licensePlate).matches()) {
            JOptionPane.showMessageDialog(null, "License Plate must be in XX-YYYY format (e.g., AB-1234).", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Conn c_obj = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            c_obj = new Conn();
            if (c_obj.getConnection() == null) {
                JOptionPane.showMessageDialog(null, "Failed to connect to database.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String checkCarExistsQuery = "SELECT COUNT(*) FROM car WHERE license_plate_number = ?";
            ps = c_obj.getConnection().prepareStatement(checkCarExistsQuery);
            ps.setString(1, licensePlate);
            rs = ps.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(null, "A car with this license plate already exists.", "Duplicate Entry", JOptionPane.ERROR_MESSAGE);
                return;
            }
            rs.close();
            ps.close();

            String insertCarQuery = "INSERT INTO car (license_plate_number, car_type, brand, customer_id) VALUES (?, ?, ?, ?)";
            ps = c_obj.getConnection().prepareStatement(insertCarQuery);
            ps.setString(1, licensePlate);
            ps.setString(2, carType);
            ps.setString(3, brand);
            if (this.customerId == -1) { 
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, this.customerId);
            }
            ps.executeUpdate();

            JOptionPane.showMessageDialog(null, "Car '" + licensePlate + "' added successfully for customer ID " + (this.customerId == -1 ? "Walk-in" : this.customerId) + ".");
            setVisible(false);
        } catch (SQLException e1) {
            System.out.println("SQL Error: " + e1.getMessage());
            JOptionPane.showMessageDialog(null, "Error adding car: " + e1.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            System.out.println("General Error: " + ex.getMessage());
            JOptionPane.showMessageDialog(null, "An unexpected error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (c_obj != null && c_obj.getConnection() != null) {
                    c_obj.getConnection().close();
                }
            } catch (SQLException ex) {
                System.err.println("Error closing resources: " + ex.getMessage());
            }
        }
    }

    private void performCarCheckIn() {
        String licensePlate = tLicensePlate.getText().trim();
        String carType = (String) carTypeComboBox.getSelectedItem();
        String brand = tBrand.getText().trim();

        if (rbCustomer.isSelected() && this.customerId == -1) {
            JOptionPane.showMessageDialog(null, "Please select a customer from the suggestion list or ensure a valid customer is searched for.", "Customer Not Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (licensePlate.isEmpty()) {
            JOptionPane.showMessageDialog(null, "License Plate is required.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!LICENSE_PLATE_PATTERN.matcher(licensePlate).matches()) {
            JOptionPane.showMessageDialog(null, "License Plate must be in XX-YYYY format (e.g., AB-1234).", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Conn c_obj = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Statement stmt = null;
        int carId = -1;
        int assignedSlotId = -1;
        String parkingLocationDisplay = "N/A";

        try {
            c_obj = new Conn();
            if (c_obj.getConnection() == null) {
                JOptionPane.showMessageDialog(null, "Failed to connect to database.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            c_obj.getConnection().setAutoCommit(false); 

            String selectCarQuery = "SELECT car_id FROM car WHERE license_plate_number = ?";
            ps = c_obj.getConnection().prepareStatement(selectCarQuery);
            ps.setString(1, licensePlate);
            rs = ps.executeQuery();

            if (rs.next()) {
                carId = rs.getInt("car_id");
                String checkParkedQuery = "SELECT COUNT(*) FROM parking_transaction WHERE car_id = ? AND check_out_time IS NULL";
                PreparedStatement psCheckParked = c_obj.getConnection().prepareStatement(checkParkedQuery);
                psCheckParked.setInt(1, carId);
                ResultSet rsParked = psCheckParked.executeQuery();
                rsParked.next();
                if (rsParked.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(null, "This car is already checked-in.", "Car Already Parked", JOptionPane.WARNING_MESSAGE);
                    c_obj.getConnection().rollback(); 
                    return;
                }
                rsParked.close();
                psCheckParked.close();
            } else {
                String insertCarQuery = "INSERT INTO car (license_plate_number, car_type, brand, customer_id) VALUES (?, ?, ?, ?)";
                ps.close(); 
                ps = c_obj.getConnection().prepareStatement(insertCarQuery, Statement.RETURN_GENERATED_KEYS); 
                ps.setString(1, licensePlate);
                ps.setString(2, carType);
                ps.setString(3, brand);
                
                if (this.customerId == -1) { 
                    ps.setNull(4, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(4, this.customerId);
                }
                ps.executeUpdate();

                rs.close(); 
                rs = ps.getGeneratedKeys(); 
                if (rs.next()) {
                    carId = rs.getInt(1); 
                } else {
                    throw new SQLException("Failed to add new car for check-in. No generated keys.");
                }
            }
            rs.close();
            ps.close();

            String findEmptySlotQuery = "SELECT TOP 1 slot_id, floor_number, area_code, slot_number FROM parking_slot WHERE is_occupied = 0 ORDER BY floor_number, area_code, slot_number";
            stmt = c_obj.getConnection().createStatement();
            rs = stmt.executeQuery(findEmptySlotQuery);

            if (rs.next()) {
                assignedSlotId = rs.getInt("slot_id");
                int floorNumber = rs.getInt("floor_number");
                String areaCode = rs.getString("area_code");
                int slotNumber = rs.getInt("slot_number");
                parkingLocationDisplay = "Floor " + floorNumber + " Area " + areaCode + " Slot " + slotNumber;
            } else {
                throw new SQLException("No empty parking slots available!");
            }
            rs.close();
            stmt.close();

            String updateSlotQuery = "UPDATE parking_slot SET is_occupied = 1 WHERE slot_id = ?";
            ps = c_obj.getConnection().prepareStatement(updateSlotQuery);
            ps.setInt(1, assignedSlotId);
            ps.executeUpdate();
            ps.close();

            String insertTransactionQuery = "INSERT INTO parking_transaction (car_id, customer_id, slot_id, check_in_time) VALUES (?, ?, ?, ?)";
            ps = c_obj.getConnection().prepareStatement(insertTransactionQuery);
            ps.setInt(1, carId);
            
            if (this.customerId == -1) { 
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, this.customerId);
            }
            ps.setInt(3, assignedSlotId);
            ps.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            ps.close();

            c_obj.getConnection().commit(); 

            JOptionPane.showMessageDialog(null, "Car '" + licensePlate + "' checked-in successfully at: " + parkingLocationDisplay);
            setVisible(false); 

        } catch (SQLException e1) {
            try {
                if (c_obj != null && c_obj.getConnection() != null) {
                    c_obj.getConnection().rollback(); 
                    System.err.println("Transaction rolled back due to SQL error.");
                }
            } catch (SQLException ex) {
                System.err.println("Error during rollback: " + ex.getMessage());
            }

            System.out.println("SQL Error: " + e1.getMessage());
            if (e1.getMessage().contains("UNIQUE constraint failed") || e1.getMessage().contains("Cannot insert duplicate key")) {
                JOptionPane.showMessageDialog(null, "Error: A car with this license plate already exists.", "Database Error", JOptionPane.ERROR_MESSAGE);
            } else if (e1.getMessage().contains("No empty parking slots available!")) {
                JOptionPane.showMessageDialog(null, "Error: " + e1.getMessage(), "Parking Full", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Error during check-in: " + e1.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            System.out.println("General Error: " + ex.getMessage());
            JOptionPane.showMessageDialog(null, "An unexpected error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (stmt != null) stmt.close();
                if (c_obj != null && c_obj.getConnection() != null) {
                    c_obj.getConnection().setAutoCommit(true); 
                    c_obj.getConnection().close();
                }
            } catch (SQLException ex) {
                System.err.println("Error closing resources: " + ex.getMessage());
            }
        }
    }
}