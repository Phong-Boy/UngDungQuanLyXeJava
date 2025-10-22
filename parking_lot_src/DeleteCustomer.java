package parking_lot;

import java.awt.BorderLayout;
import java.awt.*;
import java.awt.EventQueue;

import javax.swing.border.EmptyBorder;

import java.awt.Font;
import java.awt.Image;
import java.sql.*;	
import javax.swing.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class DeleteCustomer extends JFrame {
	private JPanel contentPane;
    private Choice c1;
    private JLabel l2, l3, l4, l5, l6, l7, l8, l9;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					DeleteCustomer frame = new DeleteCustomer();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public DeleteCustomer() throws SQLException {
		setBounds(500, 220, 850, 550);
		contentPane = new JPanel();
		setContentPane(contentPane);
		contentPane.setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("icons/delete.png"));
        Image i3 = i1.getImage().getScaledInstance(300, 300,Image.SCALE_DEFAULT);
        ImageIcon i2 = new ImageIcon(i3);
        JLabel imageLabel = new JLabel(i2);
        imageLabel.setBounds(500,100,300,300);
        contentPane.add(imageLabel);
		
		JLabel lblTitle = new JLabel("DELETE CUSTOMER DETAILS");
		lblTitle.setFont(new Font("Yu Mincho", Font.PLAIN, 20));
		lblTitle.setBounds(118, 11, 300, 53);
		contentPane.add(lblTitle);
        
        JLabel lb3 = new JLabel("ID Number :");
		lb3.setBounds(35, 70, 200, 14);
		contentPane.add(lb3);
        
        c1 = new Choice();
        Conn c = new Conn();
        try{
            ResultSet rs = c.s.executeQuery("select number from customer");
            while(rs.next()){
                c1.add(rs.getString("number"));
            }
            rs.close();
        }catch(SQLException e){
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading ID Numbers: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try { if (c.getConnection() != null) c.getConnection().close(); } catch (SQLException ex) { ex.printStackTrace(); }
        }

        c1.setBounds(271, 70, 150, 30);
        contentPane.add(c1);
        
        JLabel lblId = new JLabel("Customer ID:");
		lblId.setBounds(35, 110, 200, 14);
		contentPane.add(lblId);
        
        l2 = new JLabel();
		l2.setBounds(271, 110, 200, 14);
		contentPane.add(l2);
        
        JLabel lb2 = new JLabel("ID Number :");
		lb2.setBounds(35, 150, 200, 14);
		contentPane.add(lb2);
        
        l3 = new JLabel();
		l3.setBounds(271, 150, 200, 14);
		contentPane.add(l3);
		
		JLabel lblName_1 = new JLabel("Name :");
		lblName_1.setBounds(35, 190, 200, 14);
		contentPane.add(lblName_1);
		
		l4 = new JLabel();
		l4.setBounds(271, 190, 200, 14);
		contentPane.add(l4);
        
		JLabel lblGender = new JLabel("Gender :");
		lblGender.setBounds(35, 230, 200, 14);
		contentPane.add(lblGender);
        
        l5 = new JLabel();
		l5.setBounds(271, 230, 200, 14);
		contentPane.add(l5);
        
		JLabel lblCountry = new JLabel("Country :");
		lblCountry.setBounds(35, 270, 200, 14);
		contentPane.add(lblCountry);
        
        l6 = new JLabel();
		l6.setBounds(271, 270, 200, 14);
		contentPane.add(l6);
		
		JLabel lblReserveRoomNumber = new JLabel("Permanent Address :");
		lblReserveRoomNumber.setBounds(35, 310, 200, 14);
		contentPane.add(lblReserveRoomNumber);
        
        l7 = new JLabel();
		l7.setBounds(271, 310, 200, 14);
		contentPane.add(l7);
        	
		JLabel lblCheckInStatus = new JLabel("Phone :");
		lblCheckInStatus.setBounds(35, 350, 200, 14);
		contentPane.add(lblCheckInStatus);
        
        l8 = new JLabel();
		l8.setBounds(271, 350, 200, 14);
		contentPane.add(l8);

		JLabel lblDeposite = new JLabel("Email :");
		lblDeposite.setBounds(35, 390, 200, 14);
		contentPane.add(lblDeposite);
		
		l9 = new JLabel();
		l9.setBounds(271, 390, 200, 14);
		contentPane.add(l9);

		JButton b1 = new JButton("Check");
		b1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
                loadCustomerData(); 
			}
		});
		b1.setBounds(425, 70, 80, 22);
        b1.setBackground(Color.BLACK);
        b1.setForeground(Color.WHITE);
		contentPane.add(b1);
		
		JButton btnNewButton = new JButton("Delete");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
                deleteCustomerDetails();
			}
		});
		btnNewButton.setBounds(100, 430, 120, 30);
        btnNewButton.setBackground(Color.BLACK);
        btnNewButton.setForeground(Color.WHITE);
		contentPane.add(btnNewButton);
		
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
        
        if (c1.getItemCount() > 0) {
            loadCustomerData();
        }
	}

    private void loadCustomerData() {
        String selectedIDNumber = c1.getSelectedItem();
        if (selectedIDNumber == null || selectedIDNumber.isEmpty()) {
            clearCustomerDetailsFields();
            return;
        }

        Conn c = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            c = new Conn();
            String query = "SELECT customer_id, number, name, gender, country, address, phone, email FROM customer WHERE number = ?";
            ps = c.getConnection().prepareStatement(query);
            ps.setString(1, selectedIDNumber);
            
            rs = ps.executeQuery();
            if(rs.next()){
                l2.setText(String.valueOf(rs.getInt("customer_id"))); 
                l3.setText(rs.getString("number"));     
                l4.setText(rs.getString("name"));
                l5.setText(rs.getString("gender"));
                l6.setText(rs.getString("country"));
                l7.setText(rs.getString("address"));
                l8.setText(rs.getString("phone"));
                l9.setText(rs.getString("email"));
            } else {
                clearCustomerDetailsFields();
            }
        } catch(SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error loading customer details: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            clearCustomerDetailsFields();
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

    private void clearCustomerDetailsFields() {
        l2.setText("");
        l3.setText("");
        l4.setText("");
        l5.setText("");
        l6.setText("");
        l7.setText("");
        l8.setText("");
        l9.setText("");
    }

    private void deleteCustomerDetails() {
        String selectedIDNumber = c1.getSelectedItem();
        if (selectedIDNumber == null || selectedIDNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this customer, all associated cars, and parking transactions?", 
            "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.NO_OPTION) {
            return;
        }

        Conn c = null;
        PreparedStatement psGetCustomerId = null;
        PreparedStatement psGetCarIds = null;
        PreparedStatement psDeleteTransaction = null;
        PreparedStatement psDeleteCar = null;
        PreparedStatement psDeleteCustomer = null;
        ResultSet rs = null;
        ResultSet rsCar = null;
        int customerIdToDelete = -1; 
        
        try {
            c = new Conn();
            if (c.getConnection() == null) {
                JOptionPane.showMessageDialog(this, "Failed to connect to database.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            c.getConnection().setAutoCommit(false); 
            String getCustomerIdQuery = "SELECT customer_id FROM customer WHERE number = ?";
            psGetCustomerId = c.getConnection().prepareStatement(getCustomerIdQuery);
            psGetCustomerId.setString(1, selectedIDNumber);
            rs = psGetCustomerId.executeQuery();
            
            if (rs.next()) {
                customerIdToDelete = rs.getInt("customer_id");
            } else {
                JOptionPane.showMessageDialog(null, "No customer found with ID Number: " + selectedIDNumber, "Deletion Info", JOptionPane.INFORMATION_MESSAGE);
                c.getConnection().rollback(); 
                return;
            }

            if (rs != null) rs.close();
            if (psGetCustomerId != null) psGetCustomerId.close();

            String getCarIdsQuery = "SELECT car_id FROM car WHERE customer_id = ?";
            psGetCarIds = c.getConnection().prepareStatement(getCarIdsQuery);
            psGetCarIds.setInt(1, customerIdToDelete);
            rsCar = psGetCarIds.executeQuery();

            String deleteTransactionQuery = "DELETE FROM parking_transaction WHERE car_id = ?";
            psDeleteTransaction = c.getConnection().prepareStatement(deleteTransactionQuery);
            
            int transactionsDeleted = 0;
            while(rsCar.next()) {
                int carId = rsCar.getInt("car_id");
                psDeleteTransaction.setInt(1, carId);
                transactionsDeleted += psDeleteTransaction.executeUpdate();
            }

            if (rsCar != null) rsCar.close();
            if (psGetCarIds != null) psGetCarIds.close();
            if (psDeleteTransaction != null) psDeleteTransaction.close();

            String deleteCarQuery = "DELETE FROM car WHERE customer_id = ?";
            psDeleteCar = c.getConnection().prepareStatement(deleteCarQuery);
            psDeleteCar.setInt(1, customerIdToDelete);
            int carsDeleted = psDeleteCar.executeUpdate();

            String deleteCustomerQuery = "DELETE FROM customer WHERE number = ?";
            psDeleteCustomer = c.getConnection().prepareStatement(deleteCustomerQuery);
            psDeleteCustomer.setString(1, selectedIDNumber);
            int rowsAffectedCustomer = psDeleteCustomer.executeUpdate();
            
            c.getConnection().commit(); 
            
            if (rowsAffectedCustomer > 0) {
                JOptionPane.showMessageDialog(null, 
                    "Customer details, " + carsDeleted + " associated car(s), and " + 
                    transactionsDeleted + " parking transaction(s) deleted successfully!");
            } else {
                 JOptionPane.showMessageDialog(null, "No customer found or deleted with ID Number: " + selectedIDNumber);
            }
           
            setVisible(false);

        } catch (SQLException e1) {
            try {
                if (c.getConnection() != null) c.getConnection().rollback();
            } catch (SQLException eRollback) {
                eRollback.printStackTrace();
            }
            e1.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error deleting customer: " + e1.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rs != null) rs.close();
                if (rsCar != null) rsCar.close();
                if (psGetCustomerId != null) psGetCustomerId.close();
                if (psGetCarIds != null) psGetCarIds.close();
                if (psDeleteTransaction != null) psDeleteTransaction.close();
                if (psDeleteCar != null) psDeleteCar.close();
                if (psDeleteCustomer != null) psDeleteCustomer.close();
                if (c != null && c.getConnection() != null) {
                    c.getConnection().setAutoCommit(true); 
                    c.getConnection().close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}