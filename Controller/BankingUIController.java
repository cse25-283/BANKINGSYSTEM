
package Controller;

import model.Account;
import model.Customer;
import model.Transaction;
import model.SavingsAccount;
import model.InvestmentAccount;
import model.ChequeAccount;

import java.util.List;

public class BankingUIController {

    private final BankController bankController;

    // CONSTRUCTOR
    public BankingUIController() {
        bankController = new BankController();
        bankController.loadCustomersFromDatabase();
    }

    // REGISTER NEW CUSTOMER
    public String addCustomer(Customer customer) {

        if (customer == null) {
            return "Invalid customer details.";
        }

        if (customer.getCustomerID() <= 0) {
            return "Invalid customer ID.";
        }

        if (bankController.searchCustomer(customer.getCustomerID()) != null) {
            return "Customer already exists.";
        }

        bankController.registerCustomer(customer);

        return "Customer registered successfully.";
    }

    // GET ALL CUSTOMERS
    public List<Customer> getCustomers() {
        return bankController.getAllCustomers();
    }

    // GET ACCOUNTS BELONGING TO A CUSTOMER
    public List<Account> getAccounts(int customerID) {

        if (customerID <= 0) {
            return List.of();
        }

        Customer customer = bankController.searchCustomer(customerID);

        if (customer == null) {
            return List.of();
        }

        return customer.getAccounts();
    }

    // GET TRANSACTION HISTORY
    public List<Transaction> getTransactions(String accountNumber) {

        if (accountNumber == null || accountNumber.isBlank()) {
            return List.of();
        }

        return bankController.getTransactionHistory(accountNumber.trim());
    }

    // CREATE NEW ACCOUNT
    public String createAccount(
            int customerID,
            String accountType,
            double balance,
            String branch,
            double overdraftLimit) {

        if (customerID <= 0) {
            return "Enter a valid customer ID.";
        }

        if (accountType == null || accountType.isBlank()) {
            return "Please choose an account type.";
        }

        if (branch == null || branch.isBlank()) {
            return "Branch is required.";
        }

        if (!Double.isFinite(balance)
                || !Double.isFinite(overdraftLimit)) {
            return "Enter valid numeric values.";
        }

        if (balance < 0 || overdraftLimit < 0) {
            return "Balance and overdraft cannot be negative.";
        }

        if (!accountType.equals("Savings")
                && !accountType.equals("Investment")
                && !accountType.equals("Cheque")) {
            return "Invalid account type.";
        }

        if (!accountType.equals("Cheque") && overdraftLimit != 0) {
            return "Overdraft is only applicable to Cheque accounts.";
        }

        Customer customer = bankController.searchCustomer(customerID);

        if (customer == null) {
            return "Customer not found.";
        }

        String accountNumber =
                bankController.generateAccountNumber(customerID, accountType);

        if (accountNumber == null || accountNumber.isBlank()) {
            return "Unable to generate account number.";
        }

        Account account;

        switch (accountType) {

            case "Savings":
                account = new SavingsAccount(
                        accountNumber,
                        balance,
                        branch.trim()
                );
                break;

            case "Investment":
                account = new InvestmentAccount(
                        accountNumber,
                        balance,
                        branch.trim()
                );
                break;

            case "Cheque":
                account = new ChequeAccount(
                        accountNumber,
                        balance,
                        branch.trim(),
                        overdraftLimit
                );
                break;

            default:
                return "Invalid account type.";
        }

        String result = bankController.createAccount(customerID, account);

        if (result != null &&
                result.startsWith("Account created successfully")) {

            return result + " Account number: " + accountNumber + ".";
        }

        return result == null ? "Account creation failed." : result;
    }

    // DEPOSIT MONEY
    public String deposit(String accountNumber, double amount) {

        if (accountNumber == null || accountNumber.isBlank()) {
            return "Enter an account number.";
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            return "Enter a valid amount greater than zero.";
        }

        Account account = bankController.searchAccount(accountNumber.trim());

        if (account == null) {
            return "Account not found.";
        }

        double previousBalance = account.getBalance();

        bankController.depositMoney(accountNumber.trim(), amount);

        if (account.getBalance() > previousBalance) {
            return "Deposit successful.";
        }

        return "Deposit failed.";
    }

    // WITHDRAW MONEY
    public String withdraw(String accountNumber, double amount) {

        if (accountNumber == null || accountNumber.isBlank()) {
            return "Enter an account number.";
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            return "Enter a valid amount greater than zero.";
        }

        Account account = bankController.searchAccount(accountNumber.trim());

        if (account == null) {
            return "Account not found.";
        }

        double previousBalance = account.getBalance();

        bankController.withdrawMoney(accountNumber.trim(), amount);

        if (account.getBalance() < previousBalance) {
            return "Withdrawal successful.";
        }

        return "Withdrawal failed. Check the account balance and withdrawal rules.";
    }

    // APPLY MONTHLY INTEREST
    public void applyMonthlyInterest() {
        bankController.applyMonthlyInterest();
    }
}
