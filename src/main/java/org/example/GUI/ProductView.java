package org.example.GUI;

import org.example.BusinessLogic.ProductBLL;
import org.example.DataAccess.OrderDAO;
import org.example.DataModel.Order;
import org.example.DataModel.Product;
import org.example.Reflection.Reflection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * {@code ProductView} is a graphical user interface class used for managing products.
 * <p>
 * This view enables users to add, edit, delete, and view products.
 * It also handles cases where a product is associated with orders and provides appropriate deletion options.
 * </p>
 *
 * <p><b>Features:</b></p>
 * <ul>
 *     <li>View all products in a table</li>
 *     <li>Add new products</li>
 *     <li>Edit existing products</li>
 *     <li>Delete products (with or without associated orders)</li>
 * </ul>
 *
 * @author
 */
public class ProductView extends JFrame {
    private final ProductBLL productBLL;
    private JTable table;
    private DefaultTableModel tableModel;

    /**
     * Constructs the ProductView window and initializes the interface.
     */
    public ProductView() {
        productBLL = new ProductBLL();
        initializeUI();
    }

    /**
     * Initializes the user interface for the product management window.
     */
    private void initializeUI() {
        setTitle("Product management");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addButton = new JButton("ADD PRODUCT");
        JButton editButton = new JButton("EDIT PRODUCT");
        JButton deleteButton = new JButton("DELETE PRODUCT");

        buttonsPanel.add(addButton);
        buttonsPanel.add(editButton);
        buttonsPanel.add(deleteButton);

        String[] columnNames = Reflection.getPropertyNames(Product.class);
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buttonsPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);


        refreshTable();


        addButton.addActionListener(e -> {
            showProductDialog(null);
            refreshTable();
        });

        editButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                Product product = productBLL.prodbyid(id);
                showProductDialog(product);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "select a product to edit");
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                try {
                    List<Order> productOrders = new OrderDAO().ordersbyid(id);
                    if (!productOrders.isEmpty()) {
                        Object[] options = {"delete product and its orders", "delete only the product", "cancel"};
                        int choice = JOptionPane.showOptionDialog(this,
                                "this product has " + productOrders.size() + " order/s",
                                "has orders",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.WARNING_MESSAGE,
                                null,
                                options,
                                options[1]);

                        if (choice == 0) {
                            if (productBLL.deleteprod(id, true)) {
                                refreshTable();
                                JOptionPane.showMessageDialog(this,
                                        "product and its orders deleted ");
                            }
                        } else if (choice == 1) {
                            if (productBLL.deleteprod(id, false)) {
                                refreshTable();
                                JOptionPane.showMessageDialog(this, "product deleted");
                            }
                        }

                    } else {
                        if (productBLL.deleteprod(id, false)) {
                            refreshTable();
                            JOptionPane.showMessageDialog(this, "product deleted successfully");
                        }
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "ERROR " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "select a product to delete");
            }
        });

        setVisible(true);
    }

    /**
     * Refreshes the product table with the latest data from the database.
     */
    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Product> products = productBLL.allprod();
        for (Product product : products) {
            try {
                tableModel.addRow(Reflection.getPropertyValues(product));
            } catch (IllegalAccessException e) {
                JOptionPane.showMessageDialog(this, "ERROR loading product data");
            }
        }
    }

    /**
     * Displays a dialog for adding a new product or editing an existing one.
     *
     * @param product the product to edit; if {@code null}, a new product will be added
     */
    private void showProductDialog(Product product) {
        boolean isNew = product == null;
        JDialog dialog = new JDialog(this, isNew ? "ADD PRODUCT" : "EDIT PRODUCT", true);
        dialog.setSize(400, 300);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();

        if (!isNew) {
            nameField.setText(product.getName());
            priceField.setText(String.valueOf(product.getPrice()));
            stockField.setText(String.valueOf(product.getStock()));
        }

        dialog.add(new JLabel("name"));
        dialog.add(nameField);
        dialog.add(new JLabel("price"));
        dialog.add(priceField);
        dialog.add(new JLabel("stock"));
        dialog.add(stockField);

        JButton saveButton = new JButton("SAVE");
        saveButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                int price = Integer.parseInt(priceField.getText().trim());
                int stock = Integer.parseInt(stockField.getText().trim());

                if (name.isEmpty() || price < 0 || stock < 0) {
                    JOptionPane.showMessageDialog(dialog, "price and stock must be >= 0");
                    return;
                }

                if (isNew) {
                    Product newProduct = new Product(0, name, price, stock);
                    productBLL.insertprod(newProduct);
                } else {
                    product.setName(name);
                    product.setPrice(price);
                    product.setStock(stock);
                    productBLL.updateprod(product);
                }
                refreshTable();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "invalid input");
            }
        });

        dialog.add(saveButton);
        dialog.setVisible(true);
    }
}
