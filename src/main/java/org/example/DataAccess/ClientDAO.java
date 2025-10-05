package org.example.DataAccess;

import org.example.DataModel.Client;
import java.util.List;
import java.util.stream.Collectors;
/**
 * Data Access Object for managing {@link Client} records.
 * Extends {@link AbstractDAO} for generic CRUD operations.
 */
public class ClientDAO extends AbstractDAO<Client> {

    /**
     * Retrieves all clients with the specified name (case-insensitive).
     *
     * @param name the name to filter by
     * @return a list of matching {@link Client} records
     */
    public List<Client> clientbyname(String name) {

        return findall().stream()
                .filter(client -> client.getName().equalsIgnoreCase(name))
                .collect(Collectors.toList());
    }
}