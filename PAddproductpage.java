import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;

public class PAddproductpage extends JFrame {
    JLabel titleLabel, nameLabel, priceLabel, stockLabel, barcodeLabel;
    JPanel formPanel, eastBorderPanel, westBorderPanel, bottomBorderPanel;
    JTextField nameField, priceField, stockField, barcodeField;
    JButton addButton, backButton;

    public PAddproductpage() {
        titleLabel = new JLabel("Add New Product", SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(70, 130, 180));
        titleLabel.setPreferredSize(new Dimension(800, 70));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        bottomBorderPanel = new JPanel();
        bottomBorderPanel.setOpaque(true);
        bottomBorderPanel.setBackground(new Color(70, 130, 180));
        bottomBorderPanel.setPreferredSize(new Dimension(800, 50));

        westBorderPanel = new JPanel();
        westBorderPanel.setOpaque(true);
        westBorderPanel.setBackground(new Color(70, 130, 180));
        westBorderPanel.setPreferredSize(new Dimension(100, 530));

        eastBorderPanel = new JPanel();
        eastBorderPanel.setOpaque(true);
        eastBorderPanel.setBackground(new Color(70, 130, 180));
        eastBorderPanel.setPreferredSize(new Dimension(100, 530));

        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(224, 238, 255));
        formPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        // Barcode field first and optimized for scanning
        barcodeLabel = new JLabel("Barcode:");
        barcodeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));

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

        nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        nameField = new JTextField();
        // Auto-move to next field when Enter is pressed
        nameField.addActionListener(e -> priceField.requestFocusInWindow());

        priceLabel = new JLabel("Price:");
        priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        priceField = new JTextField();
        // Auto-move to next field when Enter is pressed
        priceField.addActionListener(e -> stockField.requestFocusInWindow());

        stockLabel = new JLabel("Stock:");
        stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        
        stockField = new JTextField();
        // Auto-add product when Enter is pressed in stock field
        stockField.addActionListener(e -> insertProduct());

        addButton = new JButton("Add Product");
        addButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        addButton.setBackground(new Color(100, 149, 237));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> insertProduct());

        backButton = new JButton("Back");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        backButton.setBackground(new Color(220, 20, 60));
        backButton.setForeground(Color.WHITE);
        backButton.addActionListener(e -> {
            new Productpage();
            this.dispose();
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Barcode field first (top)
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(barcodeLabel, gbc);
        
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        formPanel.add(barcodeField, gbc);
        
        // Name field
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(nameLabel, gbc);
        
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);
        
        // Price field
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(priceLabel, gbc);
        
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        formPanel.add(priceField, gbc);
      
        // Stock field
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(stockLabel, gbc);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        formPanel.add(stockField, gbc);
        
        // Buttons
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(addButton, gbc);
        
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 1;
        formPanel.add(backButton, gbc);

        this.setLayout(new BorderLayout());
        this.add(titleLabel, BorderLayout.NORTH);
        this.add(formPanel, BorderLayout.CENTER);
        this.add(eastBorderPanel, BorderLayout.EAST);
        this.add(westBorderPanel, BorderLayout.WEST);
        this.add(bottomBorderPanel, BorderLayout.SOUTH);

        this.setTitle("Add Product Page");
        ImageIcon image = new ImageIcon("images/supermarketicon.png");
        this.setIconImage(image.getImage());
        WindowHelper.apply(this);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                scaleComponents();
            }
        });

        // Set focus to barcode field immediately for quick scanning
        SwingUtilities.invokeLater(() -> {
            barcodeField.requestFocusInWindow();
            barcodeField.selectAll();
        });
    }

    private void insertProduct() {
        String name = nameField.getText().trim();
        String price = priceField.getText().trim();
        String stock = stockField.getText().trim();
        String barcode = barcodeField.getText().trim();

        if (name.isEmpty() || price.isEmpty() || stock.isEmpty() || barcode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            // Set focus back to the first empty field
            if (barcode.isEmpty()) {
                barcodeField.requestFocusInWindow();
            } else if (name.isEmpty()) {
                nameField.requestFocusInWindow();
            } else if (price.isEmpty()) {
                priceField.requestFocusInWindow();
            } else if (stock.isEmpty()) {
                stockField.requestFocusInWindow();
            }
            return;
        }

        try {
            double priceVal = Double.parseDouble(price);
            int stockVal = Integer.parseInt(stock);

            // Validate positive values
            if (priceVal < 0) {
                JOptionPane.showMessageDialog(this, "Price must be a positive number.", "Error", JOptionPane.ERROR_MESSAGE);
                priceField.requestFocusInWindow();
                priceField.selectAll();
                return;
            }
            
            if (stockVal < 0) {
                JOptionPane.showMessageDialog(this, "Stock must be a positive number.", "Error", JOptionPane.ERROR_MESSAGE);
                stockField.requestFocusInWindow();
                stockField.selectAll();
                return;
            }

            Connection conn = DBconnection.getConnection();

            // Check if product name or barcode already exists
            PreparedStatement checkPst = conn.prepareStatement("SELECT * FROM product WHERE Name = ? OR barcode = ?");
            checkPst.setString(1, name);
            checkPst.setString(2, barcode);
            ResultSet rs = checkPst.executeQuery();

            if (rs.next()) {
                String existingName = rs.getString("Name");
                String existingBarcode = rs.getString("barcode");
                
                if (name.equals(existingName)) {
                    JOptionPane.showMessageDialog(this, "Product name already exists!", "Warning", JOptionPane.WARNING_MESSAGE);
                    nameField.requestFocusInWindow();
                    nameField.selectAll();
                } else if (barcode.equals(existingBarcode)) {
                    JOptionPane.showMessageDialog(this, "Barcode already exists!", "Warning", JOptionPane.WARNING_MESSAGE);
                    barcodeField.requestFocusInWindow();
                    barcodeField.selectAll();
                }
            } else {
                // Insert new product
                String sql = "INSERT INTO product (Name, Price, Stock, barcode) VALUES (?, ?, ?, ?)";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, name);
                pst.setDouble(2, priceVal);
                pst.setInt(3, stockVal);
                pst.setString(4, barcode);

                int rows = pst.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Product added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    // Clear all fields
                    nameField.setText("");
                    priceField.setText("");
                    stockField.setText("");
                    barcodeField.setText("");
                    // Set focus back to barcode field for next product
                    barcodeField.requestFocusInWindow();
                }

                pst.close();
            }

            rs.close();
            checkPst.close();
            conn.close();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price must be a decimal number and Stock must be a whole number.", "Error", JOptionPane.ERROR_MESSAGE);
            // Set focus to the problematic field
            try {
                Double.parseDouble(price);
                // If price is valid, then stock must be invalid
                stockField.requestFocusInWindow();
                stockField.selectAll();
            } catch (NumberFormatException e) {
                priceField.requestFocusInWindow();
                priceField.selectAll();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding product: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void scaleComponents() {
        int w = this.getWidth();
        int h = this.getHeight();

        int sideWidth = Math.max(20, w / 10); 
        int bottomHeight = Math.max(20, h / 10);
        int topHeight = Math.max(30, h / 8);

        westBorderPanel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        eastBorderPanel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        bottomBorderPanel.setPreferredSize(new Dimension(w, bottomHeight));
        titleLabel.setPreferredSize(new Dimension(w, topHeight));

        int buttonFontSize = Math.max(10, (h - topHeight - bottomHeight) / 25);
        Font buttonFont = new Font("Segoe UI", Font.PLAIN, buttonFontSize);
        addButton.setFont(buttonFont);
        backButton.setFont(buttonFont);

        for (Component c : formPanel.getComponents()) {
            if (c instanceof JLabel) {
                int labelFontSize = Math.max(10, (h - topHeight - bottomHeight) / 28);
                c.setFont(new Font("Segoe UI", Font.PLAIN, labelFontSize));
            } 
            else if (c instanceof JTextField) {
                int fieldHeight = Math.max(20, (h - topHeight - bottomHeight) / 12);
                c.setPreferredSize(new Dimension(Math.max(80, w / 5), fieldHeight));
                c.setFont(new Font("Segoe UI", Font.PLAIN, buttonFontSize));
            }
        }

        int titleFontSize = Math.max(14, topHeight / 3);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, titleFontSize));

        formPanel.revalidate();
        this.revalidate(); 
        this.repaint();
    }
}
