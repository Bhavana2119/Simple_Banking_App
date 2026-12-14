import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final Bank bank = new Bank(Path.of("bank-data.txt"));

    public static void main(String[] args) {
        System.out.println("=== Simple Banking Application ===");
        while (true) {
            System.out.println("\n1) Create account\n2) Log in\n3) Exit");
            String choice = prompt("Choose: ");
            if (choice == null) return;          // end of input
            switch (choice) {
                case "1" -> createAccount();
                case "2" -> {
                    Account a = logIn();
                    if (a != null) accountMenu(a);
                }
                case "3" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Please enter 1, 2 or 3.");
            }
        }
    }

    private static void createAccount() {
        String user = prompt("Username: ");
        String pass = prompt("Password (min 6 chars): ");
        if (user == null || pass == null) return;
        try {
            bank.register(user.trim(), pass);
            System.out.println("Account created. You can now log in.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static Account logIn() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            String user = prompt("Username: ");
            String pass = prompt("Password: ");
            if (user == null || pass == null) return null;
            Account a = bank.login(user.trim(), pass);
            if (a != null) {
                System.out.println("Welcome, " + a.getUsername() + "!");
                return a;
            }
            System.out.println("Wrong username or password.");
        }
        System.out.println("Too many failed attempts.");
        return null;
    }

    private static void accountMenu(Account a) {
        while (true) {
            System.out.println("\n1) Deposit\n2) Withdraw\n3) Check balance\n4) Transaction history\n5) Log out");
            String choice = prompt("Choose: ");
            if (choice == null) return;
            try {
                switch (choice) {
                    case "1" -> {
                        a.deposit(readAmount("Amount to deposit: "));
                        bank.save();
                        System.out.printf("Deposited. New balance: %.2f%n", a.getBalance());
                    }
                    case "2" -> {
                        a.withdraw(readAmount("Amount to withdraw: "));
                        bank.save();
                        System.out.printf("Withdrawn. New balance: %.2f%n", a.getBalance());
                    }
                    case "3" -> System.out.printf("Balance: %.2f%n", a.getBalance());
                    case "4" -> {
                        List<Transaction> h = a.getHistory();
                        if (h.isEmpty()) System.out.println("No transactions yet.");
                        else h.forEach(System.out::println);
                    }
                    case "5" -> {
                        System.out.println("Logged out.");
                        return;
                    }
                    default -> System.out.println("Please enter a number from 1 to 5.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static double readAmount(String message) {
        String s = prompt(message);
        try {
            return Double.parseDouble(s == null ? "" : s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private static String prompt(String message) {
        System.out.print(message);
        return in.hasNextLine() ? in.nextLine() : null;
    }
}
