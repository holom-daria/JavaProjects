package org.example.DataAccess;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * AbstractDAO is a generic class that provides common CRUD (Create, Read, Update, Delete)
 * operations for entities mapped to a relational database.
 *
 * @param <T> the type of the entity the DAO handles
 */
public abstract class AbstractDAO<T> {
    protected static final Logger LOGGER = Logger.getLogger(AbstractDAO.class.getName());
    private final Class<T> type;

    /**
     * Constructs an AbstractDAO and resolves the generic type T at runtime.
     */
    @SuppressWarnings("unchecked")
    public AbstractDAO() {
        this.type = (Class<T>) ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    }

    /**
     * Builds a SELECT query for a specific field.
     *
     * @param field the field to filter by
     * @return the SELECT SQL query string
     */
    private String SELq(String field) {
        return "SELECT * FROM " + type.getSimpleName().toLowerCase() + " WHERE " + field + " =?";
    }

    /**
     * Builds a SELECT * FROM table query.
     *
     * @return the SELECT SQL query string
     */
    private String SELALLq() {
        return "SELECT * FROM " + type.getSimpleName().toLowerCase();
    }

    /**
     * Builds an INSERT INTO table query based on the fields of the entity.
     *
     * @return the INSERT SQL query string
     */
    public String INSERTq() {
        StringBuilder sb = new StringBuilder("INSERT INTO ");
        sb.append(type.getSimpleName().toLowerCase()).append(" (");

        Field[] fields = type.getDeclaredFields();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(fields[i].getName());
        }

        sb.append(") VALUES (");
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append("?");
        }
        sb.append(")");

        return sb.toString();
    }

    /**
     * Builds an UPDATE query for the entity.
     *
     * @return the UPDATE SQL query string
     */
    public String UPDATEq() {
        StringBuilder sb = new StringBuilder("UPDATE ");
        sb.append(type.getSimpleName().toLowerCase()).append(" SET ");

        Field[] fields = type.getDeclaredFields();
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals("id")) continue;
            if (i > 1) sb.append(", ");
            sb.append(fields[i].getName()).append("=?");
        }

        sb.append(" WHERE id=?");
        return sb.toString();
    }

    /**
     * Builds a DELETE query for the entity.
     *
     * @return the DELETE SQL query string
     */
    private String DELETEq() {
        return "DELETE FROM " + type.getSimpleName().toLowerCase() + " WHERE id=?";
    }

    /**
     * Retrieves an entity by its ID.
     *
     * @param id the ID of the entity
     * @return the found entity, or null if not found
     */
    public T findbyid(int id) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        String query = SELq("id");

        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(query);
            statement.setInt(1, id);
            resultSet = statement.executeQuery();

            List<T> objects = createObj(resultSet);
            return objects.isEmpty() ? null : objects.get(0);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, type.getName() + "DAO:findById " + e.getMessage());
        } finally {
            ConnectionFactory.close(resultSet);
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return null;
    }

    /**
     * Retrieves all records of the entity type.
     *
     * @return a list of all entities
     */
    public List<T> findall() {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        String query = SELALLq();

        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(query);
            resultSet = statement.executeQuery();

            return createObj(resultSet);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, type.getName() + "DAO:findAll " + e.getMessage());
        } finally {
            ConnectionFactory.close(resultSet);
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return null;
    }

    /**
     * Inserts a new entity into the database.
     *
     * @param t the entity to insert
     * @return the inserted entity with the generated ID set
     */
    public T insert(T t) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        String query = INSERTq();

        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            setStatementParameters(statement, t, false);
            statement.executeUpdate();

            resultSet = statement.getGeneratedKeys();
            if (resultSet.next()) {
                int id = resultSet.getInt(1);
                setId(t, id);
            }

            return t;
        } catch (SQLException | IllegalAccessException | NoSuchFieldException e) {
            LOGGER.log(Level.WARNING, type.getName() + "DAO:insert " + e.getMessage());
        } finally {
            ConnectionFactory.close(resultSet);
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return null;
    }

    /**
     * Updates an existing entity in the database.
     *
     * @param t the entity to update
     * @return the updated entity
     */
    public T update(T t) {
        Connection connection = null;
        PreparedStatement statement = null;
        String query = UPDATEq();

        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(query);

            setStatementParameters(statement, t, true);
            statement.executeUpdate();

            return t;
        } catch (SQLException | IllegalAccessException e) {
            LOGGER.log(Level.WARNING, type.getName() + "DAO:update " + e.getMessage());
        } finally {
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return null;
    }

    /**
     * Deletes an entity by its ID.
     *
     * @param id the ID of the entity
     * @return true if deletion was successful, false otherwise
     */
    public boolean delete(int id) {
        Connection connection = null;
        PreparedStatement statement = null;
        String query = DELETEq();

        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(query);
            statement.setInt(1, id);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, type.getName() + "DAO:delete " + e.getMessage());
        } finally {
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return false;
    }

    /**
     * Creates a list of entity objects from a ResultSet.
     *
     * @param resultSet the result set from a query
     * @return the list of populated entity objects
     */
    private List<T> createObj(ResultSet resultSet) {
        List<T> list = new ArrayList<>();

        try {
            while (resultSet.next()) {
                T instance = type.getDeclaredConstructor().newInstance();

                for (Field field : type.getDeclaredFields()) {
                    field.setAccessible(true);
                    Object value = resultSet.getObject(field.getName());
                    field.set(instance, value);
                }

                list.add(instance);
            }
        } catch (InstantiationException | IllegalAccessException |
                 InvocationTargetException | NoSuchMethodException | SQLException e) {
            LOGGER.log(Level.WARNING, "Error creating objects from ResultSet: " + e.getMessage());
        }

        return list;
    }

    /**
     * Sets parameters for a PreparedStatement from an entity's fields.
     *
     * @param statement the prepared statement
     * @param t         the entity
     * @param isUpdate  true if the operation is an update (affects parameter order)
     * @throws SQLException           if a SQL error occurs
     * @throws IllegalAccessException if a reflection access error occurs
     */
    private void setStatementParameters(PreparedStatement statement, T t, boolean isUpdate)
            throws SQLException, IllegalAccessException {
        Field[] fields = type.getDeclaredFields();
        int paramIndex = 1;

        if (isUpdate) {
            for (int i = 1; i < fields.length; i++) {
                fields[i].setAccessible(true);
                statement.setObject(paramIndex++, fields[i].get(t));
            }
            fields[0].setAccessible(true);
            statement.setObject(paramIndex, fields[0].get(t));
        } else {
            for (Field field : fields) {
                field.setAccessible(true);
                statement.setObject(paramIndex++, field.get(t));
            }
        }
    }

    /**
     * Sets the ID field of an entity using reflection.
     *
     * @param t  the entity
     * @param id the ID to set
     * @throws NoSuchFieldException   if the ID field does not exist
     * @throws IllegalAccessException if a reflection access error occurs
     */
    private void setId(T t, int id) throws NoSuchFieldException, IllegalAccessException {
        Field idField = type.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(t, id);
    }
}
