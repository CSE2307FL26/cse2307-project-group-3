package main;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Set;

public class Customer {

    private final String customerName;
    private final String username;
    private String password;
    private final Set<String> accountNumbers;
    private final HashMap<String, String> linkedAccounts;
    private final int referralCode;

    public Customer(String customerName, String username, String password) {
        this.customerName = customerName;
        this.username = username;
        this.password = password;
        accountNumbers = new LinkedHashSet<>();
        linkedAccounts = new HashMap<>();
        referralCode = username.hashCode() & Integer.MAX_VALUE;
    }

    public void addAccountNumber(String accountNumber) {
        accountNumbers.add(accountNumber);
    }

    public boolean ownsAccount(String accountNumber) {
        return accountNumbers.contains(accountNumber);
    }

    public boolean removeAccountNumber(String accountNumber) {
        if (!accountNumbers.remove(accountNumber)) {
            return false;
        }
        linkedAccounts.remove(accountNumber);
        for (String number : accountNumbers) {
            if (accountNumber.equals(linkedAccounts.get(number))) {
                linkedAccounts.remove(number);
            }
        }
        return true;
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
        return new LinkedHashSet<>(accountNumbers);
    }

    public boolean authenticate(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public boolean changePassword(String currentPassword, String newPassword) {
        if (!password.equals(currentPassword) || newPassword == null || newPassword.isBlank()) {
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
        return referralCode;
    }
}