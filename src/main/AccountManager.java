package main;

import java.util.HashMap;
import java.util.Locale;
import java.util.Set;

public class AccountManager {

    private final HashMap<String, BankAccount> accounts;
    private final HashMap<String, Double> exchangeRates;
    private int nextAccountNumber;

    public AccountManager() {
        accounts = new HashMap<>();
        nextAccountNumber = 1001;
        exchangeRates = new HashMap<>();
        exchangeRates.put("USD", 1.0);
        exchangeRates.put("EUR", 0.86);
        exchangeRates.put("GBP", 0.75);
        exchangeRates.put("CNY", 7.10);
        exchangeRates.put("JPY", 150.0);
        exchangeRates.put("CAD", 1.38);
    }

    public void registerExistingAccount(String accountNumber, BankAccount account) {
        accounts.put(accountNumber, account);
    }

    public BankAccount getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    public BankAccount getAccountForCustomer(Customer customer, String accountNumber) {
        if (customer == null || accountNumber == null || !customer.ownsAccount(accountNumber)) {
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
        if (account.isJoint()) {
            return false;
        }
        accounts.remove(accountNumber);
        customer.removeAccountNumber(accountNumber);
        return true;
    }

    public void setThresholdForAccounts(Customer customer, Set<String> numbers, double threshold) {
        for (String accountNumber : numbers) {
            BankAccount account = getAccountForCustomer(customer, accountNumber);
            if (account != null) {
                account.setThreshold(threshold);
            }
        }
    }

    public boolean transferMoney(Customer customer, String senderAccount,
            String receiverAccount, double amount) {
        BankAccount sender = getAccountForCustomer(customer, senderAccount);
        BankAccount receiver = getAccount(receiverAccount);
        if (sender == null || receiver == null || sender == receiver) {
            return false;
        }
        if (!Double.isFinite(amount) || amount <= 0 || !Double.isFinite(receiver.getBalance() + amount)) {
            return false;
        }
        if (!withdrawWithBackup(customer, senderAccount, amount, true)) {
            return false;
        }
        receiver.transferIn(amount);
        return true;
    }

    public String createJointAccount(Customer customer, Customer otherCustomer) {
        if (customer == null || otherCustomer == null || customer == otherCustomer) {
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

    public boolean withdrawWithBackup(Customer customer, String accountNumber, double amount, boolean isTransfer) {
        BankAccount account = getAccountForCustomer(customer, accountNumber);
        if (account == null || account.isFrozen() || !Double.isFinite(amount) || amount <= 0) {
            return false;
        }
        double needed = amount - account.getBalance();
        if (needed > 0 && !useBackupAccount(customer, accountNumber, needed)) {
            return false;
        }
        if (isTransfer) {
            account.transferOut(amount);
        } else {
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

    public double convertCurrency(String fromCurrency, String toCurrency, double amount) {
        if (fromCurrency == null || toCurrency == null) {
            throw new IllegalArgumentException("Unsupported currency.");
        }
        fromCurrency = fromCurrency.toUpperCase(Locale.ROOT);
        toCurrency = toCurrency.toUpperCase(Locale.ROOT);
        if (!exchangeRates.containsKey(fromCurrency) || !exchangeRates.containsKey(toCurrency)) {
            throw new IllegalArgumentException("Unsupported currency.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        double convertedAmount = amount / exchangeRates.get(fromCurrency) * exchangeRates.get(toCurrency);
        if (!Double.isFinite(convertedAmount)) {
            throw new IllegalArgumentException("Converted amount is too large.");
        }
        return convertedAmount;
    }
}