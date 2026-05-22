import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.sql.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Cartpage extends JFrame {

    JPanel productsPanel, cartPanel, checkoutPanel, radioPanel, rightPanel;
    JLabel productsLabel, cartLabel, productsearchLabel, barcodeSearchLabel, totalCheckoutLabel, nameLabel, paymentLabel, pointsLabel;
    JButton backButton, submitButton, addCustomerButton, clearCartButton, printButton;
    JTextField productseachField, barcodeSearchField, customerNameField;
    JTable productsTable, cartTable;
    JScrollPane productsScrollPane, cartScrollPane;
    JRadioButton cashRadio, visaRadio, pointsRadio;
    ButtonGroup paymentGroup;

    public Cartpage() throws SQLException {
        WindowHelper.apply(this);
        
        //products panel
        productsLabel = new JLabel("Products");
        productsLabel.setFont(new Font("Arial", Font.BOLD, 24));

        productsearchLabel = new JLabel("Search by Name:");
        productsearchLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        barcodeSearchLabel = new JLabel("Search by Barcode:");
        barcodeSearchLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        productseachField = new JTextField(20);
        productseachField.setFont(new Font("Arial", Font.PLAIN, 16));
        productseachField.setPreferredSize(new Dimension(1000, 30));
        productseachField.setBackground(Color.WHITE);
        productseachField.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        // Live search for product name field
        productseachField.getDocument().addDocumentListener(new DocumentListener() {
            private Timer timer;
            
            public void insertUpdate(DocumentEvent e) { 
                restartTimer();
            }
            public void removeUpdate(DocumentEvent e) { 
                restartTimer();
            }
            public void changedUpdate(DocumentEvent e) { 
                restartTimer();
            }
            
            private void restartTimer() {
                if (timer != null && timer.isRunning()) {
                    timer.stop();
                }
                timer = new Timer(300, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        searchProducts();
                    }
                });
                timer.setRepeats(false);
                timer.start();
            }
        });

        // Barcode search field
        barcodeSearchField = new JTextField(20);
        barcodeSearchField.setFont(new Font("Arial", Font.PLAIN, 16));
        barcodeSearchField.setPreferredSize(new Dimension(1000, 30));
        barcodeSearchField.setBackground(Color.WHITE);
        barcodeSearchField.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        // Live search for barcode field with auto-add feature
        barcodeSearchField.getDocument().addDocumentListener(new DocumentListener() {
            private Timer timer;
            
            public void insertUpdate(DocumentEvent e) { 
                String barcode = barcodeSearchField.getText().trim();
                
                // Cancel previous timer if exists
                if (timer != null && timer.isRunning()) {
                    timer.stop();
                }
                
                // Start new timer - wait for user to stop typing (barcode scanner usually inputs quickly)
                timer = new Timer(500, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        // Only search if barcode is reasonable length (typical barcodes are 8-13 digits)
                        if (barcode.length() >= 8 && barcode.length() <= 20) {
                            searchProducts();
                        }
                    }
                });
                timer.setRepeats(false);
                timer.start();
            }
            
            public void removeUpdate(DocumentEvent e) { 
                // Don't search on removal, only on insertion (barcode scanners only add characters)
            }
            
            public void changedUpdate(DocumentEvent e) { 
                // Don't search on style changes
            }
        });

        // Focus listener to select all text when barcode field gets focus (for quick scanning)
        barcodeSearchField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                SwingUtilities.invokeLater(() -> {
                    barcodeSearchField.selectAll();
                });
            }
        });

        String[] columns = {"Product", "Price($)", "Quantity", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2 || column == 3;
            }
        };
        loadProducts(model);

        backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setBackground(new Color(220, 220, 220));
        backButton.addActionListener(e -> {
            new MainCashierPage();
            this.dispose();
        });

        productsTable = new JTable(model);
        productsTable.getTableHeader().setReorderingAllowed(false);
        productsTable.setFont(new Font("Arial", Font.PLAIN, 14));
        productsTable.setRowHeight(30);
        productsTable.getColumnModel().getColumn(3).setCellRenderer(new ButtonRenderer());
        productsTable.getColumnModel().getColumn(3).setCellEditor(new ButtonEditor(new JCheckBox()));
        productsScrollPane = new JScrollPane(productsTable, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        productsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        productsPanel.setPreferredSize(new Dimension(this.getWidth() / 2, this.getHeight()));
        productsPanel.setBackground(new Color(245, 245, 245));
        productsPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, new Color(200, 200, 200)));

        //products label
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weighty = 0;
        gbc.gridwidth = 2;
        productsPanel.add(productsLabel, gbc);
        
        //back button
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        productsPanel.add(backButton, gbc);
        
        // Reset constraints
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        //products search label
        gbc.gridx = 0; 
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        productsPanel.add(productsearchLabel, gbc);
        
        //products search field
        gbc.gridx = 1; 
        gbc.gridy = 1; 
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        productsPanel.add(productseachField, gbc);
        
        //barcode search label
        gbc.gridx = 0; 
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        productsPanel.add(barcodeSearchLabel, gbc);
        
        //barcode search field
        gbc.gridx = 1; 
        gbc.gridy = 2; 
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        productsPanel.add(barcodeSearchField, gbc);
        
        //products table
        gbc.gridx = 0; 
        gbc.gridy = 3; 
        gbc.gridwidth = 3;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        productsPanel.add(productsScrollPane, gbc);

        // cart panel
        cartLabel = new JLabel("Cart"); 
        cartLabel.setFont(new Font("Arial", Font.BOLD, 24));

        clearCartButton = new JButton("Clear Cart");
        clearCartButton.setFont(new Font("Arial", Font.BOLD, 14));
        clearCartButton.setBackground(new Color(255, 100, 100));
        clearCartButton.setForeground(Color.WHITE);
        clearCartButton.addActionListener(e -> {
            int response = JOptionPane.showConfirmDialog(this, "Are you sure you want to clear the cart?", "Confirm Clear Cart", JOptionPane.YES_NO_OPTION);
            if (response == JOptionPane.YES_OPTION) {
                clearCart();
            }
        });

        printButton = new JButton("Print");
        printButton.setFont(new Font("Arial", Font.BOLD, 14));
        printButton.setBackground(new Color(100, 150, 250));
        printButton.setForeground(Color.WHITE);
        printButton.addActionListener(e -> printCart());

        cartTable = new JTable(new DefaultTableModel(
                new Object[]{"Product", "Price($)", "Quantity", "Action"}, 0) { 
            @Override 
            public boolean isCellEditable(int row, int column) { 
                return column == 3;
            } 
        });
        cartTable.getTableHeader().setReorderingAllowed(false);
        cartTable.setFont(new Font("Arial", Font.PLAIN, 14));
        cartTable.setRowHeight(35);
        cartTable.getColumnModel().getColumn(3).setCellRenderer(new CartButtonRenderer());
        cartTable.getColumnModel().getColumn(3).setCellEditor(new CartButtonEditor(new JCheckBox()));

        cartScrollPane = new JScrollPane(cartTable, 
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, 
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        pointsLabel = new JLabel("Points: 0");      
        pointsLabel.setFont(new Font("Arial", Font.BOLD, 14)); 

        cartPanel = new JPanel(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        cartPanel.setPreferredSize(new Dimension(this.getWidth() / 2, this.getHeight()));
        cartPanel.setBackground(new Color(230, 240, 255));
        cartPanel.setBorder(BorderFactory.createMatteBorder(0, 2, 0, 0, new Color(200, 200, 200)));
        
        // cart label
        gbc.gridx = 0; 
        gbc.gridy = 0; 
        gbc.weighty = 0;
        cartPanel.add(cartLabel, gbc);

        // cart table
        gbc.gridx = 0; 
        gbc.gridy = 1; 
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        cartPanel.add(cartScrollPane, gbc);

        // points label
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        cartPanel.add(pointsLabel, gbc);

        // print button
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        cartPanel.add(printButton, gbc);

        // clear cart button
        gbc.gridx = 1;
        gbc.gridy = 2;
        cartPanel.add(clearCartButton, gbc);

        // checkout panel
        nameLabel = new JLabel("Customer Name:");
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        customerNameField = new JTextField(20);
        customerNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        customerNameField.addActionListener(e -> submitOrder());
        customerNameField.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){ updatePointsLabel(customerNameField.getText()); }
            public void removeUpdate(DocumentEvent e){ updatePointsLabel(customerNameField.getText()); }
            public void changedUpdate(DocumentEvent e){ updatePointsLabel(customerNameField.getText()); }
        });

        totalCheckoutLabel = new JLabel("Total: $0.0");
        totalCheckoutLabel.setFont(new Font("Arial", Font.BOLD, 16));

        paymentLabel = new JLabel("Payment Method:");
        paymentLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        checkoutPanel = new JPanel(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        checkoutPanel.setBackground(new Color(230, 240, 255));
        checkoutPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 10, 20, 10)
        ));

        //name label
        gbc.gridx = 0; 
        gbc.gridy = 0;
        checkoutPanel.add(nameLabel, gbc);

        //name field
        gbc.gridx = 1; 
        gbc.gridy = 0;
        checkoutPanel.add(customerNameField, gbc);

        // add customer button
        addCustomerButton = new JButton("Add New Customer");
        addCustomerButton.setFont(new Font("Arial", Font.BOLD, 14));
        addCustomerButton.setBackground(new Color(100, 150, 250));
        addCustomerButton.setForeground(Color.WHITE);
        addCustomerButton.addActionListener(e -> { 
            clearCart();
            new CartAddCustomerPage();
        }); 

        gbc.gridx = 0; 
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        checkoutPanel.add(addCustomerButton, gbc);

        gbc.gridwidth = 1;

        //total label
        gbc.gridx = 0; 
        gbc.gridy = 2; 
        gbc.gridwidth = 2;
        checkoutPanel.add(totalCheckoutLabel, gbc);

        //payment label
        gbc.gridx = 0; 
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        checkoutPanel.add(paymentLabel, gbc);

        // radio panel
        cashRadio = new JRadioButton("Cash");
        cashRadio.setFont(new Font("Arial", Font.PLAIN, 14));

        visaRadio = new JRadioButton("Visa");
        visaRadio.setFont(new Font("Arial", Font.PLAIN, 14));

        pointsRadio = new JRadioButton("Points");
        pointsRadio.setFont(new Font("Arial", Font.PLAIN, 14));

        paymentGroup = new ButtonGroup();
        paymentGroup.add(cashRadio);
        paymentGroup.add(visaRadio);
        paymentGroup.add(pointsRadio);

        radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        radioPanel.setBackground(new Color(230, 240, 255));
        radioPanel.add(cashRadio);
        radioPanel.add(visaRadio);
        radioPanel.add(pointsRadio);

        submitButton = new JButton("Submit");
        submitButton.setFont(new Font("Arial", Font.BOLD, 16));
        submitButton.setBackground(new Color(100, 150, 250));
        submitButton.setForeground(Color.WHITE);
        submitButton.addActionListener(e -> submitOrder());

        // adding the radio panel to the checkout panel
        gbc.gridx = 1; 
        gbc.gridy = 3;
        checkoutPanel.add(radioPanel, gbc);

        // submit button added to the checkout panel
        gbc.gridx = 0; 
        gbc.gridy = 4; 
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        checkoutPanel.add(submitButton, gbc);
        

        // right panel containing cart and checkout (wrapper)
        rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(cartPanel, BorderLayout.CENTER);
        rightPanel.add(checkoutPanel, BorderLayout.SOUTH);

        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                scaleComponents();
            }
        });

        ImageIcon image = new ImageIcon("images/supermarketicon.png");
        this.setIconImage(image.getImage());
        this.setLayout(new BorderLayout());
        this.add(productsPanel, BorderLayout.WEST);
        this.add(rightPanel, BorderLayout.EAST);
        this.setTitle("Cart Page");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
        
        // Set focus to barcode field for immediate scanning
        barcodeSearchField.requestFocusInWindow();
    }

    // product methods
    private void searchProducts() {
        DefaultTableModel model = (DefaultTableModel) productsTable.getModel();
        String nameText = productseachField.getText().trim();
        String barcodeText = barcodeSearchField.getText().trim();
        model.setRowCount(0);
        try {
            if (nameText.isEmpty() && barcodeText.isEmpty()){
               loadProducts(model);
            } 
            else {
                loadSearchedProduct(model, nameText, barcodeText); 
            }
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
    }

    private void loadProducts(DefaultTableModel model) throws SQLException {
        Connection conn = null; 
        PreparedStatement pst = null;
        ResultSet rs = null;
        try { 
            conn = DBconnection.getConnection();
            pst = conn.prepareStatement("SELECT * FROM product WHERE stock > 0");
            rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString("name"), rs.getDouble("price"), 1, "Add to Cart"});
            }
        } finally { 
            if (rs != null) rs.close();
            if (pst != null) pst.close(); 
            if (conn != null) conn.close(); 
        }
    }

    private void loadSearchedProduct(DefaultTableModel model, String nameText, String barcodeText) throws SQLException {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = DBconnection.getConnection();
            
            if (!barcodeText.isEmpty()) {
                // Search by barcode (exact match)
                pst = conn.prepareStatement("SELECT * FROM product WHERE barcode = ? AND stock > 0");
                pst.setString(1, barcodeText);
                rs = pst.executeQuery();
                
                boolean productFound = false;
                while (rs.next()) {
                    productFound = true;
                    String productName = rs.getString("name");
                    double price = rs.getDouble("price");
                    int stock = rs.getInt("stock");
                    
                    // Add to table for display
                    model.addRow(new Object[]{productName, price, 1, "Add to Cart"});
                    
                    // Auto-add to cart after successful barcode scan
                    if (stock > 0) {
                        addProductToCartFromBarcode(productName, price, stock);
                    }
                }
                
                if (productFound) {
                    // Auto-clear barcode field after successful scan
                    SwingUtilities.invokeLater(() -> {
                        barcodeSearchField.setText("");
                        barcodeSearchField.requestFocus();
                    });
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "No product found with barcode: " + barcodeText, 
                        "Scan Failed", 
                        JOptionPane.WARNING_MESSAGE);
                }
            } else {
                // Search by name (partial match) - no auto-add
                pst = conn.prepareStatement("SELECT * FROM product WHERE name LIKE ? AND stock > 0");
                pst.setString(1, "%" + nameText + "%");
                rs = pst.executeQuery();
                while (rs.next()) {
                    model.addRow(new Object[]{rs.getString("name"), rs.getDouble("price"), 1, "Add to Cart"});
                }
            }
        } finally { 
            if (rs != null) rs.close(); 
            if (pst != null) pst.close(); 
            if (conn != null) conn.close(); 
        }
    }
    
    // NEW METHOD: Handle adding product to cart from barcode scan
    private void addProductToCartFromBarcode(String productName, double price, int stock) {
        // Check if product already exists in cart
        boolean productExistsInCart = false;
        DefaultTableModel cartModel = (DefaultTableModel) cartTable.getModel();
        
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            if (productName.equals(cartModel.getValueAt(i, 0))) {
                // Product exists, increase quantity by 1
                int oldQty = (int) cartModel.getValueAt(i, 2);
                if (oldQty + 1 <= stock) {
                    cartModel.setValueAt(oldQty + 1, i, 2);
                    updateStock(productName, 1);
                    updateCheckoutTotal();
                    
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Cannot add more of " + productName + ". Max stock available: " + stock, 
                        "Stock Limit", JOptionPane.WARNING_MESSAGE);
                }
                productExistsInCart = true;
                break;
            }
        }
        
        if (!productExistsInCart) {
            // Product doesn't exist in cart, add it
            updateStock(productName, 1);
            addToCart(productName, price, 1);
        }
    }
    
    private void addToCart(String productName, double price, int quantity) {
        DefaultTableModel cartModel = (DefaultTableModel) cartTable.getModel();
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            if (productName.equals(cartModel.getValueAt(i, 0))) {
                int oldQty = (int) cartModel.getValueAt(i, 2);
                cartModel.setValueAt(oldQty + quantity, i, 2);
                updateCheckoutTotal();
                return;
            }
        }
        cartModel.addRow(new Object[]{productName, price, quantity, "Delete"});
        updateCheckoutTotal();
    }
    
    //cart methods
    private int getStock(String productName) throws SQLException {
        Connection conn = null; 
        PreparedStatement pst = null; 
        ResultSet rs = null;
        int stock = 0;
        try {
            conn = DBconnection.getConnection();
            pst = conn.prepareStatement("SELECT stock FROM product WHERE name=?");
            pst.setString(1, productName);
            rs = pst.executeQuery();
            if (rs.next()){
               stock = rs.getInt("stock");
            } 
        } finally { 
            if (rs != null) rs.close(); 
            if (pst != null) pst.close(); 
            if (conn != null) conn.close(); 
        }
        return stock;
    }

    private void updateStock(String productName, int qtyChange) {
        Connection conn = null; 
        PreparedStatement pst = null;
        try {
            conn = DBconnection.getConnection();
            pst = conn.prepareStatement("UPDATE product SET stock = stock - ? WHERE name = ? AND stock >= ?");
            pst.setInt(1, qtyChange);
            pst.setString(2, productName);
            pst.setInt(3, Math.max(0, qtyChange));
            pst.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        finally { 
            try { 
                if (pst != null) pst.close(); 
                if (conn != null) conn.close(); 
            } catch (SQLException ex) { ex.printStackTrace(); } 
        }
    }

    private void returnStock(String productName, int quantity) {
        Connection conn = null; 
        PreparedStatement pst = null;
        try {
            conn = DBconnection.getConnection();
            pst = conn.prepareStatement("UPDATE product SET stock = stock + ? WHERE name = ?");
            pst.setInt(1, quantity);
            pst.setString(2, productName);
            pst.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        finally { 
            try { 
                if (pst != null) pst.close(); 
                if (conn != null) conn.close(); 
            } catch (SQLException ex) { ex.printStackTrace(); } 
        }
    }

   private void submitOrder() {
    String name = customerNameField.getText().trim();
    String paymentMethod = cashRadio.isSelected() ? "Cash" : 
                           visaRadio.isSelected() ? "Visa" :
                           pointsRadio.isSelected() ? "Points" : "None";

    double total = 0;
    DefaultTableModel cartModel = (DefaultTableModel) cartTable.getModel();
    for (int i = 0; i < cartModel.getRowCount(); i++) {
        double price = (double) cartModel.getValueAt(i, 1);
        int qty = (int) cartModel.getValueAt(i, 2);
        total += qty * price;
    }
    int emailpts = (int)Math.round(total);

    if (name.isEmpty() || paymentMethod.equals("None") || cartModel.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Please add products, fill all fields and select a payment method.", "Warning", JOptionPane.WARNING_MESSAGE);
        return;
    }

    String email = "";
    int customerID = -1;
    int customerPoints = 0;
    try (Connection conn = DBconnection.getConnection()) {
        String sql = "SELECT customerID, email, points FROM customers WHERE customername = ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, name);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            customerID = rs.getInt("customerID");
            email = rs.getString("email");
            customerPoints = rs.getInt("points");
        } else {
            JOptionPane.showMessageDialog(this, "No customer found with that name.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error fetching customer: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    if (paymentMethod.equals("Points")) {
        if (customerPoints < total) {
            JOptionPane.showMessageDialog(this, "Not enough points to pay for this order.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        } else {
            try (Connection conn = DBconnection.getConnection()) {
                String sqlUpdatePoints = "UPDATE customers SET points = points - ? WHERE customerID = ?";
                PreparedStatement pstUpdate = conn.prepareStatement(sqlUpdatePoints);
                pstUpdate.setInt(1, (int)Math.round(total));
                pstUpdate.setInt(2, customerID);
                pstUpdate.executeUpdate();
                customerPoints -= (int)Math.round(total);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            total = 0;
        }
    }

    int receiptID = insertReceipt(customerID, name, total, paymentMethod);

    try (Connection conn = DBconnection.getConnection()) {
        String sqlItem = "INSERT INTO receipt_items (receiptID, productName, price, quantity) VALUES (?, ?, ?, ?)";
        PreparedStatement pstItem = conn.prepareStatement(sqlItem);
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String product = (String) cartModel.getValueAt(i, 0);
            double price = (double) cartModel.getValueAt(i, 1);
            int qty = (int) cartModel.getValueAt(i, 2);
            pstItem.setInt(1, receiptID);
            pstItem.setString(2, product);
            pstItem.setDouble(3, price);
            pstItem.setInt(4, qty);
            pstItem.addBatch();
        }
        pstItem.executeBatch();
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error inserting receipt items: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int newPoints = updatePoints(customerID, total, paymentMethod);
    if(paymentMethod.equals("Points")) newPoints = customerPoints;
    pointsLabel.setText("Points: " + newPoints);

    try {
        StringBuilder body = new StringBuilder();
        body.append("Hello ").append(name).append(",\n\n");
        body.append("Thank you for your order at Supermarket System!\n\n");
        body.append("Order Details:\n");
        body.append("Payment Method: ").append(paymentMethod).append("\n");
        body.append("Total Amount: $").append(Math.round(total * 100.0)/100.0).append("\n");
        body.append("Points Balance: ").append(newPoints).append("\n");
        if (!paymentMethod.equals("Points")) {
            int pointsEarned = (int)Math.round(total / 10.0);
            body.append("Points Earned This Order: ").append(pointsEarned).append("\n");
        } else {
            body.append("Points Used for Payment: ").append(emailpts).append("\n");
        }
        body.append("\nWe appreciate your business and hope to see you again soon!\n\n");
        body.append("Best regards,\nSupermarket System");

        MailHelper.sendMail(
            "abbasscodingpc@gmail.com",
            email,
            "Order Confirmation",
            body.toString()
        );
    } catch (Exception e) {
        e.printStackTrace();
    }

    JOptionPane.showMessageDialog(this,
            "Order Submitted!\nCustomer: " + name +
            "\nEmail sent to: " + email +
            "\nPayment: " + paymentMethod +
            "\nTotal: $" + Math.round(total*100.0)/100.0,
            "Success", JOptionPane.INFORMATION_MESSAGE);

    cartModel.setRowCount(0);
    updateCheckoutTotal();
    customerNameField.setText("");
    paymentGroup.clearSelection();
    barcodeSearchField.requestFocusInWindow();
}

    private void updateCheckoutTotal() {
        DefaultTableModel cartModel = (DefaultTableModel) cartTable.getModel();
        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            double price = (double) cartModel.getValueAt(i, 1);
            int qty = (int) cartModel.getValueAt(i, 2);
            total += price * qty;
        }
        totalCheckoutLabel.setText(String.format("Total: $%.2f", total));
    }
    
    private void clearCart() {
        DefaultTableModel cartModel = (DefaultTableModel) cartTable.getModel();
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String productName = cartModel.getValueAt(i, 0).toString();
            int quantity = (int) cartModel.getValueAt(i, 2);
            returnStock(productName, quantity);
        }
        cartModel.setRowCount(0);
        updateCheckoutTotal();
        JOptionPane.showMessageDialog(this, "Cart cleared!", "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private int insertReceipt(int customerID, String customerName, double totalAmount, String paymentMethod) {
        int receiptID = -1;
        try (Connection conn = DBconnection.getConnection()) {
            String sql = "INSERT INTO receipt (customerID, customerName, totalAmount, paymentMethod, receiptDate) " +
                         "VALUES (?, ?, ?, ?, NOW())";
            PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pst.setInt(1, customerID);
            pst.setString(2, customerName);
            pst.setDouble(3, totalAmount);
            pst.setString(4, paymentMethod);

            pst.executeUpdate();

            ResultSet rs = pst.getGeneratedKeys();
            if (rs.next()) {
                receiptID = rs.getInt(1);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error inserting receipt: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return receiptID;
    }
    
    private void printCart() {
        DefaultTableModel cartModel = (DefaultTableModel) cartTable.getModel();
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Cart is empty.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = customerNameField.getText().trim();
        String paymentMethod = cashRadio.isSelected() ? "Cash" :
                               visaRadio.isSelected() ? "Visa" :
                               pointsRadio.isSelected() ? "Points" : "None";

        int customerID = -1;
        try (Connection conn = DBconnection.getConnection()) {
            String sql = "SELECT customerID FROM customers WHERE customername = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, name);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                customerID = rs.getInt("customerID");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching customer ID: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            double price = (double) cartModel.getValueAt(i, 1);
            int qty = (int) cartModel.getValueAt(i, 2);
            total += price * qty;
        }
        double roundedTotal = Math.round(total * 100.0) / 100.0;

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("receipt.txt"));
        int option = fileChooser.showSaveDialog(this);
        if (option != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = fileChooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(file)) {
            pw.println("=== Receipt ===");
            pw.println("Customer ID: " + customerID);
            pw.println("Customer Name: " + name);
            pw.println();
            pw.println("Product\tPrice\tQty");
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                String product = cartModel.getValueAt(i, 0).toString();
                double price = (double) cartModel.getValueAt(i, 1);
                int qty = (int) cartModel.getValueAt(i, 2);
                pw.println(product + "\t" + price + "\t" + qty);
            }
            pw.println();
            pw.println("Total Amount: $" + roundedTotal);
            pw.println("Payment Method: " + paymentMethod);

            JOptionPane.showMessageDialog(this, "Receipt saved to: " + file.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to save receipt: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }   

    private void insertReceiptItems(int receiptID) {
        DefaultTableModel cartModel = (DefaultTableModel) cartTable.getModel();
        try (Connection conn = DBconnection.getConnection()) {
            String sql = "INSERT INTO receipt_items (receiptID, productName, price, quantity) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                String product = (String) cartModel.getValueAt(i, 0);
                double price = (double) cartModel.getValueAt(i, 1);
                int qty = (int) cartModel.getValueAt(i, 2);

                pst.setInt(1, receiptID);
                pst.setString(2, product);
                pst.setDouble(3, price);
                pst.setInt(4, qty);
                pst.addBatch();
            }
            pst.executeBatch();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error inserting receipt items: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }   

    private void updatePointsLabel(String customerName){
        String n = customerName==null?"":customerName.trim();
        if(n.isEmpty()){ pointsLabel.setText("Points: 0"); return; }
        try(Connection conn=DBconnection.getConnection();
            PreparedStatement ps=conn.prepareStatement("SELECT points FROM customers WHERE customername=?")){
            ps.setString(1,n);
            ResultSet rs=ps.executeQuery();
            if(rs.next()) pointsLabel.setText("Points: "+rs.getInt("points"));
            else pointsLabel.setText("Points: 0");
        }catch(Exception ex){ ex.printStackTrace(); pointsLabel.setText("Points: 0"); }
    }

    private int updatePoints(int customerID, double total, String paymentMethod) { 
        int newPoints = 0;
        if (paymentMethod.equals("Points")) return getCustomerPoints(customerID);

        try (Connection conn = DBconnection.getConnection()) {
            String sqlUpdate = "UPDATE customers SET points = points + ? WHERE customerID = ?";
            PreparedStatement pst = conn.prepareStatement(sqlUpdate);
            int pointsToAdd = (int)Math.round(total);
            pst.setInt(1, pointsToAdd);
            pst.setInt(2, customerID);
            pst.executeUpdate();

            newPoints = getCustomerPoints(customerID);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return newPoints;
    }

    private int getCustomerPoints(int customerID) {
        int points = 0;
        try (Connection conn = DBconnection.getConnection()) {
            String sql = "SELECT points FROM customers WHERE customerID = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, customerID);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) points = rs.getInt("points");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return points;
    }

    private void scaleComponents() {
        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        // Calculate proportional sizes
        int titleFontSize = Math.max(16, Math.min(frameWidth / 40, frameHeight / 30));
        int labelFontSize = Math.max(12, Math.min(frameWidth / 60, frameHeight / 40));
        int fieldFontSize = Math.max(12, Math.min(frameWidth / 70, frameHeight / 45));
        int buttonFontSize = Math.max(12, Math.min(frameWidth / 70, frameHeight / 45));

        // ===== Update fonts =====
        if (productsLabel != null) productsLabel.setFont(new Font("Segoe UI", Font.BOLD, titleFontSize));

        if (cartTable != null) {
            TableColumnModel columnModel = cartTable.getColumnModel();
            columnModel.getColumn(3).setPreferredWidth(Math.max(120, frameWidth / 10));
        }
        
        if (productsearchLabel != null) productsearchLabel.setFont(new Font("Segoe UI", Font.PLAIN, labelFontSize));
        if (barcodeSearchLabel != null) barcodeSearchLabel.setFont(new Font("Segoe UI", Font.PLAIN, labelFontSize));
        if (totalCheckoutLabel != null) totalCheckoutLabel.setFont(new Font("Segoe UI", Font.BOLD, labelFontSize));
        if (nameLabel != null) nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, labelFontSize));
        if (paymentLabel != null) paymentLabel.setFont(new Font("Segoe UI", Font.PLAIN, labelFontSize));
        if (pointsLabel != null) pointsLabel.setFont(new Font("Segoe UI", Font.PLAIN, labelFontSize));

        if (productseachField != null) productseachField.setFont(new Font("Segoe UI", Font.PLAIN, fieldFontSize));
        if (barcodeSearchField != null) barcodeSearchField.setFont(new Font("Segoe UI", Font.PLAIN, fieldFontSize));
        if (customerNameField != null) customerNameField.setFont(new Font("Segoe UI", Font.PLAIN, fieldFontSize));

        // Update button fonts
        JButton[] buttons = { backButton, submitButton, addCustomerButton, clearCartButton, printButton };
        for (JButton btn : buttons) {
            if (btn != null) btn.setFont(new Font("Segoe UI", Font.BOLD, buttonFontSize));
        }

        // Update radio button fonts
        JRadioButton[] radios = { cashRadio, visaRadio, pointsRadio };
        for (JRadioButton rb : radios) {
            if (rb != null) rb.setFont(new Font("Segoe UI", Font.PLAIN, fieldFontSize));
        }

        // Update table fonts
        if (productsTable != null) {
            productsTable.setFont(new Font("Segoe UI", Font.PLAIN, fieldFontSize));
            productsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, fieldFontSize));
        }
        if (cartTable != null) {
            cartTable.setFont(new Font("Segoe UI", Font.PLAIN, fieldFontSize));
            cartTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, fieldFontSize));
        }

        // ===== Update component sizes =====
        // Panel sizes
        if (productsPanel != null) productsPanel.setPreferredSize(new Dimension(frameWidth / 2, frameHeight));
        if (rightPanel != null) rightPanel.setPreferredSize(new Dimension(frameWidth / 2, frameHeight));

        // Table row heights
        int rowHeight = Math.max(25, frameHeight / 30);
        if (productsTable != null) productsTable.setRowHeight(rowHeight);
        if (cartTable != null) cartTable.setRowHeight(rowHeight);

        // Button sizes
        Dimension buttonSize = new Dimension(
            Math.min(140, frameWidth / 8),
            Math.min(40, frameHeight / 15)
        );
        for (JButton btn : buttons) {
            if (btn != null) btn.setPreferredSize(buttonSize);
        }

        // Text field sizes
        Dimension fieldSize = new Dimension(
            Math.min(250, frameWidth / 4),
            Math.min(35, frameHeight / 20)
        );
        if (productseachField != null) productseachField.setPreferredSize(fieldSize);
        if (barcodeSearchField != null) barcodeSearchField.setPreferredSize(fieldSize);
        if (customerNameField != null) customerNameField.setPreferredSize(fieldSize);

        // Revalidate and repaint
        this.revalidate();
        this.repaint();
    }

    // classes of renderers and editors for table buttons
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() { 
            setOpaque(true); 
            setText("Add to Cart");
            setFont(new Font("Arial", Font.BOLD, 13));
            setBackground(new Color(76, 175, 80));
            setForeground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(56, 142, 60), 2));
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (isSelected) {
                setBackground(new Color(56, 142, 60));
            } else {
                setBackground(new Color(76, 175, 80));
            }
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private int row;
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton(); 
            button.setOpaque(true); 
            button.setText("Add to Cart");
            button.setFont(new Font("Arial", Font.BOLD, 13));
            button.setBackground(new Color(76, 175, 80));
            button.setForeground(Color.WHITE);
            button.setBorder(BorderFactory.createLineBorder(new Color(56, 142, 60), 2));
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.addActionListener(e -> {
                if(productsTable.isEditing()){
                    productsTable.getCellEditor().stopCellEditing();
                } 
                String productName = productsTable.getValueAt(row, 0).toString();
                double price = Double.parseDouble(productsTable.getValueAt(row, 1).toString());
                int quantity = Integer.parseInt(productsTable.getValueAt(row, 2).toString());
                try {
                    int stock = getStock(productName);
                    if(quantity > stock){
                        JOptionPane.showMessageDialog(null, "Quantity exceeds stock! Max available: " + stock, "Warning", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    updateStock(productName, quantity);
                    addToCart(productName, price, quantity);
                } catch (SQLException ex) { 
                    ex.printStackTrace();
                 }
            });
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) { 
            this.row = row; 
            button.setBackground(isSelected ? new Color(56, 142, 60) : new Color(76, 175, 80));
            return button;
        }
    }
    
    class CartButtonRenderer extends JPanel implements TableCellRenderer {
        JButton plusBtn = new JButton("+");
        JButton minusBtn = new JButton("-");
        JButton deleteBtn = new JButton("Delete");

        public CartButtonRenderer() { 
            setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(0, 2, 0, 2);
            gbc.fill = GridBagConstraints.BOTH;
            gbc.gridy = 0;

            Font buttonFont = new Font("Arial", Font.BOLD, 14);
            plusBtn.setFont(buttonFont);
            minusBtn.setFont(buttonFont);
            deleteBtn.setFont(buttonFont);
            
            plusBtn.setBackground(new Color(200, 255, 200));
            minusBtn.setBackground(new Color(255, 255, 150));
            deleteBtn.setBackground(new Color(255, 200, 200));

            plusBtn.setMargin(new Insets(2, 4, 2, 4));
            minusBtn.setMargin(new Insets(2, 4, 2, 4));
            deleteBtn.setMargin(new Insets(2, 4, 2, 4));

            gbc.gridx = 0;
            gbc.weightx = 0.5;
            add(plusBtn, gbc);
            
            gbc.gridx = 1;
            gbc.weightx = 0.5;
            add(minusBtn, gbc);
            
            gbc.gridx = 2;
            gbc.weightx = 1.0;
            add(deleteBtn, gbc);
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) { 
            Font tableFont = table.getFont();
            plusBtn.setFont(tableFont);
            minusBtn.setFont(tableFont);
            deleteBtn.setFont(tableFont);
            
            return this; 
        }
    }

    class CartButtonEditor extends DefaultCellEditor {
        JPanel panel = new JPanel();
        JButton plusBtn = new JButton("+");
        JButton minusBtn = new JButton("-");
        JButton deleteBtn = new JButton("Delete");
        private int row; 

        public CartButtonEditor(JCheckBox checkBox) { 
            super(checkBox); 
            panel.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(0, 2, 0, 2);
            gbc.fill = GridBagConstraints.BOTH;
            gbc.gridy = 0;

            Font buttonFont = new Font("Arial", Font.BOLD, 14);
            plusBtn.setFont(buttonFont);
            minusBtn.setFont(buttonFont);
            deleteBtn.setFont(buttonFont);

            plusBtn.setBackground(new Color(200, 255, 200));
            minusBtn.setBackground(new Color(255, 255, 150));
            deleteBtn.setBackground(new Color(255, 200, 200));

            plusBtn.setMargin(new Insets(2, 4, 2, 4));
            minusBtn.setMargin(new Insets(2, 4, 2, 4));
            deleteBtn.setMargin(new Insets(2, 4, 2, 4));

            gbc.gridx = 0;
            gbc.weightx = 0.5;
            panel.add(plusBtn, gbc);
            
            gbc.gridx = 1;
            gbc.weightx = 0.5;
            panel.add(minusBtn, gbc);
            
            gbc.gridx = 2;
            gbc.weightx = 1.0;
            panel.add(deleteBtn, gbc);

            plusBtn.addActionListener(e -> { 
                if (cartTable.isEditing()) cartTable.getCellEditor().stopCellEditing(); 
                DefaultTableModel model = (DefaultTableModel) cartTable.getModel(); 
                int qty = (int) model.getValueAt(row, 2); 
                String productName = model.getValueAt(row, 0).toString(); 
                try { 
                    int stock = getStock(productName); 
                    if (qty + 1 > stock) { 
                        JOptionPane.showMessageDialog(null, "Quantity exceeds stock! Max available: " + stock, "Warning", JOptionPane.WARNING_MESSAGE); 
                        return; 
                    } 
                    model.setValueAt(qty + 1, row, 2); 
                    updateStock(productName, 1); 
                    updateCheckoutTotal(); 
                } catch (SQLException ex) { ex.printStackTrace(); } 
            }); 

            minusBtn.addActionListener(e -> { 
                if (cartTable.isEditing()) cartTable.getCellEditor().stopCellEditing(); 
                DefaultTableModel model = (DefaultTableModel) cartTable.getModel(); 
                int qty = (int) model.getValueAt(row, 2); 
                String productName = model.getValueAt(row, 0).toString(); 
                if (qty > 1) { 
                    model.setValueAt(qty - 1, row, 2); 
                    returnStock(productName, 1); 
                    updateCheckoutTotal(); 
                } else if (qty == 1) {
                    returnStock(productName, 1); 
                    model.removeRow(row); 
                    updateCheckoutTotal(); 
                }
            }); 

            deleteBtn.addActionListener(e -> { 
                if (cartTable.isEditing()) cartTable.getCellEditor().stopCellEditing(); 
                DefaultTableModel model = (DefaultTableModel) cartTable.getModel(); 
                if (row >= 0 && row < model.getRowCount()) { 
                    String productName = model.getValueAt(row, 0).toString(); 
                    int quantity = (int) model.getValueAt(row, 2); 
                    returnStock(productName, quantity); 
                    model.removeRow(row); 
                    updateCheckoutTotal(); 
                } 
            }); 
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) { 
            this.row = row; 
            return panel; 
        }
    }
}