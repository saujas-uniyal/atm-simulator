import java.io.*;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class UserDatabase {
    private final Map<String, User> users = new HashMap<>();
    private final File file;

    public UserDatabase(String filename) {
        this.file = new File(filename);
        if (file.exists()) {
            load();
        } else {
            seedExampleUsers();
            save();
        }
    }

    public synchronized void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(users);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private synchronized void load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object o = ois.readObject();
            if (o instanceof Map) {
                users.clear();
                users.putAll((Map<String, User>) o);
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            // if load fails, seed example users
            seedExampleUsers();
        }
    }

    private void seedExampleUsers() {
        // Create some sample users: PINs are human-friendly for testing
        addUser(new User("1001", "Alice Johnson", "1234", new BigDecimal("5000.00"),
                "What is your pet's name?", "fluffy"));
        addUser(new User("1002", "Bob Patel", "4321", new BigDecimal("1500.00"),
                "What city were you born in?", "delhi"));
        addUser(new User("1003", "Charlie Zhang", "0000", new BigDecimal("250.50"),
                "What's your favourite color?", "blue"));
    }

    public synchronized void addUser(User u) {
        users.put(u.getAccountNumber(), u);
        save();
    }

    public synchronized User getUser(String accountNumber) {
        return users.get(accountNumber);
    }

    public synchronized boolean accountExists(String accountNumber) {
        return users.containsKey(accountNumber);
    }

    public synchronized Collection<User> getAllUsers() {
        return users.values();
    }
}
