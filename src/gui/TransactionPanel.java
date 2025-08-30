// package gui;

import javax.swing.*;
import java.awt.*;
import model.Customer;
import model.Transaction;
import ds.ActivityLogList;
import ds.CustomerMap;
import ds.TransactionStack;

public class TransactionPanel extends JFrame {
    private JTextField accountField, amountField;
    private JButton depositBtn, withdrawBtn, viewHistoryBtn, backBtn;
    private JTextArea outputArea;

    private final CustomerMap customerMap = CustomerMap.getInstance();
    private final TransactionStack transactionStack = TransactionStack.getInstance();

    public TransactionPanel() {
        setTitle("Transaction Panel");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ===== Top Panel =====
        JPanel topPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        topPanel.setBackground(new Color(232, 245, 253)); // Light blue background

        JLabel accLabel = new JLabel("Account Number:");
        JLabel amtLabel = new JLabel("Amount:");
        accLabel.setForeground(Color.DARK_GRAY);
        amtLabel.setForeground(Color.DARK_GRAY);

        accountField = new JTextField();
        amountField = new JTextField();

        depositBtn = new JButton("Deposit");
        withdrawBtn = new JButton("Withdraw");

        // Style transaction buttons
        depositBtn.setBackground(new Color(129, 199, 132)); // Green
        depositBtn.setForeground(Color.WHITE);
        withdrawBtn.setBackground(new Color(239, 83, 80));  // Red
        withdrawBtn.setForeground(Color.WHITE);
        depositBtn.setFocusPainted(false);
        withdrawBtn.setFocusPainted(false);

        Font buttonFont = new Font("SansSerif", Font.PLAIN, 13);
        depositBtn.setFont(buttonFont);
        withdrawBtn.setFont(buttonFont);

        topPanel.add(accLabel);
        topPanel.add(accountField);
        topPanel.add(amtLabel);
        topPanel.add(amountField);
        topPanel.add(depositBtn);
        topPanel.add(withdrawBtn);

        add(topPanel, BorderLayout.NORTH);

        // ===== Output Area (Center) =====
        outputArea = new JTextArea(10, 50);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setBackground(new Color(250, 250, 250)); // Very light gray
        outputArea.setForeground(Color.BLACK);

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Transaction Output"));
        add(scrollPane, BorderLayout.CENTER);

        // ===== Bottom Panel =====
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(245, 245, 245)); // Light gray
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        viewHistoryBtn = new JButton("View Last Transactions");
        backBtn = new JButton("Back to Dashboard");

        viewHistoryBtn.setBackground(new Color(100, 181, 246)); // Blue
        viewHistoryBtn.setForeground(Color.WHITE);
        viewHistoryBtn.setFont(buttonFont);
        viewHistoryBtn.setFocusPainted(false);

        backBtn.setBackground(new Color(158, 158, 158)); // Gray
        backBtn.setForeground(Color.WHITE);
        backBtn.setFont(buttonFont);
        backBtn.setFocusPainted(false);

        bottomPanel.add(viewHistoryBtn);
        bottomPanel.add(backBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        // ===== Action Listeners =====
        depositBtn.addActionListener(e -> handleTransaction(true));
        withdrawBtn.addActionListener(e -> handleTransaction(false));
        viewHistoryBtn.addActionListener(e -> viewHistory());
        backBtn.addActionListener(e -> {
            dispose();
            new Dashboard();
        });

        setVisible(true);
    }

    private void handleTransaction(boolean isDeposit) {
        String acc = accountField.getText().trim();
        String amtStr = amountField.getText().trim();

        if (acc.isEmpty() || amtStr.isEmpty()) {
            outputArea.setText("All fields are required.");
            return;
        }

        Customer customer = customerMap.getCustomer(acc);
        if (customer == null) {
            outputArea.setText("Customer not found.");
            return;
        }

        try {
            double amount = Double.parseDouble(amtStr);
            if (amount <= 0) {
                outputArea.setText("Amount must be positive.");
                return;
            }

            boolean success;
            if (isDeposit) {
                customer.deposit(amount);
                success = true;
                ActivityLogList.getInstance().addLog("Deposit of ₹" + amount + " to Account: " + acc);
            } else {
                success = customer.withdraw(amount);
                if (!success) {
                    outputArea.setText("Insufficient balance.");
                    return;
                }
                ActivityLogList.getInstance().addLog("Withdrawal of ₹" + amount + " from Account: " + acc);
            }

            String type = isDeposit ? "Deposit" : "Withdrawal";
            Transaction t = new Transaction(acc, amount, type);
            transactionStack.pushTransaction(acc, t);

            outputArea.setText(type + " successful.\nNew Balance: ₹" + customer.getBalance());

        } catch (NumberFormatException ex) {
            outputArea.setText("Invalid amount.");
        }
    }

    private void viewHistory() {
        String acc = accountField.getText().trim();
        if (acc.isEmpty()) {
            outputArea.setText("Enter account number.");
            return;
        }

        outputArea.setText("Last Transactions:\n");
        outputArea.append(transactionStack.getRecentTransactions(acc));
    }
}
