package parking_lot;

import java.awt.*;
import java.awt.event.*;

import javax.swing.*;

import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.border.Border;

public class About extends JFrame implements ActionListener {

    JButton b1;
    JLabel l1;
    Font f, f1, f2;
    TextArea t1;
    String s;

    public About() {

        setLayout(null);
        JButton b1 = new JButton("Exit");
        add(b1);
        b1.setBounds(180, 430, 120, 20);
        b1.addActionListener(this);

        Font f = new Font("RALEWAY", Font.BOLD, 180);
        setFont(f);

        s = "                     About Our Parking Lot System                     \n "
                + "\nOur Parking Lot Management System is an online application designed to "
                + "streamline car parking operations. It provides a user-friendly interface for "
                + "customers to check-in and check-out their vehicles, view parking availability, "
                + "and manage their parking history. For administrators, it offers comprehensive "
                + "tools to monitor parking slots, manage customer records, and track transactions.\n\n"
                + "This system aims to enhance efficiency, reduce manual errors, and provide a "
                + "seamless parking experience for both users and management. Key features include:\n"
                + "- Real-time parking slot availability updates.\n"
                + "- Automated check-in and check-out processes.\n"
                + "- Flexible parking fee calculation based on duration.\n"
                + "- Dedicated customer and walk-in car management.\n"
                + "- Transaction logging for comprehensive record-keeping.\n\n"
                + "Built with a focus on ease of use and reliability, our system ensures "
                + "that parking operations are smooth, secure, and accessible 24/7."
                ;

        TextArea t1 = new TextArea(s, 10, 40, Scrollbar.VERTICAL);
        t1.setEditable(false);
        t1.setBounds(20, 100, 450, 300);

        add(t1);

        Font f1 = new Font("RALEWAY", Font.BOLD, 16);
        t1.setFont(f1);

        Container contentPane = this.getContentPane();
        t1 = new TextArea();

        JLabel l1 = new JLabel("About Project");
        add(l1);
        l1.setBounds(170, 10, 180, 80);
        l1.setForeground(Color.red);

        Font f2 = new Font("RALEWAY", Font.BOLD, 20);
        l1.setFont(f2);

        setBounds(700, 220, 500, 550);

        setLayout(null);
        setVisible(true);
        
    }

    public void actionPerformed(ActionEvent e) {
        dispose();
    }

    public static void main(String args[]) {
        new About().setVisible(true);
    }

}