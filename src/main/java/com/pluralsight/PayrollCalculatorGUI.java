package com.pluralsight;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PayrollCalculatorGUI {

    private static List<Employee> employees = new ArrayList<>();

    public static void main(String[] args) {
        loadEmployees();
        SwingUtilities.invokeLater(PayrollCalculatorGUI::createAndShowGUI);
    }

    private static void loadEmployees() {
        File file = new File("employees.csv");

        if (!file.exists()) {
            JOptionPane.showMessageDialog(null,
                    "employees.csv not found at: " + file.getAbsolutePath(),
                    "File Not Found",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] tokens = line.split("\\|");
                if (tokens.length < 4) continue;

                int id = Integer.parseInt(tokens[0]);
                String name = tokens[1];
                double hours = Double.parseDouble(tokens[2]);
                double rate = Double.parseDouble(tokens[3]);

                employees.add(new Employee(id, name, hours, rate));
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Error reading employees.csv: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Payroll Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 450);
        frame.setLayout(new BorderLayout(10, 10));

        // Table setup
        String[] columnNames = {"ID", "Name", "Gross Pay"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // make table read-only
            }
        };

        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(25);

        // Center align ID and Gross Pay
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        // Bold header
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(table);

        for (Employee e : employees) {
            tableModel.addRow(new Object[]{
                    e.getEmployeeId(),
                    e.getName(),
                    String.format("$%,.2f", e.getGrossPay())
            });
        }

        frame.add(scrollPane, BorderLayout.CENTER);

        // Bottom panel: search + total payroll
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(2, 1, 10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.add(new JLabel("Employee ID:"));
        JTextField searchField = new JTextField(6);
        JButton searchButton = new JButton("Search");
        JLabel searchResult = new JLabel("");
        searchResult.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchResult.setForeground(new Color(0, 70, 140)); // blue-ish
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(searchResult);

        searchButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(searchField.getText());
                Employee found = employees.stream()
                        .filter(emp -> emp.getEmployeeId() == id)
                        .findFirst()
                        .orElse(null);

                if (found != null) {
                    searchResult.setText(String.format("%s - Hours: %.2f, Rate: $%.2f, Gross: $%,.2f",
                            found.getName(), found.getHoursWorked(), found.getPayRate(), found.getGrossPay()));
                } else {
                    searchResult.setText("Employee not found.");
                }
            } catch (NumberFormatException ex) {
                searchResult.setText("Enter a numeric ID.");
            }
        });

        // Total payroll panel
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton totalButton = new JButton("Show Total Payroll");
        totalButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JLabel totalLabel = new JLabel("");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        totalLabel.setForeground(new Color(140, 0, 0)); // dark red
        totalPanel.add(totalButton);
        totalPanel.add(totalLabel);

        totalButton.addActionListener(e -> {
            double total = employees.stream().mapToDouble(Employee::getGrossPay).sum();
            totalLabel.setText(String.format("Total Payroll: $%,.2f", total));
        });

        bottomPanel.add(searchPanel);
        bottomPanel.add(totalPanel);

        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}