
package Database;

import model.Account;
import model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    // Save a transaction
    public boolean addTransaction(Transaction transaction) {

        String sql = "INSERT INTO transactions " +
                "(account_number, transaction_type, amount, transaction_date) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                statement.setString(1,
                        transaction.getAccount().getAccountNumber());

                statement.setString(2,
                        transaction.getTransactionType());

                statement.setDouble(3,
                        transaction.getAmount());

                statement.setString(4,
                        transaction.getDateTime().toString());

                int rows = statement.executeUpdate();

                if (rows > 0) {
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (keys.next()) {
                            transaction.setTransactionId(keys.getInt(1));
                        }
                    }

                    System.out.println("Transaction saved successfully.");
                    return true;
                }

            }

        } catch (SQLException e) {
            System.out.println("Error saving transaction: " + e.getMessage());
        }

        return false;
    }

    // Retrieve transactions for a specific account
    public List<Transaction> getTransactionsByAccount(
            String accountNumber, Account account) {

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions " +
                "WHERE account_number = ? ORDER BY transaction_id";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return transactions;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, accountNumber);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        Transaction transaction = new Transaction(
                                result.getInt("transaction_id"),
                                result.getString("transaction_type"),
                                result.getDouble("amount"),
                                account,
                                LocalDateTime.parse(
                                        result.getString("transaction_date"))
                        );

                        transactions.add(transaction);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error retrieving transactions: " + e.getMessage());
        }

        return transactions;
    }
}
