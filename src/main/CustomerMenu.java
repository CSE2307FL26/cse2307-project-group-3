package main;

import java.util.Scanner;
import java.util.ArrayList;

public class CustomerMenu {

    private static final int LOGOUT_SELECTION = 12;

    private final Bank bank;
    private final AccountManager accountManager;
    private final Customer customer;
    private final Scanner keyboardInput;
    private String activeAccountNumber;

    public CustomerMenu(Bank bank, Customer customer, Scanner keyboardInput) {
        this.bank = bank;
        this.accountManager = bank.getAccountManager();
        this.customer = customer;
        this.keyboardInput = keyboardInput;
    }

    public void run() {
        selectAccount();
        int selection;

        do {
            displayOptions();
            selection = MainMenu.getUserSelection(keyboardInput, LOGOUT_SELECTION);
            processInput(selection);
        } while (selection != LOGOUT_SELECTION);
    }

    private void displayOptions() {
        System.out.println("\nYour Accounts:");
        MainMenu.displayAccounts(bank, customer, activeAccountNumber);
        System.out.println("1. Make a deposit");
        System.out.println("2. Make a withdrawal");
        System.out.println("3. Close an account");
        System.out.println("4. Check balance");
        System.out.println("5. View transaction history");
        System.out.println("6. Transfer to another account");
        System.out.println("7. Create additional account");
        System.out.println("8. Set low balance alert");
        System.out.println("9. Switch account");
        System.out.println("10. Create joint account");
        System.out.println("11. Link account");
        System.out.println("12. Log out");
    }

    private void processInput(int selection) {
        switch (selection) {
            case 1 -> performDeposit();
            case 2 -> performWithdrawal();
            case 3 -> closeAccount();
            case 4 -> checkBalance();
            case 5 -> viewTransactionHistory();
            case 6 -> performTransfer();
            case 7 -> displayNewAccount(accountManager.createAdditionalAccount(customer));
            case 8 -> setLowBalanceAlert();
            case 9 -> selectAccount();
            case 10 -> createJointAccount();
            case 11 -> linkAccount();
            case LOGOUT_SELECTION -> System.out.println("Logging out...");
        }
    }

    private void selectAccount() {
        if (customer.getAccountNumbers().isEmpty()) {
            System.out.println("You have no accounts.");
            return;
        }
        while (true) {
            MainMenu.displayAccounts(bank, customer, activeAccountNumber);
            String number = MainMenu.getInput(keyboardInput, "Select an account: ");
            if (accountManager.getAccountForCustomer(customer, number) != null) {
                activeAccountNumber = number;
                System.out.println("Now using account " + number);
                return;
            }
            System.out.println("Invalid account number.");
        }
    }

    private BankAccount getActiveAccount() {
        BankAccount account = accountManager.getAccountForCustomer(customer, activeAccountNumber);

        if (account == null) {
            System.out.println("Please select an account first.");
        }
        return account;
    }

    private void performDeposit() {
        BankAccount account = getActiveAccount();
        if (account == null) {
            return;
        }
        double amount = MainMenu.getAmount(keyboardInput, "Enter deposit amount: ");

        try {
            account.deposit(amount);
            System.out.println("Deposit successful.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Deposit could not be completed.");
        }
    }

    private void performWithdrawal() {
        BankAccount account = getActiveAccount();
        if (account == null || account.isFrozen()) {
            if (account != null) {
                System.out.println("This account is frozen.");
            }
            return;
        }
        double amount = MainMenu.getAmount(keyboardInput, "Enter withdrawal amount: ");
        if (amount <= 0 || !confirmLowBalance(account, amount)) {
            return;
        }
        double needed = amount - account.getBalance();
        boolean success = accountManager.withdrawWithBackup(customer, activeAccountNumber, amount);
        displayTransactionResult(success, needed, "Withdrawal");
    }

