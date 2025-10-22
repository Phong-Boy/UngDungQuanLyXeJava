package parking_lot;

import java.awt.*;
import javax.swing.*;
import java.sql.*;	
import net.proteanit.sql.DbUtils;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.border.EmptyBorder;

public class ViewParkingStatus extends JFrame {
	private JPanel contentPane;
	private JTable table;
    private JTextField searchField;
    private JComboBox<String> searchByComboBox;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					ViewParkingStatus frame = new ViewParkingStatus();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public ViewParkingStatus() throws SQLException {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(500, 220, 1100, 680);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		table = new JTable();
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBounds(0, 70, 1085, 320);
		contentPane.add(scrollPane);
		
		JLabel searchLabel = new JLabel("Search by:");
		searchLabel.setBounds(10, 15, 80, 25);
		contentPane.add(searchLabel);

		searchByComboBox = new JComboBox<>(new String[]{"License Plate", "Parking Slot", "Status"}); 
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
				loadParkingStatus();
			}
		});
		btnRefresh.setBounds(530, 15, 90, 25);
		btnRefresh.setBackground(Color.BLACK);
		btnRefresh.setForeground(Color.WHITE);
		contentPane.add(btnRefresh);

		String[] columnHeaders = {"Transaction ID", "License Plate", "Car Type", "Brand", "Customer Name", "Parking Slot", "Check-in Time", "Status"};
		int[] columnWidths = {100, 120, 100, 100, 120, 100, 150, 80}; 

		int currentX = 5;
		int labelY = 45;
		int labelHeight = 14;

		for (int i = 0; i < columnHeaders.length; i++) {
		    JLabel label = new JLabel(columnHeaders[i]);
		    label.setBounds(currentX, labelY, columnWidths[i], labelHeight);
		    contentPane.add(label);
		    currentX += columnWidths[i] + 5;
		}
		
		JButton btnBack = new JButton("Back");
		btnBack.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				setVisible(false);
			}
		});
		btnBack.setBounds(465, 400, 120, 30);
		btnBack.setBackground(Color.BLACK);
		btnBack.setForeground(Color.WHITE);
		contentPane.add(btnBack);
		
		getContentPane().setBackground(Color.WHITE);
        setLocationRelativeTo(null);

        loadParkingStatus();
	}

	private void loadParkingStatus() {
        Conn c = null;
        Connection con = null;
        Statement s = null;
        ResultSet rs = null;
		try {
            c = new Conn();
            con = c.getConnection();
            s = con.createStatement();
			String displaySql = "SELECT pt.transaction_id, ca.license_plate_number, ca.car_type, ca.brand, cu.name AS customer_name, " +
                                "CONCAT(ps.floor_number, '-', ps.area_code, '-', ps.slot_number) AS parking_slot, " + 
                                "pt.check_in_time, " +
                                "(CASE WHEN pt.check_out_time IS NULL THEN 'Parked' ELSE 'Checked-Out' END) AS status " +
                                "FROM parking_transaction pt " +
                                "JOIN car ca ON pt.car_id = ca.car_id " +
                                "JOIN parking_slot ps ON pt.slot_id = ps.slot_id " + 
                                "LEFT JOIN customer cu ON ca.customer_id = cu.customer_id " +
                                "ORDER BY pt.check_in_time DESC";
			rs = s.executeQuery(displaySql);
			table.setModel(DbUtils.resultSetToTableModel(rs));
			
			table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
			
			int[] columnWidths = {100, 120, 100, 100, 120, 100, 150, 80}; 

			for (int i = 0; i < columnWidths.length; i++) {
				if (i < table.getColumnModel().getColumnCount()) {
					table.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
				}
			}
		} catch (Exception e1) {
			e1.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error loading parking status: " + e1.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
	            loadParkingStatus();
	            return;
	        }

	        String baseQuery = "SELECT pt.transaction_id, ca.license_plate_number, ca.car_type, ca.brand, cu.name AS customer_name, " +
                               "CONCAT(ps.floor_number, '-', ps.area_code, '-', ps.slot_number) AS parking_slot, " + 
                               "pt.check_in_time, " +
                               "(CASE WHEN pt.check_out_time IS NULL THEN 'Parked' ELSE 'Checked-Out' END) AS status " +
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
	            case "Status":
	                query = baseQuery + "(CASE WHEN pt.check_out_time IS NULL THEN 'Parked' ELSE 'Checked-Out' END) LIKE ? ORDER BY pt.check_in_time DESC";
	                ps = con.prepareStatement(query);
	                ps.setString(1, "%" + searchTerm + "%");
	                break;
	            default:
	                loadParkingStatus();
	                return;
	        }

	        rs = ps.executeQuery();
	        table.setModel(DbUtils.resultSetToTableModel(rs));
            
            int[] columnWidths = {100, 120, 100, 100, 120, 100, 150, 80}; 
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            for (int i = 0; i < columnWidths.length; i++) {
				if (i < table.getColumnModel().getColumnCount()) {
                	table.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
				}
            }

	        if (!rs.isBeforeFirst() && rs.getRow() == 0) {
	            JOptionPane.showMessageDialog(this, "No matching parking record found.", "No Results", JOptionPane.INFORMATION_MESSAGE);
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