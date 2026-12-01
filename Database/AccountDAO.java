
package Database;

import model.Account;
import model.SavingsAccount;
import model.InvestmentAccount;
import model.ChequeAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    // CREATE: Save an account
    public boolean addAccount(Account account, int customerID) {

        String accountType;

        if (account instanceof SavingsAccount) {
            accountType = "Savings";
        } else if (account instanceof InvestmentAccount) {
            accountType = "Investment";
        } else if (account instanceof ChequeAccount) {
            accountType = "Cheque";
        } else {
            return false;
        }

        double overdraftLimit = 0;

        if (account instanceof ChequeAccount) {
            overdraftLimit =
                    ((ChequeAccount) account).getOverdraftLimit();
        }

        String checkSQL =
                "SELECT account_number FROM accounts WHERE account_number = ?";

        String insertSQL = "INSERT INTO accounts "
                + "(account_number, customer_id, account_type, "
                + "balance, branch, overdraft_limit) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) return false;

            try (PreparedStatement check = connection.prepareStatement(checkSQL)) {

                check.setString(1, account.getAccountNumber());

                try (ResultSet result = check.executeQuery()) {
                    if (result.next()) {
                        System.out.println("Account already exists: "
                                + account.getAccountNumber());
                        return false;
                    }
                }
            }

            try (PreparedStatement statement = connection.prepareStatement(insertSQL)) {

                statement.setString(1, account.getAccountNumber());
                statement.setInt(2, customerID);
                statement.setString(3, accountType);
                statement.setDouble(4, account.getBalance());
                statement.setString(5, account.getBranch());
                statement.setDouble(6, overdraftLimit);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error adding account: " + e.getMessage());
            return false;
        }
    }

    // READ: Retrieve all accounts
    public List<Account> getAllAccounts() {

        List<Account> accounts = new ArrayList<>();

        String sql = "SELECT * FROM accounts";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) return accounts;

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    Account account = createAccountFromResult(result);

                    if (account != null) {
                        accounts.add(account);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving accounts: " + e.getMessage());
        }

        return accounts;
    }

    // READ: Retrieve accounts belonging to a specific customer
    public List<Account> getAccountsByCustomer(int customerID) {

        List<Account> accounts = new ArrayList<>();

        String sql = "SELECT * FROM accounts WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) return accounts;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, customerID);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        Account account = createAccountFromResult(result);

                        if (account != null) {
                            accounts.add(account);
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving customer accounts: "
                    + e.getMessage());
        }

        return accounts;
    }

    // Helper method: Create the correct account object
    private Account createAccountFromResult(ResultSet result)
            throws SQLException {

        String type = result.getString("account_type");
        String number = result.getString("account_number");
        double balance = result.getDouble("balance");
        String branch = result.getString("branch");

        switch (type) {
            case "Savings":
                return new SavingsAccount(number, balance, branch);

            case "Investment":
                return new InvestmentAccount(number, balance, branch);

            case "Cheque":
                return new ChequeAccount(
                        number,
                        balance,
                        branch,
                        result.getDouble("overdraft_limit")
                );

            default:
                return null;
        }
    }

    // UPDATE: Update account balance
    public boolean updateAccount(Account account) {

        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) return false;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setDouble(1, account.getBalance());
                statement.setString(2, account.getAccountNumber());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating account: " + e.getMessage());
            return false;
        }
    }

    // DELETE: Remove an account
    public boolean deleteAccount(String accountNumber) {

        String sql = "DELETE FROM accounts WHERE account_number = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) return false;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, accountNumber);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error deleting account: " + e.getMessage());
            return false;
        }
    }
}
