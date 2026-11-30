

package Database;

import model.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    // CREATE: Save a customer
    public boolean addCustomer(Customer customer) {

        String sql = "INSERT INTO customers "
                   + "(customer_id, first_name, last_name, address) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, customer.getCustomerID());
                statement.setString(2, customer.getFirstName());
                statement.setString(3, customer.getSurname());
                statement.setString(4, customer.getAddress());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error adding customer: " + e.getMessage());
            return false;
        }
    }

    // READ: Retrieve all customers
    public List<Customer> getAllCustomers() {

        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return customers;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Customer customer = new Customer(
                            result.getInt("customer_id"),
                            result.getString("first_name"),
                            result.getString("last_name"),
                            result.getString("address")
                    );

                    customers.add(customer);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving customers: " + e.getMessage());
        }

        return customers;
    }

    // UPDATE: Update customer information
    public boolean updateCustomer(Customer customer) {

        String sql = "UPDATE customers SET first_name = ?, "
                   + "last_name = ?, address = ? WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, customer.getFirstName());
                statement.setString(2, customer.getSurname());
                statement.setString(3, customer.getAddress());
                statement.setInt(4, customer.getCustomerID());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating customer: " + e.getMessage());
            return false;
        }
    }

    // DELETE: Remove a customer
    public boolean deleteCustomer(int customerID) {

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, customerID);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error deleting customer: " + e.getMessage());
            return false;
        }
    }
}
