
import Controller.BankController;
import Database.DatabaseConnection;
import model.Account;
import model.ChequeAccount;
import model.Transaction;

public class Main {

    public static void main(String[] args) {

        DatabaseConnection.getConnection();

        BankController bank = new BankController();
        bank.loadCustomersFromDatabase();

        Account savings = bank.searchAccount("SAV001");
        Account investment = bank.searchAccount("INV001");
        Account cheque = bank.searchAccount("CHQ001");

        if (savings == null || investment == null || cheque == null) {
            System.out.println("Error: Could not load all bank accounts.");
            return;
        }

        System.out.println("\n--- ACCOUNT BALANCES ---");
        System.out.printf("Savings: P%.2f%n", savings.getBalance());
        System.out.printf("Investment: P%.2f%n", investment.getBalance());
        System.out.printf("Cheque: P%.2f%n", cheque.getBalance());

        System.out.printf("Overdraft Limit: P%.2f%n",
                ((ChequeAccount) cheque).getOverdraftLimit());

        System.out.println("\n--- SAVINGS TRANSACTION HISTORY ---");
        for (Transaction transaction : bank.getTransactionHistory("SAV001")) {
            transaction.recordTransaction();
        }

        System.out.println("\n--- INVESTMENT TRANSACTION HISTORY ---");
        for (Transaction transaction : bank.getTransactionHistory("INV001")) {
            transaction.recordTransaction();
        }

        System.out.println("\n--- CHEQUE TRANSACTION HISTORY ---");
        for (Transaction transaction : bank.getTransactionHistory("CHQ001")) {
            transaction.recordTransaction();
        }
    }
}
