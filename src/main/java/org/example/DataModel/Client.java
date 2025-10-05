package org.example.DataModel;

/**
 * Represents a client in the system.
 * Contains personal and contact details of the client.
 */
public class Client {
    private int id;
    private String name;
    private String email;
    private String address;

    /**
     * Default constructor initializing with placeholder values.
     */
    public Client() {
        this.id = 0;
        this.name = "ion";
        this.email = "ion@email.com";
        this.address = "Str Ion nr 7";
    }

    /**
     * Constructs a client with the specified attributes.
     *
     * @param id      The client's ID.
     * @param name    The client's full name.
     * @param email   The client's email address.
     * @param address The client's residential address.
     */
    public Client(int id, String name, String email, String address) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.address = address;
    }

    /**
     * @return The client's ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the client's ID.
     *
     * @param id The new ID.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * @return The client's full name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the client's full name.
     *
     * @param name The new name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return The client's email address.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the client's email address.
     *
     * @param email The new email address.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return The client's residential address.
     */
    public String getAddress() {
        return address;
    }

    /**
     * Sets the client's residential address.
     *
     * @param address The new address.
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * @return A string representation of the client in the format "name (ID: id)".
     */
    @Override
    public String toString() {
        return String.format("%s (ID: %d)", name, id);
    }
}
