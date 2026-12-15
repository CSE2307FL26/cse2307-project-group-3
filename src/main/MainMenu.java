package main;

import java.util.Scanner;

public class MainMenu {

    private final Bank bank;
    private final Scanner keyboardInput;

    public MainMenu() {
        bank = new Bank();
        keyboardInput = new Scanner(System.in);
        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        AccountManager accountManager = bank.getAccountManager();
        bank.registerExistingCustomer(john);
        accountManager.createAdditionalAccount(john);
    }

    private void displayWelcomeMenu() {
        System.out.println("1. Customer login");
        System.out.println("2. Admin login");
        System.out.println("3. Exit");
    }

    private void loginAsCustomer() {
        String username = getInput(keyboardInput, "Enter username: ");
        String password = getInput(keyboardInput, "Enter password: ");
        Customer customer = bank.authenticateCustomer(username, password);
        if (customer == null) {
            System.out.println("Invalid username or password.");
            return;
        }
        System.out.println("Login successful.");
        CustomerMenu customerMenu = new CustomerMenu(bank, customer, keyboardInput);
        customerMenu.run();
    }

    private void loginAsAdmin() {
        String password = getInput(keyboardInput, "Enter admin password: ");
        if (bank.authenticateAdminLogin(password)) {
            AdminMenu adminMenu = new AdminMenu(bank, keyboardInput);
            adminMenu.run();
        } else {
            System.out.println("Invalid admin password.");
        }
    }

    public static String getInput(Scanner keyboardInput, String prompt) {
        System.out.print(prompt);
        return keyboardInput.nextLine().trim();
    }

    public static int getUserSelection(Scanner keyboardInput, int max) {
        while (true) {
            String input = getInput(keyboardInput, "Please make a selection: ");
            try {
                int selection = Integer.parseInt(input);
                if (selection >= 1 && selection <= max) {
                    return selection;
                }
            } catch (NumberFormatException exception) {
                System.out.println("Invalid selection, please try again.");
                continue;
            }
            System.out.println("Invalid selection, please try again.");
        }
    }

    public static double getAmount(Scanner keyboardInput, String prompt) {
        while (true) {
            String input = getInput(keyboardInput, prompt);
            try {
                double amount = Double.parseDouble(input);
                if (Double.isFinite(amount)) {
                    return amount;
                }
            } catch (NumberFormatException exception) {
                System.out.println("Invalid amount, please try again.");
                continue;
            }
            System.out.println("Invalid amount, please try again.");
        }
    }

    public static void displayAccounts(AccountManager accountManager, Customer customer,
            String activeAccountNumber) {
        if (customer.getAccountNumbers().isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        for (String accountNumber : customer.getAccountNumbers()) {
            String status = getAccountStatus(accountManager, customer,
                    accountNumber, activeAccountNumber);
            System.out.println("\tAccount " + accountNumber + status);
        }
    }

    private static String getAccountStatus(AccountManager accountManager, Customer customer,
            String accountNumber, String activeAccountNumber) {
        BankAccount account = accountManager.getAccountForCustomer(customer, accountNumber);
        String backup = customer.getLinkedAccount(accountNumber);
        String status = "";
        if (accountNumber.equals(activeAccountNumber)) {
            status += " (Selected)";
        }
        if (account != null && account.isJoint()) {
            status += " (Joint)";
        }
        if (account != null && account.isFrozen()) {
            status += " (Frozen)";
        }
        if (backup != null) {
            status += " (Linked to " + backup + ")";
        }
        return status;
    }

    public void run() {
        System.out.println("---------- Welcome to the 2307 Bank App! ----------");
        int selection;
        do {
            displayWelcomeMenu();
            selection = getUserSelection(keyboardInput, 3);
            switch (selection) {
                case 1 -> loginAsCustomer();
                case 2 -> loginAsAdmin();
                case 3 -> System.out.println("Exiting the app...");
            }
            System.out.println();
        } while (selection != 3);
        System.out.println("----- Thank you for using the 2307 Bank App! -----");
    }

    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        bankApp.run();
    }
}