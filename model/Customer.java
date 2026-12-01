


package model;

import java.util.ArrayList;
import java.util.List;

public class Customer {

    private int customerID;
    private String firstName;
    private String surname;
    private String address;

    private boolean employed;
    private String employerName;
    private String companyAddress;

    private List<Account> accounts = new ArrayList<>();

    // Constructor for existing customers.
    public Customer(int customerID, String firstName,
                    String surname, String address) {
        this(customerID, firstName, surname, address,
                false, null, null);
    }

    // Constructor including employment details.
    public Customer(int customerID, String firstName,
                    String surname, String address,
                    boolean employed, String employerName,
                    String companyAddress) {

        this.customerID = customerID;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.employed = employed;
        this.employerName = employerName;
        this.companyAddress = companyAddress;
    }

    // Getters.
    public int getCustomerID() {
        return customerID;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getSurname() {
        return surname;
    }

    public String getAddress() {
        return address;
    }

    public boolean isEmployed() {
        return employed;
    }

    public String getEmployerName() {
        return employerName;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    // Add account.
    public void addAccount(Account account) {
        accounts.add(account);
    }
}