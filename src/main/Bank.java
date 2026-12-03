package main;

import java.util.ArrayList;

public class Bank {

    private static final String ADMIN_PASSWORD = "admin123";

    private final ArrayList<Customer> customers;
    private final AccountManager accountManager;
    private boolean adminLoggedIn;

    public Bank() {
        customers = new ArrayList<Customer>();
        accountManager = new AccountManager();
        adminLoggedIn = false;
    }

    public AccountManager getAccountManager() {
        return accountManager;
    }

    public void registerExistingCustomer(Customer customer) {
        customers.add(customer);
    }

    public boolean authenticateAdminLogin(String password) {
        adminLoggedIn = ADMIN_PASSWORD.equals(password);
        return adminLoggedIn;
    }

    public void logoutAdmin() {
        adminLoggedIn = false;
    }

    public Customer authenticateCustomer(String username, String password) {
        for (Customer customer : customers) {
            if (customer.authenticate(username, password)) {
                return customer;
            }
        }
        return null;
    }

    public boolean usernameExists(String username) {
        return findCustomerByUsername(username) != null;
    }

    private Customer findCustomerByUsername(String username) {
        for (Customer customer : customers) {
            if (customer.getUsername().equals(username)) {
                return customer;
            }
        }
        return null;
    }

    public Customer addCustomer(String customerName, String username, String password) {
        if (!adminLoggedIn || customerName.trim().isEmpty()
                || username.trim().isEmpty() || password.isEmpty()
                || usernameExists(username)) {
            return null;
        }
        Customer customer = new Customer(customerName, username, password);
        customers.add(customer);
        accountManager.createAdditionalAccount(customer);

        return customer;
    }

    public int getNumberOfCustomers() {
        return customers.size();
    }

    public ArrayList<Customer> getCustomers() {
        if (!adminLoggedIn) {
            return null;
        }
        return new ArrayList<Customer>(customers);
    }

    public boolean collectFees(String accountNumber, double feeAmount) {
        BankAccount account = accountManager.getAccount(accountNumber);

        if (!adminLoggedIn || account == null
                || !Double.isFinite(feeAmount) || feeAmount <= 0
                || feeAmount > account.getBalance() || account.isFrozen()) {
            return false;
        }
        account.withdraw(feeAmount);
        return true;
    }

    public boolean depositInterest(String accountNumber, double interestAmount) {
        BankAccount account = accountManager.getAccount(accountNumber);

        if (!adminLoggedIn || account == null || !Double.isFinite(interestAmount) || interestAmount <= 0) {
            return false;
        }
        account.deposit(interestAmount);
        return true;
    }

    public boolean freezeAccount(String accountNumber) {
        BankAccount account = accountManager.getAccount(accountNumber);

        if (!adminLoggedIn || account == null || account.isFrozen()) {
            return false;
        }
        account.freezeAccount();
        return true;
    }

    public boolean unfreezeAccount(String accountNumber) {
        BankAccount account = accountManager.getAccount(accountNumber);

        if (!adminLoggedIn || account == null || !account.isFrozen()) {
            return false;
        }
        account.unfreezeAccount();
        return true;
    }

    public String createJointAccount(Customer customer, String otherUsername) {
        if (!customers.contains(customer)) {
            return null;
        }
        Customer otherCustomer = findCustomerByUsername(otherUsername);
        return accountManager.createJointAccount(customer, otherCustomer);
    }

    public boolean isJointAccount(String accountNumber) {
        return accountManager.isJointAccount(accountNumber, customers);
    }
}