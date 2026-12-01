
package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:banking.db";

    public static Connection getConnection() {

        try {
            Connection connection = DriverManager.getConnection(URL);

            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");

                String schema = Files.readString(
                        Path.of("Database", "schema.sql")
                );

                for (String sql : schema.split(";")) {
                    if (!sql.isBlank()) {
                        statement.execute(sql);
                    }
                }
            }

            // Safely update existing databases.
            ensureColumn(connection, "is_employed",
                    "INTEGER NOT NULL DEFAULT 0");

            ensureColumn(connection, "employer_name", "TEXT");
            ensureColumn(connection, "company_address", "TEXT");

            // Insert demonstration customers and accounts.
            insertDemoData(connection);

            System.out.println("Database connected successfully.");
            System.out.println("Database tables initialized successfully.");
            System.out.println(
                    "Database location: "
                            + Path.of("banking.db").toAbsolutePath()
            );

            return connection;

        } catch (SQLException | IOException e) {
            System.out.println(
                    "Database initialization failed: " + e.getMessage()
            );
            return null;
        }
    }

    private static void ensureColumn(
            Connection connection,
            String columnName,
            String columnType) throws SQLException {

        boolean columnExists = false;

        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "PRAGMA table_info(customers)")) {

            while (result.next()) {
                if (result.getString("name").equalsIgnoreCase(columnName)) {
                    columnExists = true;
                    break;
                }
            }
        }

        if (!columnExists) {
            try (Statement statement = connection.createStatement()) {
                statement.execute(
                        "ALTER TABLE customers ADD COLUMN "
                                + columnName + " " + columnType
                );
            }
        }
    }

    private static void insertDemoData(Connection connection)
            throws SQLException {

        String customersSQL =
                "INSERT OR IGNORE INTO customers "
                + "(customer_id, first_name, last_name, address, "
                + "is_employed, employer_name, company_address) VALUES "

                + "(9001, 'James', 'Molefe', 'Gaborone', 1, "
                + "'ABC Holdings', 'CBD, Gaborone'),"

                + "(9002, 'Sarah', 'Moyo', 'Francistown', 1, "
                + "'First Capital Bank', 'Main Mall, Gaborone'),"

                + "(9003, 'David', 'Nkosi', 'Maun', 0, NULL, NULL),"

                + "(9004, 'Grace', 'Dube', 'Gaborone', 1, "
                + "'Botswana Insurance', 'Fairgrounds, Gaborone'),"

                + "(9005, 'Michael', 'Phiri', 'Palapye', 1, "
                + "'Debswana', 'Orapa, Botswana'),"

                + "(9006, 'Thato', 'Seboni', 'Mochudi', 0, NULL, NULL),"

                + "(9007, 'Lerato', 'Kgosietsile', 'Gaborone', 1, "
                + "'Orange Botswana', 'Gaborone, Botswana'),"

                + "(9008, 'Peter', 'Moyo', 'Serowe', 1, "
                + "'Botswana Railways', 'Gaborone, Botswana'),"

                + "(9009, 'Naledi', 'Masego', 'Molepolole', 0, NULL, NULL),"

                + "(9010, 'Daniel', 'Tau', 'Gaborone', 1, "
                + "'Choppies', 'Commerce Park, Gaborone')";

        String accountsSQL =
                "INSERT OR IGNORE INTO accounts "
                + "(account_number, customer_id, account_type, "
                + "balance, branch, overdraft_limit) VALUES "

                + "('CB-SAV-9001', 9001, 'Savings', 2500.00, "
                + "'Gaborone', 0),"

                + "('CB-INV-9001', 9001, 'Investment', 5000.00, "
                + "'Gaborone', 0),"

                + "('CB-CHQ-9001', 9001, 'Cheque', 1800.00, "
                + "'Gaborone', 1000),"

                + "('CB-SAV-9002', 9002, 'Savings', 4200.00, "
                + "'Francistown', 0),"

                + "('CB-INV-9003', 9003, 'Investment', 1500.00, "
                + "'Maun', 0),"

                + "('CB-SAV-9004', 9004, 'Savings', 3200.00, "
                + "'Gaborone', 0),"

                + "('CB-CHQ-9004', 9004, 'Cheque', 2100.00, "
                + "'Gaborone', 1500),"

                + "('CB-INV-9005', 9005, 'Investment', 6500.00, "
                + "'Palapye', 0),"

                + "('CB-SAV-9006', 9006, 'Savings', 950.00, "
                + "'Mochudi', 0),"

                + "('CB-CHQ-9007', 9007, 'Cheque', 3800.00, "
                + "'Gaborone', 2000),"

                + "('CB-SAV-9008', 9008, 'Savings', 1700.00, "
                + "'Serowe', 0),"

                + "('CB-INV-9010', 9010, 'Investment', 8000.00, "
                + "'Gaborone', 0)";

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(customersSQL);
            statement.executeUpdate(accountsSQL);
        }

        System.out.println("Demo customers and accounts initialized.");
    }
}
