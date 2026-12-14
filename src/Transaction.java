import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    public enum Type { DEPOSIT, WITHDRAWAL }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LocalDateTime time;
    private final Type type;
    private final double amount;
    private final double balanceAfter;

    public Transaction(LocalDateTime time, Type type, double amount, double balanceAfter) {
        this.time = time;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    /** One line in the data file: time,type,amount,balanceAfter */
    public String toCsv() {
        return time.format(FMT) + "," + type + "," + amount + "," + balanceAfter;
    }

    public static Transaction fromCsv(String line) {
        String[] p = line.split(",");
        return new Transaction(LocalDateTime.parse(p[0], FMT), Type.valueOf(p[1]),
                Double.parseDouble(p[2]), Double.parseDouble(p[3]));
    }

    @Override
    public String toString() {
        return String.format("%s  %-10s %10.2f  balance: %10.2f", time.format(FMT), type, amount, balanceAfter);
    }
}
