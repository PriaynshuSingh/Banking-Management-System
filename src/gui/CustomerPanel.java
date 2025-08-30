// package gui;

import javax.swing.*;
import java.awt.*;
import ds.ActivityLogList;
import ds.CustomerMap;
import model.Customer;

public class CustomerPanel extends JFrame {
    private JTextField nameField, accountField, balanceField;
    private JTextArea outputArea;
    private JButton addButton, searchButton, deleteButton, backButton;

    private static final CustomerMap customerMap = CustomerMap.getInstance();

    public CustomerPanel() {
        setTitle("Customer Management");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Main form panel with labels and fields
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        formPanel.setBackground(new Color(245, 245, 245)); // light gray background

        // Labels with color and font
        JLabel accountLabel = new JLabel("Account Number:");
        JLabel nameLabel = new JLabel("Customer Name:");
        JLabel balanceLabel = new JLabel("Initial Balance:");
        for (JLabel label : new JLabel[]{accountLabel, nameLabel, balanceLabel}) {
            label.setForeground(new Color(33, 33, 33)); // dark text
            label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        }

        formPanel.add(accountLabel);
        accountField = new JTextField();
        formPanel.add(accountField);

        formPanel.add(nameLabel);
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(balanceLabel);
        balanceField = new JTextField();
        formPanel.add(balanceField);

        // Buttons panel (add and search)
        addButton = new JButton("Add Customer");
        styleButton(addButton, new Color(76, 175, 80)); // green

        searchButton = new JButton("Search Customer");
        styleButton(searchButton, new Color(33, 150, 243)); // blue

        formPanel.add(addButton);
        formPanel.add(searchButton);

        // Bottom panel (delete and back)
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(245, 245, 245));
        deleteButton = new JButton("Delete Customer");
        styleButton(deleteButton, new Color(244, 67, 54)); // red

        backButton = new JButton("Back to Dashboard");
        styleButton(backButton, new Color(158, 158, 158)); // gray

        bottomPanel.add(deleteButton);
        bottomPanel.add(backButton);

        // Output area with scroll, styled background and font color
        outputArea = new JTextArea(8, 50);
        outputArea.setEditable(false);
        outputArea.setBackground(Color.WHITE);
        outputArea.setForeground(new Color(33, 33, 33));
        outputArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(outputArea);

        add(formPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Action listeners
        addButton.addActionListener(e -> addCustomer());
        searchButton.addActionListener(e -> searchCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        backButton.addActionListener(e -> {
            dispose();
            new Dashboard();
        });

        setVisible(true);
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    private void addCustomer() {
        try {
            String name = nameField.getText().trim();
            double balance = Double.parseDouble(balanceField.getText().trim());

            if (name.isEmpty()) {
                outputArea.setText("All fields are required!");
                return;
            }

            Customer customer = new Customer(name, balance);
            customerMap.addCustomer(customer);
            outputArea.setText("Customer added successfully.\n" + "Generated Account Number: " + customer.getAccountNumber());
            ActivityLogList.getInstance().addLog(
                "Customer " + customer.getName() +
                " created with Account No: " + customer.getAccountNumber());
        } catch (NumberFormatException ex) {
            outputArea.setText("Invalid balance amount.");
        }
    }

    private void searchCustomer() {
        String account = accountField.getText().trim();
        Customer customer = customerMap.getCustomer(account);
        if (customer != null) {
            outputArea.setText("Customer Found:\n" + customer);
        } else {
            outputArea.setText("Customer not found.");
        }
    }

    private void deleteCustomer() {
        String account = accountField.getText().trim();
        boolean removed = customerMap.removeCustomer(account);
        if (removed) {
            outputArea.setText("Customer deleted successfully.");
            ActivityLogList.getInstance().addLog("Customer with Account No: " + account + " has been deleted by Admin");
        } else {
            outputArea.setText("Customer not found.");
        }
    }
}
