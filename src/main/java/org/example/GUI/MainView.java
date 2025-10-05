package org.example.GUI;

import javax.swing.*;
import java.awt.*;

/**
 * The main application window for the Orders Management System.
 * Provides navigation buttons to access client, product, and order management views.
 */
public class MainView extends JFrame {

    /**
     * Constructs the main window and initializes the UI components.
     */
    public MainView() {
        JPanel menu = new JPanel();
        menu.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10)); // horizontal spacing

        JButton clientBTN = new JButton("CLIENTS");
        clientBTN.setPreferredSize(new Dimension(120, 100));
        clientBTN.addActionListener(e -> new ClientView());

        JButton productBTN = new JButton("PRODUCTS");
        productBTN.setPreferredSize(new Dimension(120, 100));
        productBTN.addActionListener(e -> new ProductView());

        JButton orderBTN = new JButton("ORDERS");
        orderBTN.setPreferredSize(new Dimension(120, 100));
        orderBTN.addActionListener(e -> new OrderView());

        menu.add(clientBTN);
        menu.add(productBTN);
        menu.add(orderBTN);

        add(menu, BorderLayout.CENTER);
    }
}
//        setTitle("ORDERS MANAGEMENT");
//        setSize(800, 600);
//        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        setLayout(new BorderLayout());
//
//        JLabel titleLabel = new JLabel("Orders management system", SwingConstants.CENTER);
//        add(titleLabel, BorderLayout.NORTH);
//
//        JPanel menu = new JPanel(new GridLayout(1, 10, 10, 10));
//
//        JButton clientBTN = new JButton("CLIENTS");
//        clientBTN.setPreferredSize(new Dimension(100, 30));
//        clientBTN.addActionListener(e -> new ClientView());
//
//        JButton productBTN = new JButton("PRODUCTS");
//        clientBTN.setPreferredSize(new Dimension(10, 30));
//        productBTN.addActionListener(e -> new ProductView());
//
//        JButton orderBTN = new JButton("ORDERS");
//        clientBTN.setPreferredSize(new Dimension(10, 30));
//        orderBTN.addActionListener(e -> new OrderView());
//
//        menu.add(clientBTN);
//        menu.add(productBTN);
//        menu.add(orderBTN);
//
//        add(menu, BorderLayout.CENTER);
//
//        setLocationRelativeTo(null);
//        setVisible(true);
    //}
//}
