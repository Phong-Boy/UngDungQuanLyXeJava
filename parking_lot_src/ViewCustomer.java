package parking_lot;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel; 

import net.proteanit.sql.DbUtils; 

import java.sql.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.util.Vector; 

public class ViewCustomer extends JFrame {

    private JPanel contentPane;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> searchByComboBox;

    private final String[] columnHeaders = {"No.", "ID Type", "Number", "Name", "Gender", "Country", "Address", "Phone", "Email"};
    private final int[] columnWidths = {40, 80, 100, 120, 70, 80, 150, 100, 150}; 

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    ViewCustomer frame = new ViewCustomer();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public ViewCustomer() throws SQLException {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(500, 220, 1050, 680);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("icons/viewall.jpg"));
        Image i3 = i1.getImage().getScaledInstance(626, 201, Image.SCALE_DEFAULT);
        ImageIcon i2 = new ImageIcon(i3);
        JLabel l1 = new JLabel(i2);
        l1.setBounds(0, 450, 626, 201);
        contentPane.add(l1);

        ImageIcon i4 = new ImageIcon(ClassLoader.getSystemResource("icons/viewall.jpg"));
        Image i5 = i4.getImage().getScaledInstance(626, 201, Image.SCALE_DEFAULT);
        ImageIcon i6 = new ImageIcon(i5);
        JLabel l2 = new JLabel(i6);
        l2.setBounds(615, 450, 626, 201);
        contentPane.add(l2);

        table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(0, 70, 1035, 320);
        contentPane.add(scrollPane);

        JLabel searchLabel = new JLabel("Search by:");
        searchLabel.setBounds(10, 15, 80, 25);
        contentPane.add(searchLabel);

        searchByComboBox = new JComboBox<>(new String[]{"Name", "Customer ID", "License Plate"});
        searchByComboBox.setBounds(90, 15, 120, 25);
        contentPane.add(searchByComboBox);

        searchField = new JTextField();
        searchField.setBounds(220, 15, 200, 25);
        contentPane.add(searchField);

        JButton btnSearch = new JButton("Search");
        btnSearch.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                performSearch();
            }
        });
        btnSearch.setBounds(430, 15, 90, 25);
        btnSearch.setBackground(Color.BLACK);
        btnSearch.setForeground(Color.WHITE);
        contentPane.add(btnSearch);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadAllCustomers();
            }
        });
        btnRefresh.setBounds(530, 15, 90, 25);
        btnRefresh.setBackground(Color.BLACK);
        btnRefresh.setForeground(Color.WHITE);
        contentPane.add(btnRefresh);

        int currentX = 5;
        int labelY = 45;
        int labelHeight = 14;

        for (int i = 0; i < columnHeaders.length; i++) {
            JLabel label = new JLabel(columnHeaders[i]);
            label.setBounds(currentX, labelY, columnWidths[i], labelHeight);
            contentPane.add(label);
            currentX += columnWidths[i] + 5;
        }

        JButton btnNewButton = new JButton("Back");
        btnNewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        });
        btnNewButton.setBounds(465, 400, 120, 30);
        btnNewButton.setBackground(Color.BLACK);
        btnNewButton.setForeground(Color.WHITE);
        contentPane.add(btnNewButton);

        getContentPane().setBackground(Color.WHITE);
        setLocationRelativeTo(null);

        loadAllCustomers(); 
    }

    private void loadAllCustomers() {
        Conn c = null;
        ResultSet rs = null;
        try {
            c = new Conn();
            String displayCustomersql = "SELECT c.id_type, c.number, c.name, c.gender, c.country, c.address, c.phone, c.email FROM customer c";
            rs = c.s.executeQuery(displayCustomersql);

            DefaultTableModel model = new DefaultTableModel();
            for (String header : columnHeaders) {
                model.addColumn(header);
            }

            int rowNum = 1; 
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rowNum++); 
                row.add(rs.getString("id_type"));
                row.add(rs.getString("number"));
                row.add(rs.getString("name"));
                row.add(rs.getString("gender"));
                row.add(rs.getString("country"));
                row.add(rs.getString("address"));
                row.add(rs.getString("phone"));
                row.add(rs.getString("email"));
                model.addRow(row);
            }
            table.setModel(model);

            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

            for (int i = 0; i < columnWidths.length; i++) {
                if (i < table.getColumnModel().getColumnCount()) {
                    table.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
                }
            }

        } catch (Exception e1) {
            e1.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading customers: " + e1.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rs != null) rs.close();
                if (c != null && c.getConnection() != null) c.getConnection().close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void performSearch() {
        String searchTerm = searchField.getText().trim();
        String searchBy = (String) searchByComboBox.getSelectedItem();
        String query = "";

        Conn c = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            c = new Conn();
            if (c.getConnection() == null) {
                JOptionPane.showMessageDialog(this, "Failed to connect to database.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (searchTerm.isEmpty()) {
                loadAllCustomers();
                return;
            }

            switch (searchBy) {
                case "Name":
                    query = "SELECT c.id_type, c.number, c.name, c.gender, c.country, c.address, c.phone, c.email FROM customer c WHERE c.name LIKE ?";
                    ps = c.getConnection().prepareStatement(query);
                    ps.setString(1, "%" + searchTerm + "%");
                    break;
                case "Customer ID":
                    query = "SELECT c.id_type, c.number, c.name, c.gender, c.country, c.address, c.phone, c.email FROM customer c WHERE c.customer_id = ?";
                    try {
                        ps = c.getConnection().prepareStatement(query);
                        ps.setInt(1, Integer.parseInt(searchTerm));
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Please enter a valid number for Customer ID.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    break;
                case "License Plate":
                    query = "SELECT DISTINCT c.id_type, c.number, c.name, c.gender, c.country, c.address, c.phone, c.email FROM customer c JOIN car ca ON c.customer_id = ca.customer_id WHERE ca.license_plate_number LIKE ?";
                    ps = c.getConnection().prepareStatement(query);
                    ps.setString(1, "%" + searchTerm + "%");
                    break;
                default:
                    loadAllCustomers();
                    return;
            }

            rs = ps.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            for (String header : columnHeaders) {
                model.addColumn(header);
            }

            int rowNum = 1; 
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rowNum++); 
                row.add(rs.getString("id_type"));
                row.add(rs.getString("number"));
                row.add(rs.getString("name"));
                row.add(rs.getString("gender"));
                row.add(rs.getString("country"));
                row.add(rs.getString("address"));
                row.add(rs.getString("phone"));
                row.add(rs.getString("email"));
                model.addRow(row);
            }
            table.setModel(model);

            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

            for (int i = 0; i < columnWidths.length; i++) {
                if (i < table.getColumnModel().getColumnCount()) {
                    table.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
                }
            }

            if (model.getRowCount() == 0) { 
                JOptionPane.showMessageDialog(this, "No matching customer found for the given search term.", "No Results", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
}