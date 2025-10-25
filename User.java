import java.io.Serializable;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String accountNumber; // unique id
    private final String name;
    private String hashedPin; // store hash of PIN
    private BigDecimal balance;
    private final String securityQuestion;
    private final String securityAnswerHash;
    private final List<Transaction> transactions = new ArrayList<>();

    public User(String accountNumber, String name, String plainPin, BigDecimal startingBalance,
                String securityQuestion, String securityAnswerPlain) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.hashedPin = hash(plainPin);
        this.balance = startingBalance;
        this.securityQuestion = securityQuestion;
        this.securityAnswerHash = hash(securityAnswerPlain);
    }

    public String getAccountNumber() { return accountNumber; }
    public String getName() { return name; }
    public BigDecimal getBalance() { return balance; }
    public String getSecurityQuestion() { return securityQuestion; }

    public List<Transaction> getTransactions() { return transactions; }

    public boolean checkPin(String plainPin) {
        return hashedPin.equals(hash(plainPin));
    }

    public void changePin(String oldPin, String newPin) throws IllegalArgumentException {
        if (!checkPin(oldPin)) throw new IllegalArgumentException("Old PIN incorrect.");
        this.hashedPin = hash(newPin);
        transactions.add(new Transaction(Transaction.Type.PIN_CHANGE, null, balance, "PIN changed"));
    }

    public boolean checkSecurityAnswer(String answerPlain) {
        return securityAnswerHash.equals(hash(answerPlain));
    }

    public void resetPin(String newPin) {
        this.hashedPin = hash(newPin);
        transactions.add(new Transaction(Transaction.Type.RESET_PIN, null, balance, "PIN reset via security answer"));
    }

    public synchronized void deposit(BigDecimal amount) {
        balance = balance.add(amount);
        transactions.add(new Transaction(Transaction.Type.DEPOSIT, amount, balance, "Deposit"));
    }

    public synchronized void withdraw(BigDecimal amount) {
        balance = balance.subtract(amount);
        transactions.add(new Transaction(Transaction.Type.WITHDRAWAL, amount, balance, "Withdrawal"));
    }

    private static String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(input.getBytes());
            return Base64.getEncoder().encodeToString(b);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}