
package View;

import Controller.BankingUIController;
import model.Account;
import model.Customer;
import model.Transaction;
import model.SavingsAccount;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.List;

public class BankingDashboard {

    private static final String NAVY = "#101B2D";
    private static final String DARK_NAVY = "#0B1422";
    private static final String GOLD = "#D6AD60";
    private static final String BACKGROUND = "#F3F5F8";
    private static final String TEXT = "#263449";
    private static final String MUTED = "#8491A3";

    private final BankingUIController controller;

    private ComboBox<Customer> customerBox;
    private ComboBox<Account> accountBox;

    private Label balanceLabel;
    private Label accountTypeLabel;
    private Label customerNameLabel;
    private Label statusLabel;

    private TextField amountField;
    private TextArea transactionArea;

    // OPEN NEW ACCOUNT FIELDS
    private ComboBox<String> newTypeBox;
    private TextField newBranchField;
    private TextField openingDepositField;
    private TextField overdraftField;

    public BankingDashboard() {
        controller = new BankingUIController();
    }

    public void show(Stage stage) {

        // LEFT SIDEBAR
        VBox sidebar = new VBox(25);
        sidebar.setPadding(new Insets(30, 20, 25, 20));
        sidebar.setPrefWidth(225);
        sidebar.setStyle("-fx-background-color: " + NAVY + ";");

        Label logo = new Label("◆  CAPITAL BANK");
        logo.setTextFill(Color.web(GOLD));
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 19));

        Label menuHeading = new Label("MAIN MENU");
        menuHeading.setTextFill(Color.web("#8290A4"));
        menuHeading.setFont(Font.font("Arial", FontWeight.BOLD, 10));

        Label dashboardItem = sidebarItem("▣   Dashboard", true);
        Label accountsItem = sidebarItem("▤   Accounts", false);
        Label transactionsItem = sidebarItem("↔   Transactions", false);
        Label reportsItem = sidebarItem("▥   Reports", false);

        Region sidebarSpacer = new Region();
        VBox.setVgrow(sidebarSpacer, Priority.ALWAYS);

        Label security = new Label("◆  SECURE BANKING");
        security.setTextFill(Color.web(GOLD));
        security.setFont(Font.font("Arial", FontWeight.BOLD, 10));

        Label version = new Label(
                "Capital Bank Management System\nVersion 1.0"
        );
        version.setTextFill(Color.web("#8290A4"));
        version.setFont(Font.font("Arial", 10));

        sidebar.getChildren().addAll(
                logo,
                new Separator(),
                menuHeading,
                dashboardItem,
                accountsItem,
                transactionsItem,
                reportsItem,
                sidebarSpacer,
                security,
                version
        );

        // MAIN CONTENT
        VBox content = new VBox(22);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: " + BACKGROUND + ";");

        // TOP BAR
        Label heading = new Label("Dashboard");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 27));
        heading.setTextFill(Color.web(NAVY));

        Label subtitle = new Label(
                "Overview of your banking activities"
        );
        subtitle.setTextFill(Color.web(MUTED));
        subtitle.setFont(Font.font("Arial", 12));

        VBox titleGroup = new VBox(5, heading, subtitle);

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Label systemLabel = new Label("BANK MANAGEMENT SYSTEM");
        systemLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        systemLabel.setTextFill(Color.web(MUTED));

        HBox topBar = new HBox(
                15, titleGroup, topSpacer, systemLabel
        );
        topBar.setAlignment(Pos.CENTER_LEFT);

        // CUSTOMER AND ACCOUNT SELECTION
        customerBox = new ComboBox<>();
        customerBox.setPromptText("Select customer");
        customerBox.setPrefWidth(270);
        customerBox.setPrefHeight(40);
        customerBox.setStyle(controlStyle());

        accountBox = new ComboBox<>();
        accountBox.setPromptText("Select account");
        accountBox.setPrefWidth(270);
        accountBox.setPrefHeight(40);
        accountBox.setStyle(controlStyle());

        configureCustomerCells();
        configureAccountCells();

        customerBox.setItems(
                FXCollections.observableArrayList(
                        controller.getCustomers()
                )
        );

        customerBox.setOnAction(event -> loadAccounts());
        accountBox.setOnAction(event -> refreshAccountDetails());

        Button addCustomerButton = new Button("+ Add Customer");
        styleButton(addCustomerButton, "#1F8A70");
        addCustomerButton.setOnAction(
                event -> showAddCustomerDialog()
        );

        HBox customerControls = new HBox(
                10, customerBox, addCustomerButton
        );
        customerControls.setAlignment(Pos.CENTER_LEFT);

        VBox customerSelection = new VBox(
                7,
                smallLabel("CUSTOMER"),
                customerControls
        );

        VBox accountSelection = new VBox(
                7,
                smallLabel("ACCOUNT"),
                accountBox
        );

        HBox selectionRow = new HBox(
                20, customerSelection, accountSelection
        );
        selectionRow.setAlignment(Pos.CENTER_LEFT);

        // SUMMARY CARDS
        balanceLabel = new Label("P0.00");
        balanceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 29));
        balanceLabel.setTextFill(Color.WHITE);

        accountTypeLabel = new Label("No account selected");
        accountTypeLabel.setFont(Font.font("Arial", 12));
        accountTypeLabel.setTextFill(Color.web("#C2CCDA"));

        customerNameLabel = new Label("No customer selected");
        customerNameLabel.setFont(
                Font.font("Arial", FontWeight.BOLD, 17)
        );
        customerNameLabel.setTextFill(Color.web(TEXT));

        VBox balanceCard = new VBox(
                12,
                cardHeading("TOTAL ACCOUNT BALANCE"),
                balanceLabel,
                accountTypeLabel
        );
        balanceCard.setPadding(new Insets(23));
        balanceCard.setStyle(
                "-fx-background-color: " + NAVY + ";" +
                "-fx-background-radius: 12;"
        );

        VBox customerCard = new VBox(
                12,
                cardHeading("SELECTED CUSTOMER"),
                customerNameLabel,
                mutedLabel("Choose a customer above")
        );
        customerCard.setPadding(new Insets(23));
        customerCard.setStyle(cardStyle());

        GridPane summaryGrid = new GridPane();
        summaryGrid.setHgap(18);
        summaryGrid.setVgap(18);
        summaryGrid.add(balanceCard, 0, 0);
        summaryGrid.add(customerCard, 1, 0);

        ColumnConstraints firstColumn = new ColumnConstraints();
        firstColumn.setPercentWidth(50);

        ColumnConstraints secondColumn = new ColumnConstraints();
        secondColumn.setPercentWidth(50);

        summaryGrid.getColumnConstraints().addAll(
                firstColumn,
                secondColumn
        );

        // TRANSACTION PANEL
        Label transactionHeading = sectionHeading(
                "Make a transaction"
        );

        Label transactionSubtitle = mutedLabel(
                "Deposit or withdraw funds from the selected account."
        );

        amountField = new TextField();
        amountField.setPromptText("Enter amount (P)");
        amountField.setPrefHeight(43);
        amountField.setStyle(controlStyle());

        Button depositButton = new Button("＋  Deposit");
        styleButton(depositButton, "#1F8A70");

        Button withdrawButton = new Button("−  Withdraw");
        styleButton(withdrawButton, "#C65B55");

        Button interestButton = new Button(
                "Apply Monthly Interest"
        );
        styleButton(interestButton, NAVY);

        Button refreshButton = new Button("↻  Refresh");
        refreshButton.setStyle(
                "-fx-background-color: #E8EDF3;" +
                "-fx-text-fill: " + NAVY + ";" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 11 16;"
        );

        depositButton.setOnAction(
                event -> performTransaction(true)
        );

        withdrawButton.setOnAction(
                event -> performTransaction(false)
        );

        interestButton.setOnAction(event -> {
            controller.applyMonthlyInterest();

            setStatus(
                    "Monthly interest process completed.",
                    "#16A34A"
            );

            refreshAccountDetails();
        });

        refreshButton.setOnAction(event -> {
            refreshAccountDetails();

            setStatus(
                    "Account information refreshed.",
                    "#64748B"
            );
        });

        HBox transactionButtons = new HBox(
                10, depositButton, withdrawButton
        );
        transactionButtons.setAlignment(Pos.CENTER_LEFT);

        HBox amountRow = new HBox(
                12, amountField, transactionButtons
        );
        amountRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(amountField, Priority.ALWAYS);

        VBox transactionPanel = new VBox(
                14,
                transactionHeading,
                transactionSubtitle,
                amountRow,
                new Separator(),
                new HBox(12, interestButton, refreshButton)
        );

        transactionPanel.setPadding(new Insets(22));
        transactionPanel.setStyle(cardStyle());

        // OPEN NEW ACCOUNT PANEL
        Label openHeading = sectionHeading("Open a new account");

        Label openSubtitle = mutedLabel(
                "Open an account for the selected customer. "
                + "The account number is generated automatically. "
                + "Investment needs at least P500.00. "
                + "Cheque is for employed customers only."
        );

        newTypeBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Savings", "Investment", "Cheque"
                )
        );
        newTypeBox.setPromptText("Account type");
        newTypeBox.setPrefHeight(43);
        newTypeBox.setPrefWidth(170);
        newTypeBox.setStyle(controlStyle());

        newBranchField = new TextField();
        newBranchField.setPromptText("Branch");
        newBranchField.setPrefHeight(43);
        newBranchField.setStyle(controlStyle());

        openingDepositField = new TextField();
        openingDepositField.setPromptText("Opening deposit (P)");
        openingDepositField.setPrefHeight(43);
        openingDepositField.setStyle(controlStyle());

        overdraftField = new TextField();
        overdraftField.setPromptText("Overdraft limit (P)");
        overdraftField.setPrefHeight(43);
        overdraftField.setStyle(controlStyle());
        overdraftField.setDisable(true);

        // OVERDRAFT ONLY APPLIES TO CHEQUE ACCOUNTS
        newTypeBox.setOnAction(event -> {
            boolean cheque = "Cheque".equals(newTypeBox.getValue());
            overdraftField.setDisable(!cheque);

            if (!cheque) {
                overdraftField.clear();
            }
        });

        Button openButton = new Button("＋  Open Account");
        styleButton(openButton, "#1F8A70");
        openButton.setOnAction(
                event -> performCreateAccount()
        );

        HBox openRowOne = new HBox(
                12, newTypeBox, newBranchField
        );
        openRowOne.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(newBranchField, Priority.ALWAYS);

        HBox openRowTwo = new HBox(
                12, openingDepositField, overdraftField, openButton
        );
        openRowTwo.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(openingDepositField, Priority.ALWAYS);
        HBox.setHgrow(overdraftField, Priority.ALWAYS);

        VBox openPanel = new VBox(
                14,
                openHeading,
                openSubtitle,
                openRowOne,
                openRowTwo
        );
        openPanel.setPadding(new Insets(22));
        openPanel.setStyle(cardStyle());

        // TRANSACTION HISTORY
        Label historyHeading = sectionHeading(
                "Recent transactions"
        );

        Label historySubtitle = mutedLabel(
                "Transaction records for the selected account."
        );

        transactionArea = new TextArea();
        transactionArea.setEditable(false);
        transactionArea.setWrapText(false);
        transactionArea.setPromptText(
                "Select an account to view transaction history."
        );
        transactionArea.setPrefHeight(190);
        transactionArea.setStyle(
                "-fx-control-inner-background: #FFFFFF;" +
                "-fx-background-color: #FFFFFF;" +
                "-fx-border-color: #E2E7EE;" +
                "-fx-border-radius: 7;" +
                "-fx-background-radius: 7;" +
                "-fx-font-family: 'Consolas';" +
                "-fx-font-size: 12px;"
        );

        VBox historyPanel = new VBox(
                12,
                historyHeading,
                historySubtitle,
                transactionArea
        );
        historyPanel.setPadding(new Insets(22));
        historyPanel.setStyle(cardStyle());
        VBox.setVgrow(transactionArea, Priority.ALWAYS);

        // STATUS BAR
        statusLabel = new Label("Select a customer to begin.");
        statusLabel.setTextFill(Color.web("#64748B"));
        statusLabel.setFont(Font.font("Arial", 12));
        statusLabel.setWrapText(true);

        HBox statusBar = new HBox(statusLabel);
        statusBar.setPadding(new Insets(10, 0, 0, 0));

        content.getChildren().addAll(
                topBar,
                selectionRow,
                summaryGrid,
                transactionPanel,
                openPanel,
                historyPanel,
                statusBar
        );

        VBox.setVgrow(historyPanel, Priority.ALWAYS);

        // SCROLL PANE
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle(
                "-fx-background: " + BACKGROUND + ";" +
                "-fx-background-color: " + BACKGROUND + ";"
        );

        BorderPane root = new BorderPane();
        root.setLeft(sidebar);
        root.setCenter(scroll);

        Scene scene = new Scene(root, 1180, 780);

        stage.setTitle("Capital Bank | Dashboard");
        stage.setMinWidth(950);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }

    // CUSTOMER DISPLAY
    private void configureCustomerCells() {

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
    }

    // ACCOUNT DISPLAY
    private void configureAccountCells() {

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
    }

    // ADD A NEW CUSTOMER
    private void showAddCustomerDialog() {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Register New Customer");
        dialog.setHeaderText("Enter the customer's details");

        ButtonType saveButtonType = new ButtonType(
                "Save Customer", ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButtonType, ButtonType.CANCEL
        );

        // BASIC CUSTOMER DETAILS
        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First name");

        TextField surnameField = new TextField();
        surnameField.setPromptText("Surname");

        TextArea addressField = new TextArea();
        addressField.setPromptText("Residential address");
        addressField.setPrefRowCount(2);
        addressField.setWrapText(true);

        // EMPLOYMENT STATUS
        ComboBox<String> employmentBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Employed", "Unemployed"
                )
        );

        employmentBox.setPromptText("Select employment status");
        employmentBox.setMaxWidth(Double.MAX_VALUE);
        employmentBox.setValue("Unemployed");

        // EMPLOYMENT DETAILS
        TextField employerNameField = new TextField();
        employerNameField.setPromptText("Employer / Company name");

        TextField companyAddressField = new TextField();
        companyAddressField.setPromptText("Company address");

        // FIELD STYLING
        firstNameField.setStyle(controlStyle());
        surnameField.setStyle(controlStyle());
        addressField.setStyle(controlStyle());
        employmentBox.setStyle(controlStyle());
        employerNameField.setStyle(controlStyle());
        companyAddressField.setStyle(controlStyle());

        Label employerLabel = smallLabel("EMPLOYER / COMPANY NAME");
        Label companyAddressLabel = smallLabel("COMPANY ADDRESS");

        // HIDE EMPLOYMENT FIELDS BY DEFAULT
        employerNameField.setVisible(false);
        employerNameField.setManaged(false);

        companyAddressField.setVisible(false);
        companyAddressField.setManaged(false);

        employerLabel.setVisible(false);
        employerLabel.setManaged(false);

        companyAddressLabel.setVisible(false);
        companyAddressLabel.setManaged(false);

        // SHOW OR HIDE EMPLOYMENT FIELDS
        employmentBox.setOnAction(event -> {

            boolean employed =
                    "Employed".equals(employmentBox.getValue());

            employerNameField.setVisible(employed);
            employerNameField.setManaged(employed);

            companyAddressField.setVisible(employed);
            companyAddressField.setManaged(employed);

            employerLabel.setVisible(employed);
            employerLabel.setManaged(employed);

            companyAddressLabel.setVisible(employed);
            companyAddressLabel.setManaged(employed);
        });

        // FORM LAYOUT
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(15));

        form.add(smallLabel("FIRST NAME"), 0, 0);
        form.add(firstNameField, 1, 0);

        form.add(smallLabel("SURNAME"), 0, 1);
        form.add(surnameField, 1, 1);

        form.add(smallLabel("RESIDENTIAL ADDRESS"), 0, 2);
        form.add(addressField, 1, 2);

        form.add(smallLabel("EMPLOYMENT STATUS"), 0, 3);
        form.add(employmentBox, 1, 3);

        form.add(employerLabel, 0, 4);
        form.add(employerNameField, 1, 4);

        form.add(companyAddressLabel, 0, 5);
        form.add(companyAddressField, 1, 5);

        GridPane.setHgrow(firstNameField, Priority.ALWAYS);
        GridPane.setHgrow(surnameField, Priority.ALWAYS);
        GridPane.setHgrow(addressField, Priority.ALWAYS);
        GridPane.setHgrow(employmentBox, Priority.ALWAYS);
        GridPane.setHgrow(employerNameField, Priority.ALWAYS);
        GridPane.setHgrow(companyAddressField, Priority.ALWAYS);

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().setMinWidth(480);

        // VALIDATE BEFORE SAVING
        Button saveButton = (Button) dialog.getDialogPane()
                .lookupButton(saveButtonType);

        saveButton.addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {

                    String firstName = firstNameField.getText().trim();
                    String surname = surnameField.getText().trim();
                    String address = addressField.getText().trim();

                    String employmentStatus = employmentBox.getValue();

                    String employerName =
                            employerNameField.getText().trim();

                    String companyAddress =
                            companyAddressField.getText().trim();

                    if (firstName.isEmpty()
                            || surname.isEmpty()
                            || address.isEmpty()
                            || employmentStatus == null) {

                        event.consume();

                        showMessage(
                                Alert.AlertType.WARNING,
                                "Missing information",
                                "Please complete all required customer details."
                        );
                        return;
                    }

                    if (!firstName.matches("[\\p{L}][\\p{L} .'-]*")
                            || !surname.matches("[\\p{L}][\\p{L} .'-]*")) {

                        event.consume();

                        showMessage(
                                Alert.AlertType.WARNING,
                                "Invalid name",
                                "Names must contain valid letters."
                        );
                        return;
                    }

                    if ("Employed".equals(employmentStatus)) {

                        if (employerName.isEmpty()
                                || companyAddress.isEmpty()) {

                            event.consume();

                            showMessage(
                                    Alert.AlertType.WARNING,
                                    "Employment details required",
                                    "Please enter the employer name and company address."
                            );
                        }
                    }
                }
        );

        // SAVE CUSTOMER
        dialog.showAndWait().ifPresent(response -> {

            if (response == saveButtonType) {

                String firstName = firstNameField.getText().trim();
                String surname = surnameField.getText().trim();
                String address = addressField.getText().trim();

                boolean employed =
                        "Employed".equals(employmentBox.getValue());

                String employerName = employed
                        ? employerNameField.getText().trim()
                        : null;

                String companyAddress = employed
                        ? companyAddressField.getText().trim()
                        : null;

                try {

                    int newCustomerId = generateCustomerId();

                    Customer customer = new Customer(
                            newCustomerId,
                            firstName,
                            surname,
                            address,
                            employed,
                            employerName,
                            companyAddress
                    );

                    String result = controller.addCustomer(customer);

                    if (result == null
                            || !result.toLowerCase().contains("successfully")) {

                        setStatus(
                                result == null
                                        ? "Customer registration failed."
                                        : result,
                                "#DC2626"
                        );

                        showMessage(
                                Alert.AlertType.ERROR,
                                "Registration failed",
                                result == null
                                        ? "The customer could not be saved."
                                        : result
                        );

                        return;
                    }

                    refreshCustomerList(customer);

                    setStatus(
                            "Customer registered successfully. Customer ID: "
                                    + newCustomerId,
                            "#16A34A"
                    );

                    showMessage(
                            Alert.AlertType.INFORMATION,
                            "Customer registered",
                            "Customer registered successfully.\n"
                                    + "Customer ID: " + newCustomerId
                                    + "\nEmployment status: "
                                    + employmentStatusText(employed)
                    );

                } catch (Exception ex) {

                    setStatus(
                            "Customer registration failed: "
                                    + ex.getMessage(),
                            "#DC2626"
                    );

                    showMessage(
                            Alert.AlertType.ERROR,
                            "Registration failed",
                            ex.getMessage() == null
                                    ? "The customer could not be saved."
                                    : ex.getMessage()
                    );
                }
            }
        });
    }

    // EMPLOYMENT STATUS DISPLAY
    private String employmentStatusText(boolean employed) {
        return employed ? "Employed" : "Unemployed";
    }

    // GENERATE NEXT CUSTOMER ID
    private int generateCustomerId() {

        int highestId = 1000;

        for (Customer customer : controller.getCustomers()) {

            if (customer != null) {
                highestId = Math.max(
                        highestId,
                        customer.getCustomerID()
                );
            }
        }

        return highestId + 1;
    }

    // REFRESH CUSTOMER LIST
    private void refreshCustomerList(Customer newCustomer) {

        List<Customer> customers = controller.getCustomers();

        customerBox.setItems(
                FXCollections.observableArrayList(customers)
        );

        customerBox.getSelectionModel().select(newCustomer);

        loadAccounts();
    }

    // DISPLAY ALERT MESSAGE
    private void showMessage(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(
                message == null ? "" : message
        );

        alert.showAndWait();
    }

    // LOAD CUSTOMER ACCOUNTS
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

        balanceLabel.setText("P0.00");
        accountTypeLabel.setText("No account selected");

        customerNameLabel.setText(
                customer.getFirstName() + " " + customer.getSurname()
        );

        transactionArea.clear();

        if (accounts.isEmpty()) {

            setStatus(
                    "This customer has no accounts.",
                    "#64748B"
            );

        } else {

            setStatus("Select an account.", "#64748B");
        }
    }

    // REFRESH ACCOUNT INFORMATION
    private void refreshAccountDetails() {

        Account account = accountBox.getValue();

        if (account == null) {
            return;
        }

        balanceLabel.setText(
                String.format("P%.2f", account.getBalance())
        );

        accountTypeLabel.setText(
                account.getClass().getSimpleName()
                        + "  |  " + account.getAccountNumber()
        );

        List<Transaction> transactions =
                controller.getTransactions(account.getAccountNumber());

        StringBuilder history = new StringBuilder();

        if (transactions.isEmpty()) {
            history.append("No transactions recorded yet.");
        }

        for (Transaction transaction : transactions) {

            history.append("ID: ")
                    .append(transaction.getTransactionId())
                    .append("  |  ")
                    .append(transaction.getTransactionType())
                    .append("  |  P")
                    .append(String.format("%.2f", transaction.getAmount()))
                    .append("  |  ")
                    .append(transaction.getDateTime())
                    .append("\n");
        }

        transactionArea.setText(history.toString());
    }

    // DEPOSIT AND WITHDRAWAL
    private void performTransaction(boolean isDeposit) {

        Account account = accountBox.getValue();

        if (account == null) {

            setStatus(
                    "Please select an account.",
                    "#DC2626"
            );

            return;
        }

        try {

            double amount = Double.parseDouble(
                    amountField.getText().trim()
            );

            String result;

            if (isDeposit) {

                result = controller.deposit(
                        account.getAccountNumber(),
                        amount
                );

            } else {

                result = controller.withdraw(
                        account.getAccountNumber(),
                        amount
                );

                if (account instanceof SavingsAccount
                        && amount > 0
                        && result.toLowerCase().contains("failed")) {

                    result = "Savings accounts do not allow withdrawals.";
                }
            }

            boolean successful =
                    result.toLowerCase().contains("successful");

            if (successful) {
                setStatus(result, "#16A34A");
            } else {
                setStatus(result, "#DC2626");
            }

            refreshAccountDetails();

            amountField.clear();

        } catch (NumberFormatException e) {

            setStatus(
                    "Please enter a valid numeric amount.",
                    "#DC2626"
            );
        }
    }

    // OPEN A NEW ACCOUNT
    private void performCreateAccount() {

        Customer customer = customerBox.getValue();

        if (customer == null) {

            setStatus(
                    "Please select a customer first.",
                    "#DC2626"
            );

            return;
        }

        String type = newTypeBox.getValue();

        if (type == null) {

            setStatus(
                    "Please choose an account type.",
                    "#DC2626"
            );

            return;
        }

        try {

            double openingDeposit = Double.parseDouble(
                    openingDepositField.getText().trim()
            );

            double overdraftLimit = 0;

            if ("Cheque".equals(type)
                    && !overdraftField.getText().isBlank()) {

                overdraftLimit = Double.parseDouble(
                        overdraftField.getText().trim()
                );
            }

            String result = controller.createAccount(
                    customer.getCustomerID(),
                    type,
                    openingDeposit,
                    newBranchField.getText().trim(),
                    overdraftLimit
            );

            boolean successful =
                    result.toLowerCase().contains("successfully");

            if (successful) {

                loadAccounts();

                newBranchField.clear();
                openingDepositField.clear();
                overdraftField.clear();
            }

            setStatus(
                    result,
                    successful ? "#16A34A" : "#DC2626"
            );

        } catch (NumberFormatException e) {

            setStatus(
                    "Please enter valid numbers for the amounts.",
                    "#DC2626"
            );
        }
    }

    // STATUS MESSAGE HELPER
    private void setStatus(String message, String color) {

        statusLabel.setText(message);
        statusLabel.setTextFill(Color.web(color));
    }

    // DESIGN HELPERS
    private Label sidebarItem(String text, boolean active) {

        Label item = new Label(text);
        item.setMaxWidth(Double.MAX_VALUE);
        item.setPadding(new Insets(12));

        item.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        if (active) {

            item.setTextFill(Color.web(GOLD));

            item.setStyle(
                    "-fx-background-color: #263750;" +
                    "-fx-background-radius: 7;"
            );

        } else {

            item.setTextFill(Color.web("#C2CCDA"));
        }

        return item;
    }

    private Label smallLabel(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        label.setTextFill(Color.web(MUTED));

        return label;
    }

    private Label cardHeading(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        label.setTextFill(Color.web("#C2CCDA"));

        return label;
    }

    private Label sectionHeading(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        label.setTextFill(Color.web(NAVY));

        return label;
    }

    private Label mutedLabel(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", 11));
        label.setTextFill(Color.web(MUTED));

        return label;
    }

    private String cardStyle() {

        return
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #E8ECF1;" +
                "-fx-border-radius: 12;";
    }

    private String controlStyle() {

        return
                "-fx-background-color: white;" +
                "-fx-border-color: #DCE2EA;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;" +
                "-fx-font-size: 12px;";
    }

    private void styleButton(Button button, String color) {

        button.setTextFill(Color.WHITE);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        button.setPadding(new Insets(12, 18, 12, 18));

        button.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
        );
    }
}
