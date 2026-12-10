package main;

import java.util.ArrayList;
import java.util.Scanner;

public class CustomerMenu {

    private static final int LOGOUT_SELECTION = 16;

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
        MainMenu.displayAccounts(accountManager, customer, activeAccountNumber);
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
        System.out.println("12. Change password");
        System.out.println("13. Convert currency");
        System.out.println("14. Create or Change Savings Goal");
        System.out.println("15. View Savings Progress");
        System.out.println("16. Log out");
    }

    private void processInput(int selection) {
        switch (selection) {
            case 1 -> performDeposit();
            case 2 -> performWithdrawal();
            case 3 -> closeAccount();
            case 4 -> checkBalance();
            case 5 -> viewTransactionHistory();
            case 6 -> performTransfer();
            case 7 -> createAccount(false);
            case 8 -> setLowBalanceAlert();
            case 9 -> selectAccount();
            case 10 -> createAccount(true);
            case 11 -> linkAccount();
            case 12 -> changePassword();
            case 13 -> convertCurrency();
            case 14 -> createSavingsGoal();
            case 15 -> displaySavingsProgress(getActiveAccount(false));
            case LOGOUT_SELECTION -> System.out.println("Logging out...");
        }
    }

    private void selectAccount() {
        if (customer.getAccountNumbers().isEmpty()) {
            System.out.println("You have no accounts.");
            return;
        }
        while (true) {
            MainMenu.displayAccounts(accountManager, customer, activeAccountNumber);
            String accountNumber = MainMenu.getInput(keyboardInput, "Select an account: ");

            if (accountManager.getAccountForCustomer(customer, accountNumber) != null) {
                activeAccountNumber = accountNumber;
                System.out.println("Now using account " + accountNumber);
                return;
            }
            System.out.println("Invalid account number.");
        }
    }

    private BankAccount getActiveAccount(boolean requireUnfrozen) {
        BankAccount account = accountManager.getAccountForCustomer(customer, activeAccountNumber);

        if (account == null) {
            System.out.println("Please select an account first.");
            return null;
        }
        if (requireUnfrozen && account.isFrozen()) {
            System.out.println("This account is frozen.");
            return null;
        }
        return account;
    }

    private void performDeposit() {
        BankAccount account = getActiveAccount(false);
        if (account == null) {
            return;
        }
        double amount = MainMenu.getAmount(keyboardInput, "Enter deposit amount: ");

        if (amount <= 0) {
            System.out.println("Amount must be positive.");
            return;
        }
        account.deposit(amount);
        System.out.println("Deposit successful.");
    }

    private void performWithdrawal() {
        BankAccount account = getActiveAccount(false);
        if (account == null) {
            return;
        }
        double amount = MainMenu.getAmount(keyboardInput, "Enter withdrawal amount: ");
        if (!confirmTransaction(account, amount)) {
            return;
        }
        double needed = amount - account.getBalance();
        boolean success = accountManager.withdrawWithBackup(customer, activeAccountNumber, amount);

        displayTransactionResult(success, needed, "Withdrawal");
    }

    private void performTransfer() {
        BankAccount account = getActiveAccount(false);
        if (account == null) {
            return;
        }
        String receiver = MainMenu.getInput(keyboardInput, "Enter recipient account: ");
        double amount = MainMenu.getAmount(keyboardInput, "Enter transfer amount: ");
        if (!confirmTransaction(account, amount)) {
            return;
        }
        double needed = amount - account.getBalance();
        boolean success = accountManager.transferMoney(customer, activeAccountNumber, receiver, amount);

        displayTransactionResult(success, needed, "Transfer");
    }

    private boolean confirmTransaction(BankAccount account, double amount) {
        if (amount <= 0) {
            System.out.println("Amount must be positive.");
            return false;
        }
        if (account.getThreshold() > 0 && account.getBalance() - amount < account.getThreshold()) {
            System.out.printf("Warning: Your balance will fall below $%.2f.%n", account.getThreshold());

            String response = MainMenu.getInput(keyboardInput, "Proceed? (Y/N): ");
            if (!response.equalsIgnoreCase("Y")) {
                System.out.println("Transaction cancelled.");
                return false;
            }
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
        if (getActiveAccount(false) == null) {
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
        BankAccount account = getActiveAccount(false);
        if (account == null) {
            return;
        }
        System.out.printf("Current balance: $%.2f%n", account.getBalance());

        if (account.checkIfBelowThreshold()) {
            double needed = account.getThreshold() - account.getBalance();

            System.out.printf("Warning: Balance below $%.2f.%n", account.getThreshold());
            System.out.printf("Deposit $%.2f to reach your threshold.%n", needed);
        }
        if (account.getSavingsProgress() == 25.00 || account.getSavingsProgress() == 50.00 || account.getSavingsProgress() == 75.00 || account.getSavingsProgress() == 100.00) {
            System.out.printf("Congratulations! You've reached %.2f%% of your savings goal.%n", account.getSavingsProgress());
        }
    }

    private void viewTransactionHistory() {
        BankAccount account = getActiveAccount(false);
        if (account == null) {
            return;
        }
        System.out.println("Filter transaction history:\n1. All transactions\n2. Deposits\n3. Withdrawals\n4. Transfers");
        int selection = MainMenu.getUserSelection(keyboardInput, 4);
        ArrayList<String> history;

        switch (selection) {
            case 2 -> history = account.getTransactionHistoryByType("Deposit");
            case 3 -> history = account.getTransactionHistoryByType("Withdrawal");
            case 4 -> history = account.getTransactionHistoryByType("Transfer");
            default -> history = account.getTransactionHistory();
        }
        System.out.println("Transaction History for Account " + activeAccountNumber);

        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        for (String transaction : history) {
            System.out.println(transaction);
        }
    }

    private void changePassword() {
        String currentPassword = MainMenu.getInput(keyboardInput, "Enter current password: ");
        String newPassword = MainMenu.getInput(keyboardInput, "Enter new password: ");

        if (newPassword.isBlank()) {
            System.out.println("New password cannot be empty or contain only spaces.");
            return;
        }
        boolean changed = customer.changePassword(currentPassword, newPassword);

        if (changed) {
            System.out.println("Password changed successfully.");
        } else {
            System.out.println("Incorrect current password.");
        }
    }

    private void createAccount(boolean joint) {
        String accountNumber;
        if (joint) {
            String username = MainMenu.getInput(keyboardInput, "Enter other owner's username: ");
            Customer otherCustomer = bank.findCustomerByUsername(username);
            accountNumber = accountManager.createJointAccount(customer, otherCustomer);
        } else {
            accountNumber = accountManager.createAdditionalAccount(customer);
        }
        if (accountNumber == null) {
            System.out.println("Account could not be created.");
            return;
        }
        System.out.println("Account created successfully: " + accountNumber);
        if (activeAccountNumber == null) {
            activeAccountNumber = accountNumber;
        }
    }

    private void linkAccount() {
        if (getActiveAccount(false) == null) {
            return;
        }
        String backupNumber = MainMenu.getInput(keyboardInput, "Enter backup account number: ");

        if (accountManager.linkAccounts(customer, activeAccountNumber, backupNumber)) {
            System.out.println("Backup account linked successfully.");
        } else {
            System.out.println("Please select another account that you own.");
        }
    }

    private void setLowBalanceAlert() {
        BankAccount account = getActiveAccount(false);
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
        for (String accountNumber : customer.getAccountNumbers()) {
            BankAccount account = accountManager.getAccountForCustomer(customer, accountNumber);

            if (account != null) {
                account.setThreshold(threshold);
            }
        }
    }
    
    private void convertCurrency() {
        System.out.println("Available currencies: USD, EUR, GBP, CNY, JPY, CAD");
        String fromCurrency = MainMenu.getInput(keyboardInput, "Convert from: ");
        String toCurrency = MainMenu.getInput(keyboardInput, "Convert to: ");
        double amount = MainMenu.getAmount(keyboardInput, "Enter amount: ");

        try {
            double convertedAmount = accountManager.convertCurrency(fromCurrency, toCurrency, amount);
            System.out.printf("%.2f %s = %.2f %s%n", amount, fromCurrency.toUpperCase(), convertedAmount, toCurrency.toUpperCase());
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

    private void createSavingsGoal() {
        BankAccount account = getActiveAccount(false);
            if (account == null) return;

            double goalAmount = MainMenu.getAmount(keyboardInput, "Enter savings goal amount: ");
            if (goalAmount <= 0) {
                System.out.println("Savings goal must be positive.");
            return;
    }
        account.setSavingsGoal(goalAmount);
        System.out.printf("Savings goal of %.2f %s set for account %s.%n", goalAmount, account.getCurrency(), activeAccountNumber);
    }

    private void displaySavingsProgress(BankAccount account) {
        if (account.getSavingsGoal() <= 0) {
            System.out.println("No savings goal set for this account.");
            return;
        }

        double progress = account.getSavingsProgress();
        System.out.printf("Savings progress: %.2f%% of %.2f %s%n", progress, account.getSavingsGoal(), account.getCurrency());
    }
}

