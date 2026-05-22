import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;

public class PEditProductPage extends JFrame {
    JLabel titleLabel, nameLabel, priceLabel, stockLabel, barcodeLabel;
    JPanel formPanel, eastBorderPanel, westBorderPanel, bottomBorderPanel;
    JTextField nameField, priceField, stockField, barcodeField;
    JButton updateButton, backButton;

    public PEditProductPage() {
        titleLabel = new JLabel("Edit Product", SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(255, 191, 0)); // Amber
        titleLabel.setPreferredSize(new Dimension(800, 70));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        bottomBorderPanel = new JPanel();
        bottomBorderPanel.setOpaque(true);
        bottomBorderPanel.setBackground(new Color(255, 191, 0)); // Amber
        bottomBorderPanel.setPreferredSize(new Dimension(800, 50));

        westBorderPanel = new JPanel();
        westBorderPanel.setOpaque(true);
        westBorderPanel.setBackground(new Color(255, 191, 0));
        westBorderPanel.setPreferredSize(new Dimension(100, 530));

        eastBorderPanel = new JPanel();
        eastBorderPanel.setOpaque(true);
        eastBorderPanel.setBackground(new Color(255, 191, 0));
        eastBorderPanel.setPreferredSize(new Dimension(100, 530));

        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(255, 245, 204)); // Light amber background
        formPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        nameField = new JTextField();

        priceLabel = new JLabel("Price:");
        priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        priceField = new JTextField();

        stockLabel = new JLabel("Stock:");
        stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        stockField = new JTextField();
        
        barcodeLabel = new JLabel("Barcode:");
        barcodeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        barcodeField = new JTextField();

        updateButton = new JButton("Update Product");
        updateButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        updateButton.setBackground(new Color(255, 165, 0)); // Darker amber
        updateButton.setForeground(Color.WHITE);
        updateButton.addActionListener(e -> updateProduct());
        stockField.addActionListener(e -> updateProduct());

        backButton = new JButton("Back");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        backButton.setBackground(new Color(220, 20, 60)); // Keep red for back
        backButton.setForeground(Color.WHITE);
        backButton.addActionListener(e -> {
            new Productpage();
            this.dispose();
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(nameLabel, gbc);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(priceLabel, gbc);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        formPanel.add(priceField, gbc);

        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(stockLabel, gbc);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        formPanel.add(stockField, gbc);
        
        // Add barcode field
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(barcodeLabel, gbc);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        formPanel.add(barcodeField, gbc);

        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(updateButton, gbc);

        gbc.gridx = 1;
        formPanel.add(backButton, gbc);

        this.setLayout(new BorderLayout());
        this.add(titleLabel, BorderLayout.NORTH);
        this.add(formPanel, BorderLayout.CENTER);
        this.add(eastBorderPanel, BorderLayout.EAST);
        this.add(westBorderPanel, BorderLayout.WEST);
        this.add(bottomBorderPanel, BorderLayout.SOUTH);

    this.setTitle("Edit Product Page");
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());
       // this.setSize(800, 600);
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
    }

    private void updateProduct() {
        String name = nameField.getText().trim();
        String price = priceField.getText().trim();
        String stock = stockField.getText().trim();
        String barcode = barcodeField.getText().trim();

        if (name.isEmpty() || price.isEmpty() || stock.isEmpty() || barcode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double priceVal = Double.parseDouble(price);
            int stockVal = Integer.parseInt(stock);

            Connection conn = DBconnection.getConnection();

            // Check if product exists
            PreparedStatement checkPst = conn.prepareStatement("SELECT * FROM product WHERE Name = ?");
            checkPst.setString(1, name);
            ResultSet rs = checkPst.executeQuery();

            if (!rs.next()) { // Product does not exist
                JOptionPane.showMessageDialog(this, "Product not found!", "Warning", JOptionPane.WARNING_MESSAGE);
            } else {
                // Check if barcode already exists for another product
                PreparedStatement barcodeCheckPst = conn.prepareStatement("SELECT * FROM product WHERE barcode = ? AND Name != ?");
                barcodeCheckPst.setString(1, barcode);
                barcodeCheckPst.setString(2, name);
                ResultSet barcodeRs = barcodeCheckPst.executeQuery();
                
                if (barcodeRs.next()) {
                    JOptionPane.showMessageDialog(this, "Barcode already exists for another product!", "Warning", JOptionPane.WARNING_MESSAGE);
                    barcodeRs.close();
                    barcodeCheckPst.close();
                } else {
                    barcodeRs.close();
                    barcodeCheckPst.close();
                    
                    // Update product including barcode
                    String sql = "UPDATE product SET Price = ?, Stock = ?, barcode = ? WHERE Name = ?";
                    PreparedStatement pst = conn.prepareStatement(sql);
                    pst.setDouble(1, priceVal);
                    pst.setInt(2, stockVal);
                    pst.setString(3, barcode);
                    pst.setString(4, name);

                    int rows = pst.executeUpdate();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(this, "Product updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        nameField.setText("");
                        priceField.setText("");
                        stockField.setText("");
                        barcodeField.setText("");
                    }
                    pst.close();
                }
            }

            rs.close();
            checkPst.close();
            conn.close();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price and Stock must be numbers.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating product.", "Error", JOptionPane.ERROR_MESSAGE);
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
        updateButton.setFont(buttonFont);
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