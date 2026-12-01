
package View;

import Controller.BankingUIController;
import model.Account;
import model.Customer;
import model.Transaction;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

public class BankingDashboard {

    private final BankingUIController controller;

    private ComboBox<Customer> customerBox;
    private ComboBox<Account> accountBox;

    private Label balanceLabel;
    private Label statusLabel;

    private TextField amountField;
    private TextArea transactionArea;

    public BankingDashboard() {
        controller = new BankingUIController();
    }

    public void show(Stage stage) {

        Label heading = new Label("BANKING MANAGEMENT SYSTEM");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        customerBox = new ComboBox<>();
        customerBox.setPromptText("Select customer");
        customerBox.setPrefWidth(250);

        accountBox = new ComboBox<>();
        accountBox.setPromptText("Select account");
        accountBox.setPrefWidth(250);

        balanceLabel = new Label("Balance: P0.00");
        balanceLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        amountField = new TextField();
        amountField.setPromptText("Enter amount");

        Button depositButton = new Button("Deposit");
        Button withdrawButton = new Button("Withdraw");
        Button interestButton = new Button("Apply Monthly Interest");
        Button refreshButton = new Button("Refresh");

        statusLabel = new Label("Select a customer to begin.");

        transactionArea = new TextArea();
        transactionArea.setEditable(false);
        transactionArea.setPromptText("Transaction history will appear here.");
        transactionArea.setPrefHeight(250);

        customerBox.setItems(
                FXCollections.observableArrayList(controller.getCustomers())
        );

        customerBox.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);

                setText(empty || customer == null
                        ? null
                        : customer.getFirstName() + " "
                        + customer.getSurname()
                        + " (ID: " + customer.getCustomerID() + ")");
            }
        });

        customerBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);

                setText(empty || customer == null
                        ? null
                        : customer.getFirstName() + " "
                        + customer.getSurname());
            }
        });

        accountBox.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Account account, boolean empty) {
                super.updateItem(account, empty);

                setText(empty || account == null
                        ? null
                        : account.getClass().getSimpleName()
                        + " - " + account.getAccountNumber());
            }
        });

        accountBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Account account, boolean empty) {
                super.updateItem(account, empty);

                setText(empty || account == null
                        ? null
                        : account.getClass().getSimpleName()
                        + " - " + account.getAccountNumber());
            }
        });

        customerBox.setOnAction(event -> loadAccounts());

        accountBox.setOnAction(event -> refreshAccountDetails());

        depositButton.setOnAction(event -> performTransaction(true));

        withdrawButton.setOnAction(event -> performTransaction(false));

        interestButton.setOnAction(event -> {
            controller.applyMonthlyInterest();
            statusLabel.setText("Monthly interest process completed.");
            refreshAccountDetails();
        });

        refreshButton.setOnAction(event -> {
            refreshAccountDetails();
            statusLabel.setText("Account information refreshed.");
        });

        HBox customerSection = new HBox(10,
                new Label("Customer:"), customerBox);

        HBox accountSection = new HBox(10,
                new Label("Account:"), accountBox);

        HBox transactionControls = new HBox(10,
                amountField, depositButton, withdrawButton);

        VBox layout = new VBox(15,
                heading,
                new Separator(),
                customerSection,
                accountSection,
                balanceLabel,
                transactionControls,
                new HBox(10, interestButton, refreshButton),
                new Label("Transaction History"),
                transactionArea,
                statusLabel
        );

        layout.setPadding(new Insets(25));

        Scene scene = new Scene(layout, 850, 650);

        stage.setTitle("Banking Management System");
        stage.setScene(scene);
        stage.show();
    }

    private void loadAccounts() {

        Customer customer = customerBox.getValue();

        if (customer == null) {
            return;
        }

        List<Account> accounts =
                controller.getAccounts(customer.getCustomerID());

        accountBox.setItems(
                FXCollections.observableArrayList(accounts)
        );

        accountBox.getSelectionModel().clearSelection();

        balanceLabel.setText("Balance: P0.00");
        transactionArea.clear();

        if (accounts.isEmpty()) {
            statusLabel.setText("This customer has no accounts.");
        } else {
            statusLabel.setText("Select an account.");
        }
    }

    private void refreshAccountDetails() {

        Account account = accountBox.getValue();

        if (account == null) {
            return;
        }

        balanceLabel.setText(
                String.format("Balance: P%.2f", account.getBalance())
        );

        List<Transaction> transactions =
                controller.getTransactions(account.getAccountNumber());

        StringBuilder history = new StringBuilder();

        for (Transaction transaction : transactions) {

            history.append("ID: ")
                    .append(transaction.getTransactionId())
                    .append(" | ")
                    .append(transaction.getTransactionType())
                    .append(" | P")
                    .append(String.format("%.2f", transaction.getAmount()))
                    .append(" | ")
                    .append(transaction.getDateTime())
                    .append("\n");
        }

        transactionArea.setText(history.toString());
    }

    private void performTransaction(boolean isDeposit) {

        Account account = accountBox.getValue();

        if (account == null) {
            statusLabel.setText("Please select an account.");
            return;
        }

        try {

            double amount = Double.parseDouble(amountField.getText());

            String result;

            if (isDeposit) {
                result = controller.deposit(
                        account.getAccountNumber(), amount);
            } else {
                result = controller.withdraw(
                        account.getAccountNumber(), amount);
            }

            statusLabel.setText(result);

            refreshAccountDetails();

            amountField.clear();

        } catch (NumberFormatException e) {

            statusLabel.setText("Please enter a valid numeric amount.");
        }
    }
}
