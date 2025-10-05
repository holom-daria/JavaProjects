package org.example.GUI;

import org.example.BusinessLogic.ClientBLL;
import org.example.BusinessLogic.OrderBLL;
import org.example.BusinessLogic.ProductBLL;
import org.example.DataModel.Client;
import org.example.DataModel.Order;
import org.example.DataModel.Product;
import org.example.Reflection.Reflection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * {@code OrderView} is a graphical user interface class for managing orders.
 * It allows users to create orders by selecting clients and products, specifying a quantity,
 * and viewing all placed orders in a table format.
 * <p>
 * This class utilizes business logic classes to interact with the database,
 * and Java Reflection to dynamically generate table data.
 * </p>
 *
 * <p><b>Features:</b></p>
 * <ul>
 *     <li>Create orders by selecting a client, product, and quantity</li>
 *     <li>View all existing orders in a dynamic table</li>
 *     <li>Refresh the view to see updated data</li>
 * </ul>
 *
 * @author
 */
public class OrderView extends JFrame {
    private final ClientBLL clientBLL;
    private final ProductBLL productBLL;
    private final OrderBLL orderBLL;
    private JTabbedPane tabbedPane;

    /**
     * Constructs a new {@code OrderView} window and initializes the user interface.
     */
    public OrderView() {
        clientBLL = new ClientBLL();
        productBLL = new ProductBLL();
        orderBLL = new OrderBLL();
        initializeUI();
    }

    /**
     * Initializes the main user interface layout and components.
     */
    private void initializeUI() {
        setTitle("Order management");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        JPanel orderPanel = createOrderPanel();
        tabbedPane.addTab("CREATE ORDER", orderPanel);

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    /**
     * Creates the "CREATE ORDER" tab panel for placing new orders.
     *
     * @return the panel used for creating an order
     */
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JComboBox<Client> clientsComboBox = new JComboBox<>();
        panel.add(new JLabel("clients"));
        panel.add(clientsComboBox);

        JComboBox<Product> productsComboBox = new JComboBox<>();
        panel.add(new JLabel("products"));
        panel.add(productsComboBox);

        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        panel.add(new JLabel("quantity"));
        panel.add(quantitySpinner);

        JButton createButton = new JButton("CREATE ORDER");
        createButton.addActionListener(e -> createOrder(clientsComboBox, productsComboBox, quantitySpinner));
        panel.add(createButton);

        JButton viewButton = new JButton("VIEW ORDERS");
        viewButton.addActionListener(e -> showOrdersTab());
        panel.add(viewButton);

        populateClientsAndProducts(clientsComboBox, productsComboBox);

        return panel;
    }

    /**
     * Displays the "VIEW ORDERS" tab by refreshing or adding it to the tab pane.
     */
    private void showOrdersTab() {
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            if ("VIEW ORDERS".equals(tabbedPane.getTitleAt(i))) {
                tabbedPane.remove(i);
                break;
            }
        }
        JPanel viewOrdersPanel = createViewOrdersPanel();
        tabbedPane.addTab("VIEW ORDERS", viewOrdersPanel);
        tabbedPane.setSelectedIndex(tabbedPane.getTabCount() - 1);
    }

    /**
     * Creates the panel used to display all existing orders in a table.
     *
     * @return the panel with a scrollable table and refresh button
     */
    private JPanel createViewOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columnNames = Reflection.getPropertyNames(Order.class);
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable ordersTable = new JTable(tableModel);
        ordersTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(ordersTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = new JButton("REFRESH");
        refreshButton.addActionListener(e -> refreshOrdersTable(tableModel));
        panel.add(refreshButton, BorderLayout.SOUTH);

        refreshOrdersTable(tableModel);

        return panel;
    }

    /**
     * Refreshes the order table with the most current data from the database.
     *
     * @param tableModel the table model to be updated with new data
     */
    private void refreshOrdersTable(DefaultTableModel tableModel) {
        tableModel.setRowCount(0);
        List<Order> orders = orderBLL.findAllOrders();
        for (Order order : orders) {
            try {
                tableModel.addRow(Reflection.getPropertyValues(order));
            } catch (IllegalAccessException ex) {
                JOptionPane.showMessageDialog(this,
                        "ERROR " + ex.getMessage());
            }
        }
    }

    /**
     * Loads the client and product lists from the database into the respective combo boxes.
     *
     * @param clients the client combo box to populate
     * @param products the product combo box to populate
     */
    private void populateClientsAndProducts(JComboBox<Client> clients, JComboBox<Product> products) {
        SwingUtilities.invokeLater(() -> {
            clients.removeAllItems();
            products.removeAllItems();

            clients.addItem(null);
            products.addItem(null);

            List<Client> clientList = clientBLL.allclients();
            clientList.forEach(clients::addItem);

            List<Product> productList = productBLL.allprod();
            productList.forEach(products::addItem);
        });
    }

    /**
     * Validates user input and attempts to create a new order.
     *
     * @param clients the selected client combo box
     * @param products the selected product combo box
     * @param quantity the spinner representing quantity to order
     */
    private void createOrder(JComboBox<Client> clients, JComboBox<Product> products, JSpinner quantity) {
        Client selectedClient = (Client) clients.getSelectedItem();
        Product selectedProduct = (Product) products.getSelectedItem();
        int orderQuantity = (Integer) quantity.getValue();

        if (selectedClient == null || selectedProduct == null) {
            JOptionPane.showMessageDialog(this, "select client and product");
            return;
        }

        if (orderQuantity <= 0) {
            JOptionPane.showMessageDialog(this, "quantity must be >= 0");
            return;
        }

        if (orderQuantity > selectedProduct.getStock()) {
            JOptionPane.showMessageDialog(this,
                    "stock is " + selectedProduct.getStock() + "  Quantity must be <= stock");
            return;
        }

        try {
            Order order = new Order(selectedClient, selectedProduct, orderQuantity);
            orderBLL.placeOrder(order);
            JOptionPane.showMessageDialog(this, "order created");

            populateClientsAndProducts(clients, products);
            quantity.setValue(1);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "ERROR creating order: " + ex.getMessage());
        }
    }
}
