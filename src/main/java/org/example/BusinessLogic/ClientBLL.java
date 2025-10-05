package org.example.BusinessLogic;

import org.example.DataAccess.ClientDAO;
import org.example.DataAccess.OrderDAO;
import org.example.DataModel.Client;
import java.util.List;

/**
 * Business Logic Layer for Client operations.
 * Handles business rules and operations related to clients.
 */
public class ClientBLL {
    private final ClientDAO clientDAO;

    /**
     * Constructs a new ClientBLL instance.
     */
    public ClientBLL() {
        this.clientDAO = new ClientDAO();
    }

    /**
     * Retrieves a client by their ID.
     *
     * @param id The ID of the client to find
     * @return The found client, or null if not found
     */
    public Client clientbyid(int id) {
        return clientDAO.findbyid(id);
    }

    /**
     * Retrieves all clients.
     *
     * @return List of all clients
     */
    public List<Client> allclients() {
        return clientDAO.findall();
    }

    /**
     * Inserts a new client.
     *
     * @param client The client to insert
     * @return The inserted client with generated ID
     */
    public Client insertClient(Client client) {
        return clientDAO.insert(client);
    }

    /**
     * Updates an existing client.
     *
     * @param client The client with updated information
     * @return The updated client
     */
    public Client updateClient(Client client) {
        return clientDAO.update(client);
    }

    /**
     * Deletes a client by ID.
     *
     * @param id The ID of the client to delete
     * @param deleteOrders Whether to also delete associated orders
     * @return true if deletion was successful, false otherwise
     * @throws IllegalStateException if client has orders and deleteOrders is false
     */
    public boolean deleteClient(int id, boolean deleteOrders) {
        OrderDAO orderDAO = new OrderDAO();

        if (deleteOrders) {
            orderDAO.deleteorderforClient(id);
        } else if (!orderDAO.orderByclientid(id).isEmpty()) {
            throw new IllegalStateException("client has existing orders");
        }

        return clientDAO.delete(id);
    }

    /**
     * Finds clients by name.
     *
     * @param name The name to search for
     * @return List of clients with matching name
     */
    public List<Client> clientbyname(String name) {
        return clientDAO.clientbyname(name);
    }
}