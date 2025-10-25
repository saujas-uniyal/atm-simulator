import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type { DEPOSIT, WITHDRAWAL, PIN_CHANGE, RESET_PIN, OTHER }

    private final Type type;
    private final java.math.BigDecimal amount; // may be null for PIN_CHANGE etc
    private final LocalDateTime timestamp;
    private final java.math.BigDecimal balanceAfter;
    private final String note;

    public Transaction(Type type, java.math.BigDecimal amount, java.math.BigDecimal balanceAfter, String note) {
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.balanceAfter = balanceAfter;
        this.note = note;
    }

    public Type getType() { return type; }
    public java.math.BigDecimal getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public java.math.BigDecimal getBalanceAfter() { return balanceAfter; }
    public String getNote() { return note; }

    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String amt = amount == null ? "-" : amount.toPlainString();
        return String.format("%s | %s | %s | bal: %s | %s",
                timestamp.format(f), type, amt, balanceAfter.toPlainString(), note == null ? "" : note);
    }
}