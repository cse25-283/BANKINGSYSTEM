
import Controller.BankController;
import Database.DatabaseConnection;
import Database.CustomerDAO;
import model.Customer;
import model.SavingsAccount;
import model.InvestmentAccount;
import model.ChequeAccount;
import model.Transaction;

public class Main {

    public static void main(String[] args) {

        // Test database connection
        DatabaseConnection.getConnection();

        // Create bank controller
        BankController bank = new BankController();

        // Register a customer
        Customer customer = new Customer(
                1001,
                "Logan",
                "Obonye",
                "Gaborone"
        );

        bank.registerCustomer(customer);

        // Test customer database operations
        CustomerDAO customerDAO = new CustomerDAO();

        System.out.println("\n--- CUSTOMER DATABASE TEST ---");

        boolean saved = customerDAO.addCustomer(customer);
        System.out.println("Customer saved: " + saved);

        System.out.println("Customers in database: "
                + customerDAO.getAllCustomers().size());

        // Create accounts
        SavingsAccount savings = new SavingsAccount(
                "SAV001", 1000.00, "Gaborone"
        );

        InvestmentAccount investment = new InvestmentAccount(
                "INV001", 2000.00, "Gaborone"
        );

        ChequeAccount cheque = new ChequeAccount(
                "CHQ001", 1000.00, "Gaborone", 500.00
        );

        // Register accounts
        bank.createAccount(1001, savings);
        bank.createAccount(1001, investment);
        bank.createAccount(1001, cheque);

        // Perform savings transactions
        System.out.println("\n--- SAVINGS TRANSACTIONS ---");

        bank.depositMoney("SAV001", 500.00);
        bank.withdrawMoney("SAV001", 200.00);

        // Apply monthly interest
        System.out.println("\n--- MONTHLY INTEREST ---");
        bank.applyMonthlyInterest();

        // Test cheque account overdraft
        System.out.println("\n--- CHEQUE ACCOUNT OVERDRAFT TEST ---");

        System.out.println("Starting balance: P" + cheque.getBalance());
        System.out.println("Overdraft limit: P" + cheque.getOverdraftLimit());

        // Test 1: Withdraw within available balance
        System.out.println("\nTest 1: Withdraw P400");
        System.out.println("Withdrawal result: " + cheque.withdraw(400.00));
        System.out.println("Balance: P" + cheque.getBalance());

        // Test 2: Use overdraft
        System.out.println("\nTest 2: Withdraw P900");
        System.out.println("Withdrawal result: " + cheque.withdraw(900.00));
        System.out.println("Balance: P" + cheque.getBalance());

        // Test 3: Exceed overdraft limit
        System.out.println("\nTest 3: Withdraw P300");
        System.out.println("Withdrawal result: " + cheque.withdraw(300.00));
        System.out.println("Balance: P" + cheque.getBalance());

        // Display account balances
        System.out.println("\n--- FINAL ACCOUNT BALANCES ---");

        System.out.println("Savings Balance: P" + savings.getBalance());
        System.out.println("Investment Balance: P" + investment.getBalance());
        System.out.println("Cheque Balance: P" + cheque.getBalance());

        // Display savings transaction history
        System.out.println("\n--- SAVINGS TRANSACTION HISTORY ---");

        for (Transaction transaction :
                bank.getTransactionHistory("SAV001")) {
            transaction.recordTransaction();
        }

        // Display investment transaction history
        System.out.println("\n--- INVESTMENT TRANSACTION HISTORY ---");

        for (Transaction transaction :
                bank.getTransactionHistory("INV001")) {
            transaction.recordTransaction();
        }

        // Display cheque transaction history
        System.out.println("\n--- CHEQUE TRANSACTION HISTORY ---");

        for (Transaction transaction :
                bank.getTransactionHistory("CHQ001")) {
            transaction.recordTransaction();
        }
    }
}
