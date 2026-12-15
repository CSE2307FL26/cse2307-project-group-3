package main;

import java.util.ArrayList;

public class Bank {

    private static final String ADMIN_PASSWORD = "admin123";

    private final ArrayList<Customer> customers;
    private final AccountManager accountManager;
    private boolean adminLoggedIn;

    private double referralBonusAmount = 10.0;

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
        Customer customer = findCustomerByUsername(username);

        if (customer != null && customer.authenticate(username, password)) {
            return customer;
        }
        return null;
    }

    public Customer findCustomerByUsername(String username) {
        for (Customer customer : customers) {
            if (customer.getUsername().equals(username)) {
                return customer;
            }
        }
        return null;
    }

    public Customer addCustomer(String customerName, String username, String password) {
        if (!adminLoggedIn || customerName.trim().isEmpty() || username.trim().isEmpty() || password.isEmpty()) {
            return null;
        }
        if (findCustomerByUsername(username) != null) {
            return null;
        }
        Customer customer = new Customer(customerName, username, password);
        registerExistingCustomer(customer);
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

    public boolean collectFees(String accountNumber, double amount) {
        BankAccount account = accountManager.getAccount(accountNumber);

        if (!adminLoggedIn || account == null) {
            return false;
        }
        if (!Double.isFinite(amount) || amount <= 0 || amount > account.getBalance() || account.isFrozen()) {
            return false;
        }
        account.withdraw(amount);
        return true;
    }

    public boolean depositInterest(String accountNumber, double amount) {
        BankAccount account = accountManager.getAccount(accountNumber);

        if (!adminLoggedIn || account == null || !Double.isFinite(amount) || amount <= 0) {
            return false;
        }
        account.deposit(amount);
        return true;
    }

    public boolean setAccountFrozen(String accountNumber, boolean frozen) {
        BankAccount account = accountManager.getAccount(accountNumber);

        if (!adminLoggedIn || account == null || account.isFrozen() == frozen) {
            return false;
        }
        account.setFrozen(frozen);
        return true;
    }

    private Customer findCustomerByReferralCode(int referralCode) {
        for (Customer customer : customers) {
            if (customer.getReferralCode() == referralCode) {
                return customer;
            }
        }
        return null;
    }

    public boolean depositReferralBonus(int referralCode) {
        Customer referrer = findCustomerByReferralCode(referralCode);
        if (referrer == null) {
            return false;
        }
        for (String accountNumber : referrer.getAccountNumbers()) {
            BankAccount account = accountManager.getAccount(accountNumber);
            if (account != null) {
                account.deposit(referralBonusAmount);
                return true;
            }
        }
        return false;
    }

    private boolean reverseBalance(BankAccount account, String type, double amount) {
        if (type.equals("Deposit:") || type.equals("Transfer: Received")) {
            if (amount > account.getBalance() || account.isFrozen()) {
                return false;
            }
            account.setBalance(account.getBalance() - amount);
        } else if (type.equals("Withdrawal:") || type.equals("Transfer: Sent")) {
            account.setBalance(account.getBalance() + amount);
        } else {
            return false;
        }
        return true;
    }

    private boolean processTransactionReversal(BankAccount account, String transaction) {
        String[] parts = transaction.split("\\$");
        
        String type = parts[0].trim();
        double amount = Double.parseDouble(parts[1].trim());
        return reverseBalance(account, type, amount);
    }

    public boolean reverseTransaction(String accountNumber, int transactionIndex) {
        BankAccount account = accountManager.getAccount(accountNumber);

        if (!adminLoggedIn || account == null) {
            return false;
        }

        ArrayList<String> transactionHistory = account.getTransactionHistory();
        if (transactionIndex < 0 || transactionIndex >= transactionHistory.size()) {
            return false;
        }

        if (!processTransactionReversal(account, transactionHistory.get(transactionIndex))) {
            return false;
        }
        account.removeTransactionById(transactionIndex);
        return true;
    }

    
}