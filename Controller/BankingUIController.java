
package Controller;

import model.Account;
import model.Customer;
import model.Transaction;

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

    public void applyMonthlyInterest() {
        bankController.applyMonthlyInterest();
    }
}
