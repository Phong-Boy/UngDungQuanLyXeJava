package parking_lot;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;

public class Home extends JFrame {
    String username;

    public static void main(String[] args) {
        new Home("").setVisible(true);
    }

    public Home(String username) {
        super("Parking System");
        this.username = username;
        setLayout(null);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;

        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("icons/home.jpg"));
        Image i2 = i1.getImage().getScaledInstance(screenWidth, screenHeight, Image.SCALE_SMOOTH);
        ImageIcon i3 = new ImageIcon(i2);
        JLabel NewLabel = new JLabel(i3);
        NewLabel.setBounds(0, 0, screenWidth, screenHeight);
        add(NewLabel);

        JLabel l1 = new JLabel("Parking Lot");
        l1.setForeground(Color.WHITE);
        l1.setFont(new Font("Tahoma", Font.PLAIN, 55));
        int labelWidth = 600;
        l1.setBounds((screenWidth - labelWidth) / 2, 60, labelWidth, 100);
        NewLabel.add(l1);

        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        JMenu m1 = new JMenu("CUSTOMER");
        m1.setForeground(Color.BLUE);
        menuBar.add(m1);

        JMenuItem mi1 = new JMenuItem("ADD CUSTOMER");
        m1.add(mi1);

        JMenuItem mi2 = new JMenuItem("UPDATE CUSTOMER DETAIL");
        m1.add(mi2);

        JMenuItem mi3 = new JMenuItem("VIEW CUSTOMER DETAILS");
        m1.add(mi3);

        JMenuItem mi4 = new JMenuItem("DELETE CUSTOMER DETAILS");
        m1.add(mi4);

        mi1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new AddCustomer(username).setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        mi2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new UpdateCustomer().setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        mi3.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new ViewCustomer().setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        mi4.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new DeleteCustomer().setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        JMenu m_car = new JMenu("CAR");
        m_car.setForeground(Color.RED);
        menuBar.add(m_car);

        JMenuItem mi_viewCar = new JMenuItem("VIEW CAR DETAILS");
        m_car.add(mi_viewCar);

        JMenuItem mi_updateCar = new JMenuItem("UPDATE CAR DETAIL");
        m_car.add(mi_updateCar);

        JMenuItem mi_deleteCar = new JMenuItem("DELETE CAR");
        m_car.add(mi_deleteCar);

        mi_viewCar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new ViewCar().setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        mi_updateCar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new UpdateCar().setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        mi_deleteCar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new DeleteCar().setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        JMenu m_parking = new JMenu("PARKING");
        m_parking.setForeground(Color.BLUE);
        menuBar.add(m_parking);

        JMenuItem mi_checkIn = new JMenuItem("CHECK-IN CAR");
        m_parking.add(mi_checkIn);

        JMenuItem mi_checkOut = new JMenuItem("CHECK-OUT CAR");
        m_parking.add(mi_checkOut);

        JMenuItem mi_viewParking = new JMenuItem("VIEW PARKING STATUS");
        m_parking.add(mi_viewParking);

        JMenuItem mi_viewTransactions = new JMenuItem("VIEW TRANSACTIONS");
        m_parking.add(mi_viewTransactions);

        JMenuItem mi_viewParkingMap = new JMenuItem("VIEW PARKING MAP");
        m_parking.add(mi_viewParkingMap);

        mi_checkIn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new AddCarInfo(-1).setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        mi_checkOut.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new CheckOutCar().setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        mi_viewParking.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new ViewParkingStatus().setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });
        
        mi_viewTransactions.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new ViewParkingTransactions().setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        mi_viewParkingMap.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    new ParkingMapViewer().setVisible(true);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        JMenu m9 = new JMenu("BILL"); 
        m9.setForeground(Color.RED);
        menuBar.add(m9);

        JMenuItem mi_paymentHistory = new JMenuItem("PAYMENT HISTORY"); 
        m9.add(mi_paymentHistory);

        mi_paymentHistory.addActionListener(new ActionListener() { 
            public void actionPerformed(ActionEvent ae) {
                try {
                    new ViewPaymentHistory().setVisible(true); 
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        JMenu m5 = new JMenu("PAYMENT");
        m5.setForeground(Color.BLUE);
        menuBar.add(m5);

        JMenuItem mi12 = new JMenuItem("PAY THE PAYTM");
        m5.add(mi12);

        mi12.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                new Payment().setVisible(true);
            }
        });

        JMenu m6 = new JMenu("UTILITY");
        m6.setForeground(Color.RED);
        menuBar.add(m6);

        JMenuItem mi13 = new JMenuItem("NOTEPAD");
        m6.add(mi13);

        JMenuItem mi14 = new JMenuItem("CALCULATOR");
        m6.add(mi14);

        mi13.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    Runtime.getRuntime().exec("notepad.exe");
                }
                catch (Exception e) { e.printStackTrace(); }
            }
        });

        mi14.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    Runtime.getRuntime().exec("calc.exe");
                }
                catch (Exception e) { e.printStackTrace(); }
            }
        });

        JMenu m7 = new JMenu("ABOUT");
        m7.setForeground(Color.BLUE);
        menuBar.add(m7);

        JMenuItem mi15 = new JMenuItem("ABOUT");
        m7.add(mi15);

        mi15.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                new About().setVisible(true);
            }
        });

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);
    }
}