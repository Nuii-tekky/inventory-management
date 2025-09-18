package com.inventory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class InventoryApp extends JFrame {
    private static final String DB_URL = "jdbc:postgresql://dpg-d2r2lm56ubrc73e51lj0-a.singapore-postgres.render.com/joblynk_o1o0";
    private static final String DB_USER = "joblynk_o1o0_user";
    private static final String DB_PASSWORD = "BB7YFqqpjtgOWZfRN6gAqJ7RQ5geLRws";
    
    private Connection connection;
    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private JTextField itemNameField, quantityField, priceField, categoryField, supplierField;
    private JTextArea descriptionArea;
    private JLabel statusLabel;
    
    public InventoryApp() {
        initializeDatabase();
        setupGUI();
        loadInventoryData();
    }
    
    private void initializeDatabase() {
        try {
            Class.forName("org.postgresql.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            createTables();
            statusLabel = new JLabel("Connected to database successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel = new JLabel("Database connection failed: " + e.getMessage());
        }
    }
    
    private void createTables() {
        try {
            Statement stmt = connection.createStatement();
            String createTableSQL = "CREATE TABLE IF NOT EXISTS inventory ("
                + "id SERIAL PRIMARY KEY,"
                + "item_name VARCHAR(255) NOT NULL,"
                + "description TEXT,"
                + "quantity INTEGER DEFAULT 0,"
                + "price DECIMAL(10,2) DEFAULT 0.00,"
                + "category VARCHAR(100),"
                + "supplier VARCHAR(255),"
                + "created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                + "last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";
            stmt.executeUpdate(createTableSQL);
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void setupGUI() {
        setTitle("Inventory Management System | EKOMOBONG MARCUS 22/SC/CO/1357");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Create main panels
        JPanel topPanel = createInputPanel();
        JPanel centerPanel = createTablePanel();
        JPanel bottomPanel = createButtonPanel();
        
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Set window properties
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        // Apply modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Add/Edit Item"));
        panel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Item Name
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Item Name:"), gbc);
        gbc.gridx = 1;
        itemNameField = new JTextField(20);
        panel.add(itemNameField, gbc);
        
        // Category
        gbc.gridx = 2;
        panel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 3;
        categoryField = new JTextField(15);
        panel.add(categoryField, gbc);
        
        // Quantity
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        quantityField = new JTextField(20);
        panel.add(quantityField, gbc);
        
        // Price
        gbc.gridx = 2;
        panel.add(new JLabel("Price ($):"), gbc);
        gbc.gridx = 3;
        priceField = new JTextField(15);
        panel.add(priceField, gbc);
        
        // Supplier
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Supplier:"), gbc);
        gbc.gridx = 1;
        supplierField = new JTextField(20);
        panel.add(supplierField, gbc);
        
        // Description
        gbc.gridx = 2;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 3; gbc.gridheight = 2;
        descriptionArea = new JTextArea(3, 15);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        panel.add(descScroll, gbc);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Inventory Items"));
        
        // Create table model
        String[] columns = {"ID", "Item Name", "Description", "Quantity", "Price", "Category", "Supplier", "Created", "Last Updated"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        inventoryTable = new JTable(tableModel);
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTable.setRowHeight(25);
        inventoryTable.getTableHeader().setReorderingAllowed(false);
        
        // Add sorting capability
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        inventoryTable.setRowSorter(sorter);
        
        // Add selection listener
        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedItem();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBackground(new Color(240, 240, 240));
        
        JButton addButton = new JButton("Add Item");
        JButton updateButton = new JButton("Update Item");
        JButton deleteButton = new JButton("Delete Item");
        JButton clearButton = new JButton("Clear Fields");
        JButton refreshButton = new JButton("Refresh");
        
        // Style buttons
        styleButton(addButton, new Color(46, 125, 50));
        styleButton(updateButton, new Color(25, 118, 210));
        styleButton(deleteButton, new Color(211, 47, 47));
        styleButton(clearButton, new Color(117, 117, 117));
        styleButton(refreshButton, new Color(255, 152, 0));
        
        // Add action listeners
        addButton.addActionListener(e -> addItem());
        updateButton.addActionListener(e -> updateItem());
        deleteButton.addActionListener(e -> deleteItem());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadInventoryData());
        
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(clearButton);
        panel.add(refreshButton);
        
        // Add status label
        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(Color.BLUE);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(statusLabel);
        
        return panel;
    }
    
    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(120, 35));
        button.setFont(new Font("Arial", Font.BOLD, 12));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
    }
    
    private void addItem() {
        if (!validateInput()) return;
        
        try {
            String sql = "INSERT INTO inventory (item_name, description, quantity, price, category, supplier) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            
            pstmt.setString(1, itemNameField.getText().trim());
            pstmt.setString(2, descriptionArea.getText().trim());
            pstmt.setInt(3, Integer.parseInt(quantityField.getText().trim()));
            pstmt.setDouble(4, Double.parseDouble(priceField.getText().trim()));
            pstmt.setString(5, categoryField.getText().trim());
            pstmt.setString(6, supplierField.getText().trim());
            
            int result = pstmt.executeUpdate();
            pstmt.close();
            
            if (result > 0) {
                statusLabel.setText("Item added successfully!");
                statusLabel.setForeground(Color.GREEN);
                clearFields();
                loadInventoryData();
            }
        } catch (SQLException e) {
            statusLabel.setText("Error adding item: " + e.getMessage());
            statusLabel.setForeground(Color.RED);
            e.printStackTrace();
        }
    }
    
    private void updateItem() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to update.");
            return;
        }
        
        if (!validateInput()) return;
        
        try {
            int modelRow = inventoryTable.convertRowIndexToModel(selectedRow);
            int id = (Integer) tableModel.getValueAt(modelRow, 0);
            
            String sql = "UPDATE inventory SET item_name=?, description=?, quantity=?, price=?, category=?, supplier=?, last_updated=CURRENT_TIMESTAMP WHERE id=?";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            
            pstmt.setString(1, itemNameField.getText().trim());
            pstmt.setString(2, descriptionArea.getText().trim());
            pstmt.setInt(3, Integer.parseInt(quantityField.getText().trim()));
            pstmt.setDouble(4, Double.parseDouble(priceField.getText().trim()));
            pstmt.setString(5, categoryField.getText().trim());
            pstmt.setString(6, supplierField.getText().trim());
            pstmt.setInt(7, id);
            
            int result = pstmt.executeUpdate();
            pstmt.close();
            
            if (result > 0) {
                statusLabel.setText("Item updated successfully!");
                statusLabel.setForeground(Color.GREEN);
                loadInventoryData();
            }
        } catch (SQLException e) {
            statusLabel.setText("Error updating item: " + e.getMessage());
            statusLabel.setForeground(Color.RED);
            e.printStackTrace();
        }
    }
    
    private void deleteItem() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to delete.");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this item?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int modelRow = inventoryTable.convertRowIndexToModel(selectedRow);
                int id = (Integer) tableModel.getValueAt(modelRow, 0);
                
                String sql = "DELETE FROM inventory WHERE id=?";
                PreparedStatement pstmt = connection.prepareStatement(sql);
                pstmt.setInt(1, id);
                
                int result = pstmt.executeUpdate();
                pstmt.close();
                
                if (result > 0) {
                    statusLabel.setText("Item deleted successfully!");
                    statusLabel.setForeground(Color.GREEN);
                    clearFields();
                    loadInventoryData();
                }
            } catch (SQLException e) {
                statusLabel.setText("Error deleting item: " + e.getMessage());
                statusLabel.setForeground(Color.RED);
                e.printStackTrace();
            }
        }
    }
    
    private void loadSelectedItem() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow != -1) {
            int modelRow = inventoryTable.convertRowIndexToModel(selectedRow);
            
            itemNameField.setText((String) tableModel.getValueAt(modelRow, 1));
            descriptionArea.setText((String) tableModel.getValueAt(modelRow, 2));
            quantityField.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
            priceField.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));
            categoryField.setText((String) tableModel.getValueAt(modelRow, 5));
            supplierField.setText((String) tableModel.getValueAt(modelRow, 6));
        }
    }
    
    private void clearFields() {
        itemNameField.setText("");
        descriptionArea.setText("");
        quantityField.setText("");
        priceField.setText("");
        categoryField.setText("");
        supplierField.setText("");
    }
    
    private boolean validateInput() {
        if (itemNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Item name is required!");
            return false;
        }
        
        try {
            Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid quantity (number)!");
            return false;
        }
        
        try {
            Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid price (decimal)!");
            return false;
        }
        
        return true;
    }
    
    private void loadInventoryData() {
        try {
            tableModel.setRowCount(0); // Clear existing data
            
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM inventory ORDER BY id");
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("item_name"),
                    rs.getString("description"),
                    rs.getInt("quantity"),
                    String.format("%.2f", rs.getDouble("price")),
                    rs.getString("category"),
                    rs.getString("supplier"),
                    dateFormat.format(rs.getTimestamp("created_date")),
                    dateFormat.format(rs.getTimestamp("last_updated"))
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            stmt.close();
            
            statusLabel.setText("Data loaded successfully! Total items: " + tableModel.getRowCount());
            statusLabel.setForeground(Color.BLUE);
            
        } catch (SQLException e) {
            statusLabel.setText("Error loading data: " + e.getMessage());
            statusLabel.setForeground(Color.RED);
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getLookAndFeel());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            new InventoryApp().setVisible(true);
        });
    }
}