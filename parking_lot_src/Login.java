package parking_lot;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class Login extends JFrame implements ActionListener {

    private JTextField textField;
    private JPasswordField passwordField;
    private JButton b1, b2, b3;

    public Login() {
        getContentPane().setBackground(Color.WHITE);
        setLayout(null);

        ImageIcon c1 = new ImageIcon(ClassLoader.getSystemResource("icons/login.jpg"));
        Image i1 = c1.getImage().getScaledInstance(700, 450, Image.SCALE_DEFAULT); 
        ImageIcon i2 = new ImageIcon(i1);

        JLabel l6 = new JLabel(i2);
        l6.setBounds(0, 0, 700, 450); 
        add(l6);

        setSize(700, 450);
        setLocationRelativeTo(null);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(null); 
        inputPanel.setBackground(new Color(255, 255, 255, 180)); 
        int inputPanelX = (700 - 300) / 2; 
        inputPanel.setBounds(inputPanelX, 100, 300, 150);
        l6.add(inputPanel);

        JLabel l1 = new JLabel("Username:");
        l1.setBounds(30, 20, 100, 24); 
        l1.setForeground(Color.BLACK);
        l1.setFont(new Font("Tahoma", Font.BOLD, 14));
        inputPanel.add(l1);

        textField = new JTextField();
        textField.setBounds(130, 20, 157, 20); 
        inputPanel.add(textField);

        JLabel l2 = new JLabel("Password:");
        l2.setBounds(30, 60, 100, 24); 
        l2.setForeground(Color.BLACK);
        l2.setFont(new Font("Tahoma", Font.BOLD, 14));
        inputPanel.add(l2);

        passwordField = new JPasswordField();
        passwordField.setBounds(130, 60, 157, 20); 
        inputPanel.add(passwordField);


        int buttonWidth = 113;
        int gap = 20; 
        int totalLoginSignUpWidth = (buttonWidth * 2) + gap; 

        int loginButtonX = (700 - totalLoginSignUpWidth) / 2; // (700 - 246) / 2 = 227

        b1 = new JButton("Login");
        b1.addActionListener(this);
        b1.setForeground(new Color(46, 139, 87));
        b1.setBackground(new Color(176, 224, 230));
        b1.setBounds(loginButtonX, 265, buttonWidth, 25); 
        l6.add(b1);

        b2 = new JButton("SignUp");
        b2.addActionListener(this);
        b2.setForeground(new Color(139, 69, 19));
        b2.setBackground(new Color(255, 235, 205));
        b2.setBounds(loginButtonX + buttonWidth + gap, 265, buttonWidth, 25); 
        l6.add(b2);

        int forgotPasswordWidth = 179;
        int forgotPasswordX = (700 - forgotPasswordWidth) / 2; 

        b3 = new JButton("Forgot Password");
        b3.addActionListener(this);
        b3.setForeground(new Color(205, 92, 92));
        b3.setBackground(new Color(253, 245, 230));
        b3.setBounds(forgotPasswordX, 305, forgotPasswordWidth, 25); 
        l6.add(b3);

        setTitle("Parking Lot - Login");
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == b1) {
            try {
                Conn con = new Conn(); 
                String sql = "select * from account where username=? and password=?";
                PreparedStatement st = con.c.prepareStatement(sql);

                st.setString(1, textField.getText());
                st.setString(2, passwordField.getText());

                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    this.setVisible(false);
                    new Home(textField.getText()).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid Login or Password!");
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Database Error: " + e.getMessage());
            }
        } else if (ae.getSource() == b2) {
            setVisible(false);
            Signup su = new Signup();
            su.setVisible(true);
        } else if (ae.getSource() == b3) {
            setVisible(false);
            ForgotPassword forgot = new ForgotPassword();
            forgot.setVisible(true);
        }
    }

    public static void main(String[] args) {
        new Login();
    }
}