    private void performTransfer() {
        BankAccount account = getActiveAccount();
        if (account == null || account.isFrozen()) {
            if (account != null) {
                System.out.println("This account is frozen.");
            }
            return;
        }
        String receiver = MainMenu.getInput(keyboardInput, "Enter recipient account: ");
        double amount = MainMenu.getAmount(keyboardInput, "Enter transfer amount: ");
        if (amount <= 0 || !confirmLowBalance(account, amount)) {
            return;
        }
        double needed = amount - account.getBalance();
        boolean success = accountManager.transferMoney(customer, activeAccountNumber, receiver, amount);
        displayTransactionResult(success, needed, "Transfer");
    }

    private boolean confirmLowBalance(BankAccount account, double amount) {
        if (account.getThreshold() > 0 && account.getBalance() - amount < account.getThreshold()) {
            System.out.printf("Warning: Your balance will fall below $%.2f.%n", account.getThreshold());
            String response = MainMenu.getInput(keyboardInput, "Proceed? (Y/N): ");
            return response.equalsIgnoreCase("Y");
        }
        return true;
    }

    private void displayTransactionResult(boolean success, double needed, String type) {
        if (!success) {
            System.out.println(type + " could not be completed.");
            return;
        }
        if (needed > 0) {
            System.out.printf("$%.2f covered by your linked account.%n", needed);
        }
        System.out.println(type + " successful.");
    }

    private void closeAccount() {
        if (getActiveAccount() == null) {
            return;
        }
        if (accountManager.closeAccount(customer, activeAccountNumber)) {
            System.out.println("Account closed successfully.");
            activeAccountNumber = null;
            selectAccount();
        } else {
            System.out.println("Account could not be closed.");
        }
    }

    private void checkBalance() {
        BankAccount account = getActiveAccount();
        if (account == null) {
            return;
        }
        System.out.printf("Current balance: $%.2f%n", account.getBalance());

        if (account.checkIfBelowThreshold()) {
            System.out.printf("Warning: Balance below $%.2f.%n", account.getThreshold());
            System.out.printf("Deposit $%.2f to reach your threshold.%n", account.getThreshold() - account.getBalance());
        }
    }

    private void viewTransactionHistory() {
        BankAccount account = getActiveAccount();
        if (account == null) {
            return;
        }
        ArrayList<String> history = account.getTransactionHistory();
        System.out.println("Transaction History for Account " + activeAccountNumber);

        if (history.isEmpty()) {
            System.out.println("No transactions recorded.");
        }
        for (String transaction : history) {
            System.out.println(transaction);
        }
    }

    private void displayNewAccount(String accountNumber) {
        if (accountNumber == null) {
            System.out.println("Account could not be created.");
            return;
        }
        System.out.println("Account created successfully: " + accountNumber);

        if (activeAccountNumber == null) {
            activeAccountNumber = accountNumber;
        }
    }

    private void createJointAccount() {
        String username = MainMenu.getInput(keyboardInput, "Enter other owner's username: ");
        displayNewAccount(bank.createJointAccount(customer, username));
    }

    private void linkAccount() {
        if (getActiveAccount() == null) {
            return;
        }
        String backup = MainMenu.getInput(keyboardInput, "Enter backup account number: ");

        if (accountManager.linkAccounts(customer, activeAccountNumber, backup)) {
            System.out.println("Backup account linked successfully.");
        } else {
            System.out.println("Please select another account that you own.");
        }
    }

    private void setLowBalanceAlert() {
        BankAccount account = getActiveAccount();
        if (account == null) {
            return;
        }
        System.out.printf("Suggested threshold: $%.2f%n", account.getBalance() * 0.1);
        double threshold = MainMenu.getAmount(keyboardInput, "Enter threshold: ");
        if (threshold < 0) {
            System.out.println("Threshold cannot be negative.");
            return;
        }
        String response = MainMenu.getInput(keyboardInput, "Apply to all accounts? (Y/N): ");
        if (response.equalsIgnoreCase("Y")) {
            setThresholdForAllAccounts(threshold);
        } else {
            account.setThreshold(threshold);
        }
        System.out.printf("Low balance alert set to $%.2f.%n", threshold);
    }

    private void setThresholdForAllAccounts(double threshold) {
        for (String number : customer.getAccountNumbers()) {
            BankAccount account = accountManager.getAccountForCustomer(customer, number);
            if (account != null) {
                account.setThreshold(threshold);
            }
        }
    }
}