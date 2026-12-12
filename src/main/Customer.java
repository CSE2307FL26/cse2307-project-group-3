package main;

import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;

public class Customer {

    private final String customerName;
    private final String username;
    private String password;
    private final Set<String> accountNumbers;
    private final HashMap<String, String> linkedAccounts;
    final private int ReferralCode;

    public Customer(String customerName, String username, String password) {
        this.customerName = customerName;
        this.username = username;
        this.password = password;
        accountNumbers = new HashSet<String>();
        linkedAccounts = new HashMap<String, String>();
        this.ReferralCode = Math.abs(customerName.hashCode());
    }

    public void addAccountNumber(String accountNumber) {
        accountNumbers.add(accountNumber);
    }

    public boolean ownsAccount(String accountNumber) {
        return accountNumbers.contains(accountNumber);
    }

    public boolean removeAccountNumber(String accountNumber) {
        return accountNumbers.remove(accountNumber);
    }

    public int getNumberOfAccounts() {
        return accountNumbers.size();
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getUsername() {
        return username;
    }

    public Set<String> getAccountNumbers() {
        return new HashSet<String>(accountNumbers);
    }

    public boolean authenticate(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public boolean changePassword(String currentPassword, String newPassword) {
        if (!password.equals(currentPassword) || newPassword.isBlank()) {
            return false;
        }

        password = newPassword;
        return true;
    }

    public void linkAccount(String accountNumber, String backupAccountNumber) {
        linkedAccounts.put(accountNumber, backupAccountNumber);
    }

    public String getLinkedAccount(String accountNumber) {
        return linkedAccounts.get(accountNumber);
    }

    public int getReferralCode() {
        return ReferralCode;
    }
}