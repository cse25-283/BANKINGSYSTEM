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

    public BankingUIController() {
        bankController = new BankController();
        bankController.loadCustomersFromDatabase();
    }

    public List<Customer> getCustomers() {
        return bankController.getAllCustomers();
    }

    public List<Account> getAccounts(int customerID) {
        Customer customer = bankController.searchCustomer(customerID);

        if (customer == null) {
            return List.of();
        }

        return customer.getAccounts();
    }

    public List<Transaction> getTransactions(String accountNumber) {
        return bankController.getTransactionHistory(accountNumber);
    }

    // CREATE NEW ACCOUNT
    public String createAccount(
            int customerID,
            String accountType,
            double balance,
            String branch,
            double overdraftLimit) {

        if (accountType == null) {
            return "Please choose an account type.";
        }

        if (branch == null || branch.isBlank()) {
            return "Branch is required.";
        }

        if (balance < 0 || overdraftLimit < 0) {
            return "Balance and overdraft cannot be negative.";
        }

        Customer customer = bankController.searchCustomer(customerID);

        if (customer == null) {
            return "Customer not found.";
        }

        // The account number is generated automatically
        String accountNumber =
                bankController.generateAccountNumber(customerID, accountType);

        if (accountNumber == null) {
            return "Invalid account type.";
        }

        Account account;

        switch (accountType) {

            case "Savings":
                account = new SavingsAccount(
                        accountNumber, balance, branch);
                break;

            case "Investment":
                account = new InvestmentAccount(
                        accountNumber, balance, branch);
                break;

            case "Cheque":
                account = new ChequeAccount(
                        accountNumber, balance, branch, overdraftLimit);
                break;

            default:
                return "Invalid account type.";
        }

        String result = bankController.createAccount(customerID, account);

        if (result.startsWith("Account created successfully")) {
            return result + " Account number: " + accountNumber + ".";
        }

        return result;
    }

    // DEPOSIT
    public String deposit(String accountNumber, double amount) {

        if (amount <= 0) {
            return "Enter a valid amount greater than zero.";
        }

        Account account = bankController.searchAccount(accountNumber);

        if (account == null) {
            return "Account not found.";
        }

        double previousBalance = account.getBalance();

        bankController.depositMoney(accountNumber, amount);

        if (account.getBalance() > previousBalance) {
            return "Deposit successful.";
        }

        return "Deposit failed.";
    }

    // WITHDRAW
    public String withdraw(String accountNumber, double amount) {

        if (amount <= 0) {
            return "Enter a valid amount greater than zero.";
        }

        Account account = bankController.searchAccount(accountNumber);

        if (account == null) {
            return "Account not found.";
        }

        double previousBalance = account.getBalance();

        bankController.withdrawMoney(accountNumber, amount);

        if (account.getBalance() < previousBalance) {
            return "Withdrawal successful.";
        }

        return "Withdrawal failed. Check the account balance and withdrawal rules.";
    }

    // APPLY INTEREST
    public void applyMonthlyInterest() {
        bankController.applyMonthlyInterest();
    }
}