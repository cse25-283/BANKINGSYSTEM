

package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:banking.db";

    public static Connection getConnection() {

        try {
            Connection connection = DriverManager.getConnection(URL);

            // Enable foreign key constraints
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");

                // Read SQL schema file
                String schema = Files.readString(
                        Path.of("Database", "schema.sql")
                );

                // Execute each SQL statement
                for (String sql : schema.split(";")) {
                    if (!sql.isBlank()) {
                        statement.execute(sql);
                    }
                }
            }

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
}
