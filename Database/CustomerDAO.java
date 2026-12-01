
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

        String checkSQL =
                "SELECT customer_id FROM customers WHERE customer_id = ?";

        String insertSQL =
                "INSERT INTO customers "
                + "(customer_id, first_name, last_name, address, "
                + "is_employed, employer_name, company_address) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            // Check whether customer already exists
            try (PreparedStatement check =
                         connection.prepareStatement(checkSQL)) {

                check.setInt(1, customer.getCustomerID());

                try (ResultSet result = check.executeQuery()) {
                    if (result.next()) {
                        System.out.println("Customer already exists.");
                        return false;
                    }
                }
            }

            // Insert new customer
            try (PreparedStatement statement =
                         connection.prepareStatement(insertSQL)) {

                statement.setInt(1, customer.getCustomerID());
                statement.setString(2, customer.getFirstName());
                statement.setString(3, customer.getSurname());
                statement.setString(4, customer.getAddress());
                statement.setInt(5, customer.isEmployed() ? 1 : 0);
                statement.setString(6, customer.getEmployerName());
                statement.setString(7, customer.getCompanyAddress());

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

            try (PreparedStatement statement =
                         connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Customer customer = new Customer(
                            result.getInt("customer_id"),
                            result.getString("first_name"),
                            result.getString("last_name"),
                            result.getString("address"),
                            result.getInt("is_employed") == 1,
                            result.getString("employer_name"),
                            result.getString("company_address")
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
                   + "last_name = ?, address = ?, is_employed = ?, "
                   + "employer_name = ?, company_address = ? "
                   + "WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, customer.getFirstName());
                statement.setString(2, customer.getSurname());
                statement.setString(3, customer.getAddress());
                statement.setInt(4, customer.isEmployed() ? 1 : 0);
                statement.setString(5, customer.getEmployerName());
                statement.setString(6, customer.getCompanyAddress());
                statement.setInt(7, customer.getCustomerID());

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

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, customerID);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error deleting customer: " + e.getMessage());
            return false;
        }
    }
}
