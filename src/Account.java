import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class Account {
    private final String username;
    private final String salt;
    private final String passwordHash;
    private double balance;
    private final List<Transaction> history = new ArrayList<>();

    /** Create a brand-new account. */
    public Account(String username, String password) {
        this.username = username;
        this.salt = newSalt();
        this.passwordHash = hash(password, salt);
        this.balance = 0;
    }

    /** Rebuild an account loaded from file. */
    Account(String username, String salt, String passwordHash, double balance) {
        this.username = username;
        this.salt = salt;
        this.passwordHash = passwordHash;
        this.balance = balance;
    }

    public String getUsername() { return username; }
    public double getBalance() { return balance; }
    public List<Transaction> getHistory() { return history; }
    String getSalt() { return salt; }
    String getPasswordHash() { return passwordHash; }

    public boolean checkPassword(String password) {
        return passwordHash.equals(hash(password, salt));
    }

    public void deposit(double amount) {
        requirePositive(amount);
        balance += amount;
        history.add(new Transaction(LocalDateTime.now(), Transaction.Type.DEPOSIT, amount, balance));
    }

    public void withdraw(double amount) {
        requirePositive(amount);
        if (amount > balance) {
            throw new IllegalArgumentException(String.format("Insufficient funds (balance: %.2f).", balance));
        }
        balance -= amount;
        history.add(new Transaction(LocalDateTime.now(), Transaction.Type.WITHDRAWAL, amount, balance));
    }

    private static void requirePositive(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be a positive number.");
        }
    }

    private static String newSalt() {
        byte[] b = new byte[16];
        new SecureRandom().nextBytes(b);
        return Base64.getEncoder().encodeToString(b);
    }

    private static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] out = md.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(out);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
