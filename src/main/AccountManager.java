package main;

import java.util.HashMap;

public class AccountManager {

    private final HashMap<String, BankAccount> accounts;
    private int nextAccountNumber;

    public AccountManager() {
        accounts = new HashMap<String, BankAccount>();
        nextAccountNumber = 1001;
    }

    public void registerExistingAccount(String accountNumber, BankAccount account) {
        accounts.put(accountNumber, account);
    }

    public BankAccount getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    public BankAccount getAccountForCustomer(Customer customer, String accountNumber) {
        if (!customer.ownsAccount(accountNumber)) {
            return null;
        }
        return getAccount(accountNumber);
    }

    public String createAdditionalAccount(Customer customer) {
        while (accounts.containsKey(String.valueOf(nextAccountNumber))) {
            nextAccountNumber++;
        }
        String accountNumber = String.valueOf(nextAccountNumber);
        nextAccountNumber++;

        BankAccount account = new BankAccount();
        registerExistingAccount(accountNumber, account);
        customer.addAccountNumber(accountNumber);

        return accountNumber;
    }

    public boolean closeAccount(Customer customer, String accountNumber) {
        BankAccount account = getAccountForCustomer(customer, accountNumber);

        if (account == null || account.getBalance() != 0) {
            return false;
        }
        accounts.remove(accountNumber);
        customer.removeAccountNumber(accountNumber);

        return true;
    }

    public boolean transferMoney(Customer customer, String senderAccount, String receiverAccount, double amount) {
        BankAccount receiver = getAccount(receiverAccount);

        if (receiver == null || senderAccount.equals(receiverAccount)) {
            return false;
        }
        if (!withdrawWithBackup(customer, senderAccount, amount, true)) {
            return false;
        }

        receiver.transferIn(amount);
        return true;
    }

    public String createJointAccount(Customer customer, Customer otherCustomer) {
        if (otherCustomer == null || customer == otherCustomer) {
            return null;
        }
        String accountNumber = createAdditionalAccount(customer);
        BankAccount account = getAccount(accountNumber);

        otherCustomer.addAccountNumber(accountNumber);
        account.setJoint(true);

        return accountNumber;
    }

    public boolean linkAccounts(Customer customer, String accountNumber, String backupAccountNumber) {
        BankAccount account = getAccountForCustomer(customer, accountNumber);
        BankAccount backupAccount = getAccountForCustomer(customer, backupAccountNumber);

        if (account == null || backupAccount == null || account == backupAccount) {
            return false;
        }
        customer.linkAccount(accountNumber, backupAccountNumber);
        return true;
    }

    public boolean withdrawWithBackup(Customer customer, String accountNumber, double amount) {
        return withdrawWithBackup(customer, accountNumber, amount, false);
    }

    public boolean withdrawWithBackup(Customer customer, String accountNumber, double amount, boolean isTransfer) {
        BankAccount account = getAccountForCustomer(customer, accountNumber);

        if (account == null || account.isFrozen() || !Double.isFinite(amount) || amount <= 0) {
            return false;   
        }

        if (amount > account.getBalance()) {
            double needed = amount - account.getBalance();
            if (!useBackupAccount(customer, accountNumber, needed)) {
                return false;
            }
        }

        if (isTransfer) {
            account.transferOut(amount);
        }
        else {
            account.withdraw(amount);
        }

        return true;
    }

    private boolean useBackupAccount(Customer customer, String accountNumber, double needed) {
        BankAccount account = getAccountForCustomer(customer, accountNumber);
        String backupNumber = customer.getLinkedAccount(accountNumber);
        BankAccount backupAccount = getAccountForCustomer(customer, backupNumber);

        if (backupAccount == null || backupAccount == account || backupAccount.isFrozen() || backupAccount.getBalance() < needed) {
            return false;
        }
        backupAccount.transferOut(needed);
        account.transferIn(needed);

        return true;
    }
}