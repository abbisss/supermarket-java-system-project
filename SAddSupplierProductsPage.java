import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SAddSupplierProductsPage extends JFrame {

    // Panels & Components
    JPanel topPanel, centerPanel, bottomPanel, formPanel, buttonPanel;
    JLabel titleLabel, supplierLabel, nameLabel, priceLabel, stockLabel, barcodeLabel;
    JComboBox<String> supplierCombo;
    JTextField nameField, priceField, stockField, barcodeField;
    JButton addProductButton, backButton;
    JTable orderTable;
    DefaultTableModel tableModel;

    // Order Info
    int orderID;
    double totalAmount = 0.0;
    final double SELL_MULTIPLIER = 1.5; //used to get sell price
    boolean orderCreated = false;

    public SAddSupplierProductsPage() {
        this.setTitle("Add Supplier Products");
        this.setLayout(new BorderLayout());
        this.getContentPane().setBackground(new Color(255,193,7));

        // TITLE
        titleLabel = new JLabel("Add Products to Supplier Order", JLabel.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(255,193,7));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setPreferredSize(new Dimension(800, 70));
        this.add(titleLabel, BorderLayout.NORTH);

        // TOP FORM PANEL - Reordered with barcode first
        formPanel = new JPanel(new GridLayout(5,2,10,10));
        formPanel.setBackground(new Color(255,193,7));

        // Barcode field first for scanning
        barcodeLabel = new JLabel("Barcode:");
        barcodeField = new JTextField();
        // Auto-select all text when barcode field gets focus for quick scanning
        barcodeField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                SwingUtilities.invokeLater(() -> {
                    barcodeField.selectAll();
                });
            }
        });
        // Auto-move to next field after barcode scan (when Enter is pressed)
        barcodeField.addActionListener(e -> nameField.requestFocusInWindow());

        supplierLabel = new JLabel("Supplier:");
        supplierCombo = new JComboBox<>();
        loadSuppliers();

        nameLabel = new JLabel("Product Name:");
        nameField = new JTextField();
        // Auto-move to next field when Enter is pressed
        nameField.addActionListener(e -> priceField.requestFocusInWindow());

        priceLabel = new JLabel("Buy Price:");
        priceField = new JTextField();
        // Auto-move to next field when Enter is pressed
        priceField.addActionListener(e -> stockField.requestFocusInWindow());

        stockLabel = new JLabel("Stock Quantity:");
        stockField = new JTextField();
        // Auto-add product when Enter is pressed in stock field
        stockField.addActionListener(e -> addProduct());

        // Add components to form in new order (barcode first)
        formPanel.add(barcodeLabel);
        formPanel.add(barcodeField);
        formPanel.add(supplierLabel);
        formPanel.add(supplierCombo);
        formPanel.add(nameLabel);
        formPanel.add(nameField);
        formPanel.add(priceLabel);
        formPanel.add(priceField);
        formPanel.add(stockLabel);
        formPanel.add(stockField);

        this.add(formPanel, BorderLayout.WEST);

        // CENTER TABLE - Updated to include Barcode column
        tableModel = new DefaultTableModel(new Object[]{"Product Name","Buy Price","Sell Price","Quantity","Barcode"},0);
        orderTable = new JTable(tableModel);
        orderTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(orderTable);

        this.add(scrollPane, BorderLayout.CENTER);

        // BUTTONS
        buttonPanel = new JPanel(new GridLayout(1,2,10,0));
        buttonPanel.setBackground(new Color(255,193,7));

        addProductButton = new JButton("Add Product");
        backButton = new JButton("Close Order");

        buttonPanel.add(addProductButton);
        buttonPanel.add(backButton);

        this.add(buttonPanel, BorderLayout.SOUTH);

        // EVENT LISTENERS
        addProductButton.addActionListener(e -> addProduct());
        backButton.addActionListener(e -> closeOrder());

        // FRAME SETTINGS
        ImageIcon image = new ImageIcon("images/supermarketicon.png");
        this.setIconImage(image.getImage());
        WindowHelper.apply(this);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        // SCALING
        this.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) { scaleComponents(); }
        });

        // Set focus to barcode field immediately for quick scanning
        SwingUtilities.invokeLater(() -> {
            barcodeField.requestFocusInWindow();
            barcodeField.selectAll();
        });
    }

    private void loadSuppliers() {
        try {
            Connection conn = DBconnection.getConnection();
            PreparedStatement pst = conn.prepareStatement("SELECT name FROM supplier");
            ResultSet rs = pst.executeQuery();
            while(rs.next()) {
                supplierCombo.addItem(rs.getString("name"));
            }
            rs.close();
            pst.close();
            conn.close();
        } catch(Exception e) { e.printStackTrace(); }
    }

    private void createSupplyOrder() {
        try {
            Connection conn = DBconnection.getConnection();
            String sql = "INSERT INTO supply_order (suppliername, orderDate, totalAmount) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pst.setString(1, (String)supplierCombo.getSelectedItem());
            pst.setDate(2, Date.valueOf(LocalDate.now()));
            pst.setDouble(3, 0.0);
            pst.executeUpdate();

            ResultSet rs = pst.getGeneratedKeys();
            if(rs.next()) {
                orderID = rs.getInt(1);
                orderCreated = true;
            }

            rs.close();
            pst.close();
            conn.close();
        } catch(Exception e) { e.printStackTrace(); }
    }

    private void addProduct() {
        String productName = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        String stockText = stockField.getText().trim();
        String barcode = barcodeField.getText().trim();

        if(productName.isEmpty() || priceText.isEmpty() || stockText.isEmpty() || barcode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all fields including barcode!");
            // Set focus back to the first empty field
            if (barcode.isEmpty()) {
                barcodeField.requestFocusInWindow();
            } else if (productName.isEmpty()) {
                nameField.requestFocusInWindow();
            } else if (priceText.isEmpty()) {
                priceField.requestFocusInWindow();
            } else if (stockText.isEmpty()) {
                stockField.requestFocusInWindow();
            }
            return;
        }

        double buyPrice;
        int quantity;
        try {
            buyPrice = Double.parseDouble(priceText);
            quantity = Integer.parseInt(stockText);
            
            // Validate positive values
            if (buyPrice < 0) {
                JOptionPane.showMessageDialog(this, "Price must be a positive number!", "Error", JOptionPane.ERROR_MESSAGE);
                priceField.requestFocusInWindow();
                priceField.selectAll();
                return;
            }
            
            if (quantity < 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be a positive number!", "Error", JOptionPane.ERROR_MESSAGE);
                stockField.requestFocusInWindow();
                stockField.selectAll();
                return;
            }
        } catch(NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid price or quantity format!", "Error", JOptionPane.ERROR_MESSAGE);
            // Set focus to the problematic field
            try {
                Double.parseDouble(priceText);
                // If price is valid, then stock must be invalid
                stockField.requestFocusInWindow();
                stockField.selectAll();
            } catch (NumberFormatException ex) {
                priceField.requestFocusInWindow();
                priceField.selectAll();
            }
            return;
        }

        // Create order only when first product is added
        if (!orderCreated) {
            createSupplyOrder();
        }

        double sellPrice = buyPrice * SELL_MULTIPLIER;
        String supplierName = (String)supplierCombo.getSelectedItem();

        try {
            Connection conn = DBconnection.getConnection();

            // Check if product exists by name OR barcode
            PreparedStatement pstCheck = conn.prepareStatement("SELECT * FROM product WHERE Name=? OR barcode=?");
            pstCheck.setString(1, productName);
            pstCheck.setString(2, barcode);
            ResultSet rs = pstCheck.executeQuery();

            if(rs.next()) {
                String existingName = rs.getString("Name");
                String existingBarcode = rs.getString("barcode");
                
                // Check for conflicts
                if (productName.equals(existingName) && !barcode.equals(existingBarcode)) {
                    // Same name but different barcode - ask user what to do
                    int response = JOptionPane.showConfirmDialog(this, 
                        "Product name already exists with a different barcode!\n" +
                        "Existing barcode: " + existingBarcode + "\n" +
                        "New barcode: " + barcode + "\n\n" +
                        "Do you want to update the barcode?",
                        "Barcode Conflict", 
                        JOptionPane.YES_NO_OPTION);
                    
                    if (response != JOptionPane.YES_OPTION) {
                        conn.close();
                        return;
                    }
                } else if (!productName.equals(existingName) && barcode.equals(existingBarcode)) {
                    // Same barcode but different name
                    JOptionPane.showMessageDialog(this, 
                        "Barcode already exists for product: " + existingName + "\n" +
                        "Please use a different barcode.", 
                        "Barcode Conflict", 
                        JOptionPane.WARNING_MESSAGE);
                    conn.close();
                    return;
                }
                
                // Update existing product - stock, price, and barcode
                int currentStock = rs.getInt("Stock");
                PreparedStatement pstUpdate = conn.prepareStatement(
                    "UPDATE product SET Stock=?, Price=?, barcode=? WHERE Name=?");
                pstUpdate.setInt(1, currentStock + quantity);
                pstUpdate.setDouble(2, sellPrice);
                pstUpdate.setString(3, barcode);
                pstUpdate.setString(4, productName);
                pstUpdate.executeUpdate();
                pstUpdate.close();
            } else {
                // Product does not exist - insert new product with barcode
                PreparedStatement pstInsert = conn.prepareStatement(
                    "INSERT INTO product (Name, Stock, Price, barcode) VALUES (?, ?, ?, ?)");
                pstInsert.setString(1, productName);
                pstInsert.setInt(2, quantity);
                pstInsert.setDouble(3, sellPrice);
                pstInsert.setString(4, barcode);
                pstInsert.executeUpdate();
                pstInsert.close();
            }

            // Insert into supplier_order_products
            PreparedStatement pstOrderProd = conn.prepareStatement(
                "INSERT INTO supply_order_products (orderID, suppliername, productname, quantity, price) VALUES (?,?,?,?,?)");
            pstOrderProd.setInt(1, orderID);
            pstOrderProd.setString(2, supplierName);
            pstOrderProd.setString(3, productName);
            pstOrderProd.setInt(4, quantity);
            pstOrderProd.setDouble(5, buyPrice);
            pstOrderProd.executeUpdate();
            pstOrderProd.close();

            //Update totalAmount in supply_order
            totalAmount += buyPrice * quantity;
            PreparedStatement pstTotal = conn.prepareStatement(
                "UPDATE supply_order SET totalAmount=? WHERE orderID=?");
            pstTotal.setDouble(1, totalAmount);
            pstTotal.setInt(2, orderID);
            pstTotal.executeUpdate();
            pstTotal.close();

            conn.close();

            //add to table (to see it) - including barcode
            tableModel.addRow(new Object[]{productName, buyPrice, sellPrice, quantity, barcode});

            // Clear fields and set focus back to barcode for next product
            nameField.setText("");
            priceField.setText("");
            stockField.setText("");
            barcodeField.setText("");
            barcodeField.requestFocusInWindow();

        } catch(Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding product: " + e.getMessage());
        }
    }

    private void closeOrder() {
        if (!orderCreated) {
            // No products were added, so no order was created
            JOptionPane.showMessageDialog(this, "Order cancelled - no products were added.");
            SuppliersPage suppliersPage = new SuppliersPage();
            suppliersPage.setVisible(true);
            this.dispose();
            return;
        }

        if (totalAmount == 0.0) {
            // Order has zero amount, delete it from database
            try {
                Connection conn = DBconnection.getConnection();
                
                // First delete from supply_order_products
                PreparedStatement pstDeleteProducts = conn.prepareStatement(
                    "DELETE FROM supply_order_products WHERE orderID = ?");
                pstDeleteProducts.setInt(1, orderID);
                pstDeleteProducts.executeUpdate();
                pstDeleteProducts.close();
                
                // Then delete from supply_order
                PreparedStatement pstDeleteOrder = conn.prepareStatement(
                    "DELETE FROM supply_order WHERE orderID = ?");
                pstDeleteOrder.setInt(1, orderID);
                pstDeleteOrder.executeUpdate();
                pstDeleteOrder.close();
                
                conn.close();
                
                JOptionPane.showMessageDialog(this, "Order cancelled - no products with valid quantities were added.");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error cancelling order.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Order Completed. Total Amount: $" + totalAmount);
        }
        
        new SuppliersPage().setVisible(true);
        this.dispose();
    }

    private void scaleComponents() {
        int w = this.getWidth();
        int h = this.getHeight();
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, Math.max(16, h/30)));
        orderTable.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        orderTable.setRowHeight(Math.max(20, h/30));
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        stockField.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        barcodeField.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        
        // Scale buttons
        addProductButton.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        
        // Scale labels
        supplierLabel.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        barcodeLabel.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
        
        // Scale combo box
        supplierCombo.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h/40)));
    }
}