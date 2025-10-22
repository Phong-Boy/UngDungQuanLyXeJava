package parking_lot;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Vector;
import java.util.concurrent.TimeUnit; 

public class ViewPaymentHistory extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;

    public ViewPaymentHistory() {
        setTitle("Payment History");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(400, 200, 1000, 600);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("PAYMENT HISTORY");
        lblTitle.setFont(new Font("Yu Mincho", Font.PLAIN, 24));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(lblTitle, BorderLayout.NORTH);

        String[] columnNames = {"STT", "Customer Name", "License Plate", "Check-in Time", "Check-out Time", "Total Duration", "Total Amount", "Is Member"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        table.setRowHeight(25);
        table.setBackground(Color.WHITE);
        table.getTableHeader().setBackground(Color.BLACK);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        loadPaymentHistory();

        setLocationRelativeTo(null);
    }

    private void loadPaymentHistory() {
        Conn conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        tableModel.setRowCount(0);

        double standardRatePerMinute = 500; 
        double memberDiscountRate = 0.9;   

        try {
            conn = new Conn();
            Connection dbConnection = conn.getConnection();
            if (dbConnection == null) {
                JOptionPane.showMessageDialog(this, "Failed to connect to database.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String query = "SELECT pt.transaction_id, cust.name AS customer_name, car.license_plate_number, " +
                           "pt.check_in_time, pt.check_out_time, " +
                           "car.customer_id AS car_customer_id " + 
                           "FROM parking_transaction pt " +
                           "JOIN car ON pt.car_id = car.car_id " +
                           "LEFT JOIN customer cust ON car.customer_id = cust.customer_id " +
                           "WHERE pt.check_out_time IS NOT NULL " +
                           "ORDER BY pt.check_in_time DESC";

            pst = dbConnection.prepareStatement(query);
            rs = pst.executeQuery();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            int stt = 1;

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(stt++);
                row.add(rs.getString("customer_name"));
                row.add(rs.getString("license_plate_number"));
                row.add(sdf.format(rs.getTimestamp("check_in_time")));
                
                Timestamp checkOutTime = rs.getTimestamp("check_out_time");
                Timestamp checkInTime = rs.getTimestamp("check_in_time");

                String formattedCheckOutTime = "N/A";
                String formattedDuration = "N/A";
                double totalAmount = 0.0;
                String isMember = "No"; 

                if (checkOutTime != null && checkInTime != null) {
                    formattedCheckOutTime = sdf.format(checkOutTime);
                    long durationMillis = checkOutTime.getTime() - checkInTime.getTime();
                    int totalDurationMinutes = (int) TimeUnit.MILLISECONDS.toMinutes(durationMillis);
                    formattedDuration = formatDuration(totalDurationMinutes);

                    Integer carCustomerId = (Integer) rs.getObject("car_customer_id"); 
                    if (carCustomerId != null) {
                        isMember = "Yes";
                        totalAmount = totalDurationMinutes * standardRatePerMinute * memberDiscountRate;
                    } else {
                        totalAmount = totalDurationMinutes * standardRatePerMinute; 
                    }
                }
                
                row.add(formattedCheckOutTime);
                row.add(formattedDuration);
                row.add(String.format("%.0f VND", totalAmount)); 
                row.add(isMember); 

                tableModel.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading payment history: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (conn != null && conn.getConnection() != null) conn.getConnection().close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private String formatDuration(int totalMinutes) {
        if (totalMinutes < 0) return "N/A";
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        if (hours > 0) {
            return String.format("%d hours %d minutes", hours, minutes);
        } else {
            return String.format("%d minutes", minutes);
        }
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                new ViewPaymentHistory().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}