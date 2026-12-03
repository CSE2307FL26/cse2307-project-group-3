package main;

import java.util.Scanner;

public class MainMenu {

    private final Bank bank;
    private final Scanner keyboardInput;

    public MainMenu() {
        bank = new Bank();
        keyboardInput = new Scanner(System.in);

        Customer john = new Customer("John Doe", "jdoe1001", "password123");
        BankAccount demoAccount = new BankAccount();

        bank.getAccountManager().registerExistingAccount("1001", demoAccount);
        john.addAccountNumber("1001");
        bank.registerExistingCustomer(john);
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
        System.out.println("Welcome, " + customer.getCustomerName() + "!");
        new CustomerMenu(bank, customer, keyboardInput).run();
    }

    private void loginAsAdmin() {
        String password = getInput(keyboardInput, "Enter admin password: ");

        if (bank.authenticateAdminLogin(password)) {
            new AdminMenu(bank, keyboardInput).run();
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
            System.out.print("Please make a selection: ");
            if (keyboardInput.hasNextInt()) {
                int selection = keyboardInput.nextInt();
                keyboardInput.nextLine();
                if (selection >= 1 && selection <= max) {
                    return selection;
                }
            } else {
                keyboardInput.nextLine();
            }
            System.out.println("Invalid selection, please try again.");
        }
    }

    public static double getAmount(Scanner keyboardInput, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (keyboardInput.hasNextDouble()) {
                double amount = keyboardInput.nextDouble();
                keyboardInput.nextLine();
                if (Double.isFinite(amount)) {
                    return amount;
                }
            } else {
                keyboardInput.nextLine();
            }
            System.out.println("Invalid amount, please try again.");
        }
    }

    public static void displayAccounts(Bank bank, Customer customer,
            String activeAccountNumber) {
        if (customer.getAccountNumbers().isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        for (String number : customer.getAccountNumbers()) {
            System.out.println("\tAccount " + number
                    + getAccountStatus(bank, customer, number, activeAccountNumber));
        }
    }

    private static String getAccountStatus(Bank bank, Customer customer,
            String number, String activeAccountNumber) {
        BankAccount account = bank.getAccountManager()
                .getAccountForCustomer(customer, number);
        String backup = customer.getLinkedAccount(number);
        String status = number.equals(activeAccountNumber) ? " (Selected)" : "";
        if (bank.isJointAccount(number)) {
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
        new MainMenu().run();
    }
}