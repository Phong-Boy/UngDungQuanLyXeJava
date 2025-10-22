package parking_lot;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class Payment extends JFrame {

    public Payment() {
        setTitle("Payment");
        setLayout(null);
        setBounds(600, 220, 450, 550); 

        JLabel titleLabel = new JLabel("Pay the payment");
        titleLabel.setFont(new Font("Raleway", Font.BOLD, 30));
        titleLabel.setBounds(105, 20, 300, 35); 
        add(titleLabel);

        JButton payButton = new JButton("Pay");
        payButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null, "Paid successfully!");
                setVisible(false);
            }
        });
        payButton.setBounds(120, 65, 80, 30); 
        add(payButton);

        JButton backButton = new JButton("Back");
        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        });
        backButton.setBounds(220, 65, 80, 30);
        add(backButton);

        ImageIcon i7 = new ImageIcon(ClassLoader.getSystemResource("icons/paytm.png"));
        if (i7.getImageLoadStatus() == java.awt.MediaTracker.ERRORED) {
            JOptionPane.showMessageDialog(this, "Error loading QR code image: icons/paytm.png", "Image Load Error", JOptionPane.ERROR_MESSAGE);
        }
        Image i8 = i7.getImage().getScaledInstance(300, 300, Image.SCALE_DEFAULT);
        ImageIcon i9 = new ImageIcon(i8);
        JLabel qrCodeLabel = new JLabel(i9);
        qrCodeLabel.setBounds(105, 120, 300, 300); 
        add(qrCodeLabel);


        getContentPane().setBackground(Color.WHITE);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
        setLocationRelativeTo(null); 
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Payment());
    }
}