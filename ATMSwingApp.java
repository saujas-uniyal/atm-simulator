import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ATMSwingApp {
    private final UserDatabase db;
    private User currentUser;

    // Swing components
    private final JFrame frame = new JFrame("ATM Simulator");
    private final JPanel mainPanel = new JPanel(new CardLayout());

    // login components
    private JTextField accountField;
    private JPasswordField pinField;

    // dashboard components
    private JLabel welcomeLabel;
    private JLabel balanceLabel;
    private DefaultTableModel txTableModel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ATMSwingApp app = new ATMSwingApp();
            app.init();
        });
    }

    public ATMSwingApp() {
        this.db = new UserDatabase("users.db");
    }

    private void init() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 500);
        frame.setLocationRelativeTo(null);

        mainPanel.add(createLoginPanel(), "login");
        mainPanel.add(createDashboardPanel(), "dashboard");

        frame.getContentPane().add(mainPanel);
        showCard("login");
        frame.setVisible(true);
    }

    private JPanel createLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        p.add(new JLabel("<html><h2>Welcome to ATM Simulator</h2></html>"), c);

        c.gridwidth = 1;
        c.gridy++;
        c.gridx = 0;
        p.add(new JLabel("Account Number:"), c);
        accountField = new JTextField(15);
        c.gridx = 1; p.add(accountField, c);

        c.gridy++;
        c.gridx = 0;
        p.add(new JLabel("PIN:"), c);
        pinField = new JPasswordField(15);
        c.gridx = 1; p.add(pinField, c);

        c.gridy++;
        JButton loginBtn = new JButton("Login");
        c.gridx = 0;
        p.add(loginBtn, c);

        JButton resetPinBtn = new JButton("Reset PIN");
        c.gridx = 1;
        p.add(resetPinBtn, c);

        c.gridy++;
        JButton createBtn = new JButton("Create Account (demo)");
        c.gridx = 0; c.gridwidth = 2;
        p.add(createBtn, c);

        // actions
        loginBtn.addActionListener(e -> doLogin());
        createBtn.addActionListener(e -> createAccountDialog());
        resetPinBtn.addActionListener(e -> resetPinFlow());

        return p;
    }

    private JPanel createDashboardPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new BorderLayout());
        welcomeLabel = new JLabel();
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        top.add(welcomeLabel, BorderLayout.WEST);

        JButton logout = new JButton("Logout");
        top.add(logout, BorderLayout.EAST);
        logout.addActionListener(e -> {
            currentUser = null;
            showCard("login");
        });

        p.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        balanceLabel = new JLabel();
        balanceLabel.setFont(balanceLabel.getFont().deriveFont(20f));
        balanceLabel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        center.add(balanceLabel, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");
        JButton refreshBtn = new JButton("Refresh");
        JButton changePinBtn = new JButton("Change PIN");
        JButton viewTxBtn = new JButton("View Recent Transactions");

        buttons.add(depositBtn);
        buttons.add(withdrawBtn);
        buttons.add(viewTxBtn);
        buttons.add(changePinBtn);
        buttons.add(refreshBtn);
        center.add(buttons, BorderLayout.CENTER);

        // table of transactions
        txTableModel = new DefaultTableModel(new String[] { "Date/Time", "Type", "Amount", "Balance After", "Note" }, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable txTable = new JTable(txTableModel);
        JScrollPane scroll = new JScrollPane(txTable);
        scroll.setPreferredSize(new Dimension(650, 240));
        center.add(scroll, BorderLayout.SOUTH);

        p.add(center, BorderLayout.CENTER);

        // actions
        depositBtn.addActionListener(e -> depositFlow());
        withdrawBtn.addActionListener(e -> withdrawFlow());
        viewTxBtn.addActionListener(e -> loadTransactions());
        changePinBtn.addActionListener(e -> changePinFlow());
        refreshBtn.addActionListener(e -> refreshDashboard());

        return p;
    }

    private void doLogin() {
        String acc = accountField.getText().trim();
        String pin = new String(pinField.getPassword()).trim();
        if (acc.isEmpty() || pin.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Enter account number and PIN.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        User u = db.getUser(acc);
        if (u == null) {
            JOptionPane.showMessageDialog(frame, "Account not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!u.checkPin(pin)) {
            JOptionPane.showMessageDialog(frame, "Incorrect PIN.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        this.currentUser = u;
        refreshDashboard();
        showCard("dashboard");
        // clear fields
        accountField.setText(""); pinField.setText("");
    }

    private void refreshDashboard() {
        if (currentUser == null) return;
        welcomeLabel.setText("<html><b>Logged in as:</b> " + currentUser.getName() + " (Acc: " + currentUser.getAccountNumber() + ")</html>");
        balanceLabel.setText("Balance: ₹ " + currentUser.getBalance().toPlainString());
        loadTransactions();
        db.save(); // persist any changes
    }

    private void loadTransactions() {
        txTableModel.setRowCount(0);
        if (currentUser == null) return;
        List<Transaction> txs = currentUser.getTransactions();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // show last 20 transactions, newest first
        int count = 0;
        for (int i = txs.size() - 1; i >= 0 && count < 20; i--, count++) {
            Transaction t = txs.get(i);
            txTableModel.addRow(new Object[] {
                    t.getTimestamp().format(fmt),
                    t.getType().name(),
                    t.getAmount() == null ? "" : t.getAmount().toPlainString(),
                    t.getBalanceAfter().toPlainString(),
                    t.getNote()
            });
        }
    }

    private void depositFlow() {
        if (currentUser == null) return;
        String s = JOptionPane.showInputDialog(frame, "Enter amount to deposit (example 1000.00):");
        if (s == null) return;
        try {
            BigDecimal amt = new BigDecimal(s).setScale(2, BigDecimal.ROUND_HALF_EVEN);
            if (amt.compareTo(BigDecimal.ZERO) <= 0) throw new NumberFormatException();
            currentUser.deposit(amt);
            db.save();
            refreshDashboard();
            JOptionPane.showMessageDialog(frame, "Deposited ₹ " + amt.toPlainString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void withdrawFlow() {
        if (currentUser == null) return;
        String s = JOptionPane.showInputDialog(frame, "Enter amount to withdraw (example 500.00):");
        if (s == null) return;
        try {
            BigDecimal amt = new BigDecimal(s).setScale(2, BigDecimal.ROUND_HALF_EVEN);
            if (amt.compareTo(BigDecimal.ZERO) <= 0) throw new NumberFormatException();
            if (currentUser.getBalance().compareTo(amt) < 0) {
                JOptionPane.showMessageDialog(frame, "Insufficient funds.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            currentUser.withdraw(amt);
            db.save();
            refreshDashboard();
            JOptionPane.showMessageDialog(frame, "Withdrew ₹ " + amt.toPlainString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void changePinFlow() {
        if (currentUser == null) return;
        JPanel p = new JPanel(new GridLayout(3,2));
        JPasswordField oldPin = new JPasswordField();
        JPasswordField newPin = new JPasswordField();
        JPasswordField newPin2 = new JPasswordField();
        p.add(new JLabel("Current PIN:")); p.add(oldPin);
        p.add(new JLabel("New PIN:")); p.add(newPin);
        p.add(new JLabel("Confirm New PIN:")); p.add(newPin2);
        int ok = JOptionPane.showConfirmDialog(frame, p, "Change PIN", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        String o = new String(oldPin.getPassword()).trim();
        String n1 = new String(newPin.getPassword()).trim();
        String n2 = new String(newPin2.getPassword()).trim();
        if (o.isEmpty() || n1.isEmpty() || n2.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Fields cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!n1.equals(n2)) {
            JOptionPane.showMessageDialog(frame, "New PIN entries do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            currentUser.changePin(o, n1);
            db.save();
            JOptionPane.showMessageDialog(frame, "PIN changed successfully.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetPinFlow() {
        String acc = JOptionPane.showInputDialog(frame, "Enter account number to reset PIN:");
        if (acc == null || acc.trim().isEmpty()) return;
        User u = db.getUser(acc.trim());
        if (u == null) {
            JOptionPane.showMessageDialog(frame, "Account not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String q = u.getSecurityQuestion();
        String ans = JOptionPane.showInputDialog(frame, "Security question:\n" + q);
        if (ans == null) return;
        if (!u.checkSecurityAnswer(ans.trim())) {
            JOptionPane.showMessageDialog(frame, "Security answer incorrect.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String newPin = JOptionPane.showInputDialog(frame, "Enter new PIN:");
        if (newPin == null || newPin.trim().isEmpty()) return;
        u.resetPin(newPin.trim());
        db.save();
        JOptionPane.showMessageDialog(frame, "PIN reset successful. You can now login with the new PIN.");
    }

    private void createAccountDialog() {
        JPanel p = new JPanel(new GridLayout(5,2));
        JTextField acc = new JTextField();
        JTextField name = new JTextField();
        JPasswordField pin = new JPasswordField();
        JTextField securityQ = new JTextField();
        JTextField securityA = new JTextField();

        p.add(new JLabel("Account Number:")); p.add(acc);
        p.add(new JLabel("Full Name:")); p.add(name);
        p.add(new JLabel("PIN:")); p.add(pin);
        p.add(new JLabel("Security Question:")); p.add(securityQ);
        p.add(new JLabel("Security Answer:")); p.add(securityA);

        int ok = JOptionPane.showConfirmDialog(frame, p, "Create Account", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        String accNo = acc.getText().trim();
        String nm = name.getText().trim();
        String pPin = new String(pin.getPassword()).trim();
        String q = securityQ.getText().trim();
        String a = securityA.getText().trim();

        if (accNo.isEmpty() || nm.isEmpty() || pPin.isEmpty() || q.isEmpty() || a.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "All fields required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (db.accountExists(accNo)) {
            JOptionPane.showMessageDialog(frame, "Account number already exists.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        User u = new User(accNo, nm, pPin, new BigDecimal("0.00"), q, a);
        db.addUser(u);
        JOptionPane.showMessageDialog(frame, "Account created. You can login now.");
    }

    private void showCard(String name) {
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        cl.show(mainPanel, name);
    }
}