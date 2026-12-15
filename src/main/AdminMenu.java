package main;

import java.util.ArrayList;
import java.util.Scanner;

public class AdminMenu {

    private static final int LOGOUT_SELECTION = 8;

    private final Bank bank;
    private final Scanner keyboardInput;

    public AdminMenu(Bank bank, Scanner keyboardInput) {
        this.bank = bank;
        this.keyboardInput = keyboardInput;
    }

    public void run() {
        System.out.println("Admin login successful.");
        int selection;
        do {
            displayOptions();
            selection = MainMenu.getUserSelection(keyboardInput, LOGOUT_SELECTION);
            processInput(selection);
        } while (selection != LOGOUT_SELECTION);
        bank.logoutAdmin();
        System.out.println("Returning to welcome menu...");
    }

    private void displayOptions() {
        System.out.println("\n1. Deposit interest to an account");
        System.out.println("2. Collect fees from an account");
        System.out.println("3. Add new customer");
        System.out.println("4. View all customers and accounts");
        System.out.println("5. Freeze customer account");
        System.out.println("6. Unfreeze customer account");
        System.out.println("7. Reverse transaction");
        System.out.println("8. Return to welcome menu");
    }

    private void processInput(int selection) {
        switch (selection) {
            case 1 -> adjustBalance(true);
            case 2 -> adjustBalance(false);
            case 3 -> adminAddCustomer();
            case 4 -> adminViewCustomers();
            case 5 -> changeFrozenStatus(true);
            case 6 -> changeFrozenStatus(false);
            case 7 -> reverseTransaction();
        }
    }

    private void adjustBalance(boolean interest) {
        String accountNumber = MainMenu.getInput(keyboardInput, "Enter account number: ");
        double amount = MainMenu.getAmount(keyboardInput, "Enter amount: ");
        boolean success;
        if (interest) {
            success = bank.depositInterest(accountNumber, amount);
        } else {
            success = bank.collectFees(accountNumber, amount);
        }
        if (success) {
            System.out.println("Transaction successful.");
        } else {
            System.out.println("Transaction could not be completed.");
        }
    }

    private void adminReferralBonus(String referralInput, Customer newCustomer) {
        if (referralInput.isEmpty()) {
            return;
        }
        try {
            int referralCode = Integer.parseInt(referralInput);
            if (bank.depositReferralBonus(referralCode, newCustomer)) {
                System.out.println("Both customers received a $10 referral bonus.");
            } else {
                System.out.println("Invalid referral code.");
            }
        } catch (NumberFormatException exception) {
            System.out.println("Invalid referral code.");
        }
    }

    private void adminAddCustomer() {
        String name = MainMenu.getInput(keyboardInput, "Enter customer's name: ");
        String username = MainMenu.getInput(keyboardInput, "Enter username: ");
        String password = MainMenu.getInput(keyboardInput, "Enter password: ");
        String referralCode = MainMenu.getInput(keyboardInput, "Enter referral code (optional): ");
        Customer customer = bank.addCustomer(name, username, password);
        if (customer == null) {
            System.out.println("Failed to add customer.");
            return;
        }
        System.out.println("Customer added successfully.");
        if (!referralCode.isBlank()) {
            adminReferralBonus(referralCode, customer);
        }
        for (String accountNumber : customer.getAccountNumbers()) {
            System.out.println("Account number: " + accountNumber);
        }
    }

    private void adminViewCustomers() {
        ArrayList<Customer> customers = bank.getCustomers();
        if (customers == null || customers.isEmpty()) {
            System.out.println("No customers available.");
            return;
        }
        System.out.println("Registered Customers:");
        for (Customer customer : customers) {
            System.out.println("Customer: " + customer.getCustomerName());
            System.out.println("Username: " + customer.getUsername());
            System.out.println("Referral code: " + customer.getReferralCode());
            MainMenu.displayAccounts(bank.getAccountManager(), customer, null);
        }
    }

    private void changeFrozenStatus(boolean frozen) {
        String accountNumber = MainMenu.getInput(keyboardInput, "Enter account number: ");
        if (!bank.setAccountFrozen(accountNumber, frozen)) {
            System.out.println("Account status could not be changed.");
            return;
        }
        if (frozen) {
            System.out.println("Account " + accountNumber + " has been frozen.");
        } else {
            System.out.println("Account " + accountNumber + " has been unfrozen.");
        }
    }

    private void displayTransactionHistory(ArrayList<String> transactionHistory) {
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.println("Transaction History:");
        for (int i = 0; i < transactionHistory.size(); i++) {
            System.out.println((i + 1) + ". " + transactionHistory.get(i));
        }
    }

    private void selectTransaction(BankAccount account, String accountNumber) {
        ArrayList<String> transactionHistory = account.getTransactionHistory();
        displayTransactionHistory(transactionHistory);
        if (transactionHistory.isEmpty()) {
            return;
        }
        System.out.println("Enter transaction ID: ");
        int transactionId = MainMenu.getUserSelection(keyboardInput, transactionHistory.size()) - 1;
        System.out.println("Reversing transaction: " + transactionHistory.get(transactionId));
        if (bank.reverseTransaction(accountNumber, transactionId)) {
            System.out.println("Transaction reversed successfully.");
        } else {
            System.out.println("Transaction could not be reversed.");
        }
    }

    private void reverseTransaction() {
        String username = MainMenu.getInput(keyboardInput, "Enter customer username: ");
        Customer customer = bank.findCustomerByUsername(username);
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }
        MainMenu.displayAccounts(bank.getAccountManager(), customer, null);
        String accountNumber = MainMenu.getInput(keyboardInput, "Enter account number: ");
        BankAccount account = bank.getAccountManager().getAccountForCustomer(customer, accountNumber);
        if (account == null) {
            System.out.println("Invalid account number.");
            return;
        }
        selectTransaction(account, accountNumber);
    }
}