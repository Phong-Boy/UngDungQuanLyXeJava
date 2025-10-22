package parking_lot;

import java.awt.*;
import javax.swing.*;
import java.sql.*;	
import net.proteanit.sql.DbUtils;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.border.EmptyBorder;

public class ViewParkingTransactions extends JFrame {
	private JPanel contentPane;
	private JTable table;
    private JTextField searchField;
    private JComboBox<String> searchByComboBox;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					ViewParkingTransactions frame = new ViewParkingTransactions();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public ViewParkingTransactions() throws SQLException {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(500, 220, 1050, 500); 
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		table = new JTable();
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBounds(0, 70, 1035, 320); 
		contentPane.add(scrollPane);
		
		JLabel searchLabel = new JLabel("Search by:");
		searchLabel.setBounds(10, 15, 80, 25);
		contentPane.add(searchLabel);

		searchByComboBox = new JComboBox<>(new String[]{"License Plate", "Parking Slot", "Customer Name"});	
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
				loadAllTransactions();
			}
		});
		btnRefresh.setBounds(530, 15, 90, 25);
		btnRefresh.setBackground(Color.BLACK);
		btnRefresh.setForeground(Color.WHITE);
		contentPane.add(btnRefresh);

		int[] columnWidths = {100, 120, 100, 100, 120, 150, 150, 80};	
        
		JButton btnBack = new JButton("Back");
		btnBack.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				setVisible(false);
			}
		});
		btnBack.setBounds(450, 420, 120, 30); 
		btnBack.setBackground(Color.BLACK);
		btnBack.setForeground(Color.WHITE);
		contentPane.add(btnBack);
		
		getContentPane().setBackground(Color.WHITE);
        setLocationRelativeTo(null);

        loadAllTransactions();
	}

	private void loadAllTransactions() {
        Conn c = null;
        Connection con = null;
        Statement s = null;
        ResultSet rs = null;
		try {
            c = new Conn();
            con = c.getConnection();
            s = con.createStatement();
			String displaySql = "SELECT pt.transaction_id AS \"Transaction ID\", ca.license_plate_number AS \"License Plate\", ca.car_type AS \"Car Type\", " +
                                 "CONCAT(ps.floor_number, '-', ps.area_code, '-', ps.slot_number) AS \"Parking Slot\", " +	
                                 "cu.name AS \"Customer Name\", pt.check_in_time AS \"Check-in Time\", pt.check_out_time AS \"Check-out Time\", pt.total_cost AS \"Total Cost\" " +
                                 "FROM parking_transaction pt " +
                                 "JOIN car ca ON pt.car_id = ca.car_id " +
                                 "JOIN parking_slot ps ON pt.slot_id = ps.slot_id " +	
                                 "LEFT JOIN customer cu ON ca.customer_id = cu.customer_id " +
                                 "ORDER BY pt.check_in_time DESC";
			rs = s.executeQuery(displaySql);
			table.setModel(DbUtils.resultSetToTableModel(rs));
			
			table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
			
			int[] columnWidths = {100, 120, 100, 100, 120, 150, 150, 80};	

			for (int i = 0; i < columnWidths.length; i++) {
				if (i < table.getColumnModel().getColumnCount()) {
					table.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
				}
			}
		} catch (Exception e1) {
			e1.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error loading parking transactions: " + e1.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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

	private void performSearch() {
	    String searchTerm = searchField.getText().trim();
	    String searchBy = (String) searchByComboBox.getSelectedItem();
	    String query = "";

        Conn c = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

	    try {
            c = new Conn();
            con = c.getConnection();
	        if (con == null) {
	            JOptionPane.showMessageDialog(this, "Failed to connect to database.", "Error", JOptionPane.ERROR_MESSAGE);
	            return;
	        }

	        if (searchTerm.isEmpty()) {
	            loadAllTransactions();
	            return;
	        }

	        String baseQuery = "SELECT pt.transaction_id AS \"Transaction ID\", ca.license_plate_number AS \"License Plate\", ca.car_type AS \"Car Type\", " +
                                 "CONCAT(ps.floor_number, '-', ps.area_code, '-', ps.slot_number) AS \"Parking Slot\", " +
                                 "cu.name AS \"Customer Name\", pt.check_in_time AS \"Check-in Time\", pt.check_out_time AS \"Check-out Time\", pt.total_cost AS \"Total Cost\" " +
                                 "FROM parking_transaction pt " +
                                 "JOIN car ca ON pt.car_id = ca.car_id " +
                                 "JOIN parking_slot ps ON pt.slot_id = ps.slot_id " +	
                                 "LEFT JOIN customer cu ON ca.customer_id = cu.customer_id " +
                                 "WHERE ";

	        switch (searchBy) {
	            case "License Plate":
	                query = baseQuery + "ca.license_plate_number LIKE ? ORDER BY pt.check_in_time DESC";
	                ps = con.prepareStatement(query);
	                ps.setString(1, "%" + searchTerm + "%");
	                break;
	            case "Parking Slot":	
	                query = baseQuery + "CONCAT(ps.floor_number, '-', ps.area_code, '-', ps.slot_number) LIKE ? ORDER BY pt.check_in_time DESC";
	                ps = con.prepareStatement(query);
	                ps.setString(1, "%" + searchTerm + "%");
	                break;
	            case "Customer Name":
	                query = baseQuery + "cu.name LIKE ? ORDER BY pt.check_in_time DESC";
	                ps = con.prepareStatement(query);
	                ps.setString(1, "%" + searchTerm + "%");
	                break;
	            default:
	                loadAllTransactions();
	                return;
	        }

	        rs = ps.executeQuery();
	        table.setModel(DbUtils.resultSetToTableModel(rs));
            
            int[] columnWidths = {100, 120, 100, 100, 120, 150, 150, 80};	
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
                if (i < columnWidths.length) {	
                    table.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
                }
            }

	        if (!rs.isBeforeFirst() && rs.getRow() == 0) {
	            JOptionPane.showMessageDialog(this, "No matching transaction found.", "No Results", JOptionPane.INFORMATION_MESSAGE);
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
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
	}
}