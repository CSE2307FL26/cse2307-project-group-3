package main;

import java.util.HashMap;
import java.util.List;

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
        String accountNumber = String.valueOf(nextAccountNumber++);
        accounts.put(accountNumber, new BankAccount());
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
        if (!withdrawWithBackup(customer, senderAccount, amount)) {
            return false;
        }
        receiver.deposit(amount);
        return true;
    }

    public String createJointAccount(Customer customer, Customer otherCustomer) {
        if (otherCustomer == null || customer == otherCustomer) {
            return null;
        }
        String accountNumber = createAdditionalAccount(customer);
        otherCustomer.addAccountNumber(accountNumber);

        return accountNumber;
    }

    public boolean isJointAccount(String accountNumber, List<Customer> customers) {
        if (!accounts.containsKey(accountNumber)) {
            return false;
        }
        int numberOfOwners = 0;

        for (Customer customer : customers) {
            if (customer.ownsAccount(accountNumber)) {
                numberOfOwners++;
            }
        }
        return numberOfOwners > 1;
    }

    public boolean linkAccounts(Customer customer, String accountNumber, String backupAccountNumber) {
        BankAccount account = getAccountForCustomer(customer, accountNumber);
        BankAccount backup = getAccountForCustomer(customer, backupAccountNumber);

        if (account == null || backup == null || account == backup) {
            return false;
        }
        customer.linkAccount(accountNumber, backupAccountNumber);
        return true;
    }

    public boolean withdrawWithBackup(Customer customer, String accountNumber, double amount) {
        BankAccount account = getAccountForCustomer(customer, accountNumber);

        if (account == null || account.isFrozen() || !Double.isFinite(amount) || amount <= 0) {
            return false;
        }
        double needed = amount - account.getBalance();

        if (needed > 0 && !useBackupAccount(customer, accountNumber, needed)) {
            return false;
        }
        account.withdraw(amount);
        return true;
    }

    private boolean useBackupAccount(Customer customer, String accountNumber, double needed) {
        BankAccount account = getAccountForCustomer(customer, accountNumber);
        BankAccount backup = getAccountForCustomer(customer, customer.getLinkedAccount(accountNumber));

        if (backup == null || backup == account || backup.isFrozen() || backup.getBalance() < needed) {
            return false;
        }
        backup.withdraw(needed);
        account.deposit(needed);
        return true;
    }
}