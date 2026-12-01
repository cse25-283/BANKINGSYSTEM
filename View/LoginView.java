
package View;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class LoginView {

    private static final String NAVY = "#101B2D";
    private static final String GOLD = "#D6AD60";

    public void show(Stage stage, Runnable onLogin) {

        // LEFT BRANDING PANEL
        VBox branding = new VBox(25);
        branding.setAlignment(Pos.CENTER_LEFT);
        branding.setPadding(new Insets(55));
        branding.setPrefWidth(460);
        branding.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #101B2D, #1D304A);"
        );

        Label logo = new Label("◆  CAPITAL BANK");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        logo.setTextFill(Color.web(GOLD));

        Region spacer = new Region();
        spacer.setPrefHeight(65);

        Label welcome = new Label("Banking made\nsimpler.");
        welcome.setFont(Font.font("Arial", FontWeight.BOLD, 42));
        welcome.setTextFill(Color.WHITE);

        Label description = new Label(
            "A smarter way to manage your accounts,\n" +
            "monitor transactions and stay in control\n" +
            "of your finances."
        );
        description.setFont(Font.font("Arial", 15));
        description.setTextFill(Color.web("#B9C5D5"));

        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        Label security = new Label("◆  SECURE BANKING MANAGEMENT");
        security.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        security.setTextFill(Color.web(GOLD));

        Label copyright = new Label("© 2026 Capital Bank");
        copyright.setTextFill(Color.web("#8998AB"));

        branding.getChildren().addAll(
            logo, spacer, welcome, description,
            bottomSpacer, security, copyright
        );

        // RIGHT LOGIN PANEL
        VBox loginPanel = new VBox(20);
        loginPanel.setAlignment(Pos.CENTER);
        loginPanel.setPadding(new Insets(50));
        loginPanel.setStyle("-fx-background-color: #F5F7FA;");

        VBox form = new VBox(15);
        form.setMaxWidth(350);

        Label heading = new Label("Welcome back");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        heading.setTextFill(Color.web(NAVY));

        Label subtitle = new Label(
            "Sign in to access your banking dashboard."
        );
        subtitle.setTextFill(Color.web("#778397"));

        Label usernameLabel = new Label("USERNAME");
        usernameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));

        TextField username = new TextField();
        username.setPromptText("Enter your username");
        username.setPrefHeight(48);
        username.setStyle(fieldStyle());

        Label passwordLabel = new Label("PASSWORD");
        passwordLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));

        PasswordField password = new PasswordField();
        password.setPromptText("Enter your password");
        password.setPrefHeight(48);
        password.setStyle(fieldStyle());

        Label status = new Label();
        status.setTextFill(Color.web("#C0392B"));
        status.setWrapText(true);

        Button loginButton = new Button("SIGN IN   →");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(50);
        loginButton.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        loginButton.setTextFill(Color.WHITE);
        loginButton.setStyle(
            "-fx-background-color: " + GOLD + ";" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        loginButton.setOnMouseEntered(e ->
            loginButton.setStyle(
                "-fx-background-color: #BD9146;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
            )
        );

        loginButton.setOnMouseExited(e ->
            loginButton.setStyle(
                "-fx-background-color: " + GOLD + ";" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
            )
        );

        Label demo = new Label(
            "DEMO ACCESS\nUsername: admin\nPassword: Bank@123"
        );
        demo.setStyle(
            "-fx-background-color: #E9EEF5;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 12;"
        );
        demo.setTextFill(Color.web("#64748B"));
        demo.setMaxWidth(Double.MAX_VALUE);

        Runnable authenticate = () -> {

            String enteredUsername = username.getText().trim();
            String enteredPassword = password.getText();

            if (enteredUsername.isEmpty() || enteredPassword.isEmpty()) {
                status.setText("Please enter both username and password.");
                return;
            }

            if (enteredUsername.equals("admin")
                    && enteredPassword.equals("Bank@123")) {

                status.setText("");
                onLogin.run();

            } else {
                status.setText("Incorrect username or password.");
                password.clear();
            }
        };

        loginButton.setOnAction(e -> authenticate.run());
        password.setOnAction(e -> authenticate.run());

        form.getChildren().addAll(
            heading,
            subtitle,
            new Region(),
            usernameLabel,
            username,
            passwordLabel,
            password,
            status,
            loginButton,
            demo
        );

        Label footer = new Label("Capital Bank Management System");
        footer.setTextFill(Color.web("#94A0B1"));

        loginPanel.getChildren().addAll(form, footer);

        HBox root = new HBox(branding, loginPanel);
        HBox.setHgrow(loginPanel, Priority.ALWAYS);

        Scene scene = new Scene(root, 1050, 680);

        stage.setTitle("Capital Bank | Secure Login");
        stage.setMinWidth(850);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    private String fieldStyle() {
        return
            "-fx-background-color: white;" +
            "-fx-border-color: #DCE2EA;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 12;" +
            "-fx-font-size: 13px;";
    }
}
