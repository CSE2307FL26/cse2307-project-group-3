package main;

import java.util.ArrayList;

public class Bank {

    private static final String ADMIN_PASSWORD = "admin123";
    private static final double REFERRAL_BONUS = 10.0;

    private final ArrayList<Customer> customers;
    private final AccountManager accountManager;
    private boolean adminLoggedIn;

    public Bank() {
        customers = new ArrayList<>();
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
        if (!adminLoggedIn || customerName == null || username == null || password == null) {
            return null;
        }
        if (customerName.isBlank() || username.isBlank() || password.isBlank()) {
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
        return new ArrayList<>(customers);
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
        if (!Double.isFinite(account.getBalance() + amount)) {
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

    private BankAccount getReferralAccount(Customer customer) {
        for (String accountNumber : customer.getAccountNumbers()) {
            BankAccount account = accountManager.getAccountForCustomer(customer, accountNumber);
            if (account != null) {
                return account;
            }
        }
        return null;
    }

    public boolean depositReferralBonus(int referralCode, Customer newCustomer) {
        if (!adminLoggedIn || newCustomer == null) {
            return false;
        }
        Customer referrer = findCustomerByReferralCode(referralCode);
        if (referrer == null || referrer == newCustomer) {
            return false;
        }
        BankAccount referrerAccount = getReferralAccount(referrer);
        BankAccount newAccount = getReferralAccount(newCustomer);
        if (referrerAccount == null || newAccount == null) {
            return false;
        }
        referrerAccount.deposit(REFERRAL_BONUS);
        newAccount.deposit(REFERRAL_BONUS);
        return true;
    }

    private boolean reverseBalance(BankAccount account, String type, double amount) {
        if (type.equals("Deposit:")) {
            if (amount > account.getBalance() || account.isFrozen()) {
                return false;
            }
            account.setBalance(account.getBalance() - amount);
        } else if (type.equals("Withdrawal:")) {
            if (!Double.isFinite(account.getBalance() + amount)) {
                return false;
            }
            account.setBalance(account.getBalance() + amount);
        } else {
            return false;
        }
        return true;
    }

    private boolean processTransactionReversal(BankAccount account, String transaction) {
        String[] parts = transaction.split("\\$");
        if (parts.length != 2) {
            return false;
        }
        try {
            String type = parts[0].trim();
            double amount = Double.parseDouble(parts[1].trim());
            if (!Double.isFinite(amount) || amount <= 0) {
                return false;
            }
            return reverseBalance(account, type, amount);
        } catch (NumberFormatException exception) {
            return false;
        }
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