
package Controller;

import model.Customer;
import model.Account;
import model.Transaction;
import model.InterestBearing;
import model.InvestmentAccount;
import model.ChequeAccount;

import Database.TransactionDAO;
import Database.AccountDAO;
import Database.CustomerDAO;

import java.util.ArrayList;
import java.util.List;

public class BankController {

    private List<Customer> customers = new ArrayList<>();

    private TransactionDAO transactionDAO = new TransactionDAO();
    private AccountDAO accountDAO = new AccountDAO();
    private CustomerDAO customerDAO = new CustomerDAO();

    // Register a new customer
    public void registerCustomer(Customer customer) {

        if (searchCustomer(customer.getCustomerID()) != null) {
            System.out.println("Customer already exists.");
            return;
        }

        if (customerDAO.addCustomer(customer)) {
            customers.add(customer);
            System.out.println("Customer registered successfully.");
        } else {
            System.out.println("Customer registration failed.");
        }
    }

    // Load customers and their accounts from the database
    public void loadCustomersFromDatabase() {

        customers = customerDAO.getAllCustomers();

        for (Customer customer : customers) {

            List<Account> accounts =
                    accountDAO.getAccountsByCustomer(
                            customer.getCustomerID()
                    );

            for (Account account : accounts) {
                customer.addAccount(account);
            }
        }

        System.out.println("Customers and accounts loaded successfully.");
    }

    // Search for a customer using their ID
    public Customer searchCustomer(int customerID) {

        for (Customer customer : customers) {
            if (customer.getCustomerID() == customerID) {
                return customer;
            }
        }

        return null;
    }

    // Retrieve all registered customers
    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers);
    }

    // Create an account for an existing customer
    public void createAccount(int customerID, Account account) {

        Customer customer = searchCustomer(customerID);

        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }

        // Investment accounts require an initial deposit of at least P500.
        if (account instanceof InvestmentAccount
                && account.getBalance() < 500.00) {

            System.out.println(
                    "Investment account rejected. "
                    + "Minimum opening deposit is P500.00."
            );
            return;
        }

        // Cheque accounts are only available to working customers.
        if (account instanceof ChequeAccount) {

            if (!customer.isEmployed()) {
                System.out.println(
                        "Cheque account rejected. "
                        + "Customer must be employed."
                );
                return;
            }

            if (customer.getEmployerName() == null
                    || customer.getEmployerName().isBlank()
                    || customer.getCompanyAddress() == null
                    || customer.getCompanyAddress().isBlank()) {

                System.out.println(
                        "Cheque account rejected. "
                        + "Employer name and company address are required."
                );
                return;
            }
        }

        if (accountDAO.addAccount(account, customerID)) {
            customer.addAccount(account);
            System.out.println("Account created successfully.");
        } else {
            System.out.println("Account creation failed.");
        }
    }

    // Search for an account using its account number
    public Account searchAccount(String accountNumber) {

        for (Customer customer : customers) {
            for (Account account : customer.getAccounts()) {

                if (account.getAccountNumber().equals(accountNumber)) {
                    return account;
                }
            }
        }

        return null;
    }

    // Save new transactions and update account balance
    private void saveNewTransactions(Account account, int previousCount) {

        List<Transaction> history = account.getTransactionHistory();

        for (int i = previousCount; i < history.size(); i++) {
            transactionDAO.addTransaction(history.get(i));
        }

        accountDAO.updateAccount(account);
    }

    // Deposit money into an account
    public void depositMoney(String accountNumber, double amount) {

        Account account = searchAccount(accountNumber);

        if (account == null) {
            System.out.println("Account not found.");
            return;
        }

        int previousCount = account.getTransactionHistory().size();

        if (account.deposit(amount)) {
            saveNewTransactions(account, previousCount);
            System.out.println("Deposit successful.");
        } else {
            System.out.println("Invalid deposit amount.");
        }
    }

    // Withdraw money from an account
    public void withdrawMoney(String accountNumber, double amount) {

        Account account = searchAccount(accountNumber);

        if (account == null) {
            System.out.println("Account not found.");
            return;
        }

        int previousCount = account.getTransactionHistory().size();

        if (account.withdraw(amount)) {
            saveNewTransactions(account, previousCount);
            System.out.println("Withdrawal successful.");
        } else {
            System.out.println(
                    "Withdrawal failed. Insufficient funds or invalid amount."
            );
        }
    }

    // Retrieve transaction history from the database
    public List<Transaction> getTransactionHistory(String accountNumber) {

        Account account = searchAccount(accountNumber);

        if (account != null) {
            return transactionDAO.getTransactionsByAccount(
                    accountNumber, account
            );
        }

        return new ArrayList<>();
    }

    // Apply monthly interest to eligible accounts
    public void applyMonthlyInterest() {

        for (Customer customer : customers) {
            for (Account account : customer.getAccounts()) {

                if (account instanceof InterestBearing) {

                    int previousCount =
                            account.getTransactionHistory().size();

                    InterestBearing interestAccount =
                            (InterestBearing) account;

                    interestAccount.applyInterest();

                    saveNewTransactions(account, previousCount);

                    System.out.println(
                            "Monthly interest applied to account: "
                            + account.getAccountNumber()
                    );
                }
            }
        }

        System.out.println("Monthly interest process completed.");
    }
}
