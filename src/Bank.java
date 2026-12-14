import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds all accounts and saves them to a simple text file.
 *
 * File format (one account block):
 *   ACCOUNT,username,salt,passwordHash,balance
 *   TX,time,type,amount,balanceAfter   (zero or more)
 */
public class Bank {
    private final Map<String, Account> accounts = new HashMap<>();
    private final Path file;

    public Bank(Path file) {
        this.file = file;
        load();
    }

    public Account register(String username, String password) {
        String key = username.toLowerCase();
        if (!username.matches("[A-Za-z0-9_]{3,20}")) {
            throw new IllegalArgumentException("Username must be 3-20 letters, digits or underscores.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        if (accounts.containsKey(key)) {
            throw new IllegalArgumentException("That username is already taken.");
        }
        Account a = new Account(username, password);
        accounts.put(key, a);
        save();
        return a;
    }

    /** Returns the account, or null if the username/password is wrong. */
    public Account login(String username, String password) {
        Account a = accounts.get(username.toLowerCase());
        return (a != null && a.checkPassword(password)) ? a : null;
    }

    public void save() {
        List<String> lines = new ArrayList<>();
        for (Account a : accounts.values()) {
            lines.add("ACCOUNT," + a.getUsername() + "," + a.getSalt() + "," + a.getPasswordHash() + "," + a.getBalance());
            for (Transaction t : a.getHistory()) {
                lines.add("TX," + t.toCsv());
            }
        }
        try {
            Files.write(file, lines);
        } catch (IOException e) {
            System.out.println("Warning: could not save data: " + e.getMessage());
        }
    }

    private void load() {
        if (!Files.exists(file)) return;
        try {
            Account current = null;
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank()) continue;
                if (line.startsWith("ACCOUNT,")) {
                    String[] p = line.split(",");
                    current = new Account(p[1], p[2], p[3], Double.parseDouble(p[4]));
                    accounts.put(p[1].toLowerCase(), current);
                } else if (line.startsWith("TX,") && current != null) {
                    current.getHistory().add(Transaction.fromCsv(line.substring(3)));
                }
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Warning: could not read data file, starting empty: " + e.getMessage());
            accounts.clear();
        }
    }
}
