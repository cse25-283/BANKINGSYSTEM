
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

            System.out.println("Database connected successfully.");
            System.out.println("Database tables initialized successfully.");

            return connection;

        } catch (SQLException | IOException e) {
            System.out.println(
                    "Database initialization failed: " + e.getMessage()
            );
            return null;
        }
    }

    private static void ensureColumn(
            Connection connection, String columnName, String columnType)
            throws SQLException {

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
}
