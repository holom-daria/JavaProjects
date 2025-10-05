package org.example.GUI;

import org.example.BusinessLogic.ClientBLL;
import org.example.DataAccess.OrderDAO;
import org.example.DataModel.Client;
import org.example.DataModel.Order;
import org.example.Reflection.Reflection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * GUI view for managing clients in the system.
 * Supports adding, editing, and deleting clients, including confirmation when clients have orders.
 */
class ClientView extends JFrame {
    private ClientBLL clientBLL;
    private JTable table;
    private DefaultTableModel tableModel;

    /**
     * Constructs the client view and initializes the UI.
     */
    public ClientView() {
        clientBLL = new ClientBLL();
        initializeUI();
    }

    /**
     * Initializes the UI components and layout.
     */
    private void initializeUI() {
        setTitle("Client management");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        JPanel btnpanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnpanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addbtn = new JButton("ADD CLIENT");
        JButton editbtn = new JButton("EDIT CLIENT");
        JButton deletebtn = new JButton("DELETE CLIENT");

        btnpanel.add(addbtn);
        btnpanel.add(editbtn);
        btnpanel.add(deletebtn);

        String[] columns = Reflection.getPropertyNames(Client.class);
        tableModel = new DefaultTableModel(columns, 0) {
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

        add(btnpanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        refreshTable();

        addbtn.addActionListener(e -> {
            showClientDialog(null);
            refreshTable();
        });

        editbtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                Client client = clientBLL.clientbyid(id);
                showClientDialog(client);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "select a client to edit");
            }
        });

        deletebtn.addActionListener(e -> handleDeleteClient());

        setVisible(true);
    }

    /**
     * Refreshes the client table with up-to-date data.
     */
    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Client> clients = clientBLL.allclients();
        for (Client client : clients) {
            try {
                tableModel.addRow(Reflection.getPropertyValues(client));
            } catch (IllegalAccessException e) {
                JOptionPane.showMessageDialog(this, "ERROR loading client data");
            }
        }
    }

    /**
     * Shows a dialog for adding or editing a client.
     *
     * @param client The client to edit, or null to add a new one.
     */
    private void showClientDialog(Client client) {
        boolean isNew = client == null;
        JDialog dialog = new JDialog(this, isNew ? "ADD CLIENT" : "EDIT CLIENT", true);
        dialog.setSize(400, 300);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField addressField = new JTextField();

        if (!isNew) {
            nameField.setText(client.getName());
            emailField.setText(client.getEmail());
            addressField.setText(client.getAddress());
        }

        dialog.add(new JLabel("Name"));
        dialog.add(nameField);
        dialog.add(new JLabel("Email"));
        dialog.add(emailField);
        dialog.add(new JLabel("Address"));
        dialog.add(addressField);

        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String address = addressField.getText().trim();

            if (name.isEmpty() || email.isEmpty() || address.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, " complete all fields!");
                return;
            }

            if (isNew) {
                Client newClient = new Client(0, name, email, address);
                clientBLL.insertClient(newClient);
            } else {
                client.setName(name);
                client.setEmail(email);
                client.setAddress(address);
                clientBLL.updateClient(client);
            }

            refreshTable();
            dialog.dispose();
        });

        dialog.add(saveButton);
        dialog.setVisible(true);
    }

    /**
     * Handles client deletion with order-checking logic and confirmation dialogs.
     */
    private void handleDeleteClient() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            try {
                List<Order> clientOrders = new OrderDAO().orderByclientid(id);

                if (!clientOrders.isEmpty()) {
                    Object[] options = {"delete client and their orders", "cancel"};
                    int choice = JOptionPane.showOptionDialog(this,
                            "This client has " + clientOrders.size() + " order(s)",
                            "Client Has Orders",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.WARNING_MESSAGE,
                            null,
                            options,
                            options[1]);

                    if (choice == 0 && clientBLL.deleteClient(id, true)) {
                        refreshTable();
                        JOptionPane.showMessageDialog(this, "client and their orders deleted ");
                    }

                } else if (clientBLL.deleteClient(id, false)) {
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "client deleted");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "ERROR  " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "select a client to delete");
        }
    }
}
