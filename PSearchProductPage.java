import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PSearchProductPage extends JFrame {
    JLabel titleLabel, searchLabel;
    JPanel formPanel, eastBorderPanel, westBorderPanel, bottomBorderPanel, topPanel;
    JTextField searchField;
    JButton searchButton, backButton, clearButton;
    JTable resultTable;
    JScrollPane tableScroll;
    JComboBox<String> searchTypeCombo;

    public PSearchProductPage() {
        titleLabel = new JLabel("Search Product", SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(52, 152, 219));
        titleLabel.setPreferredSize(new Dimension(800, 70));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        bottomBorderPanel = new JPanel();
        bottomBorderPanel.setOpaque(true);
        bottomBorderPanel.setBackground(new Color(52, 152, 219));
        bottomBorderPanel.setPreferredSize(new Dimension(800, 50));

        westBorderPanel = new JPanel();
        westBorderPanel.setOpaque(true);
        westBorderPanel.setBackground(new Color(52, 152, 219));
        westBorderPanel.setPreferredSize(new Dimension(100, 530));

        eastBorderPanel = new JPanel();
        eastBorderPanel.setOpaque(true);
        eastBorderPanel.setBackground(new Color(52, 152, 219));
        eastBorderPanel.setPreferredSize(new Dimension(100, 530));

        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(189, 214, 238));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        
        searchField = new JTextField();
        // Optimize for barcode scanner - select all text when focused for quick scanning
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                SwingUtilities.invokeLater(() -> {
                    searchField.selectAll();
                });
            }
        });

        // Search type selector
        String[] searchTypes = {"Name", "Barcode", "Both"};
        searchTypeCombo = new JComboBox<>(searchTypes);
        searchTypeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        searchTypeCombo.setSelectedItem("Both"); // Default to search both

        searchButton = new JButton("Search");
        searchButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        searchButton.setBackground(new Color(41, 128, 185));
        searchButton.setForeground(Color.WHITE);
        searchButton.addActionListener(e -> searchProduct());
       
        searchField.addActionListener(e -> searchProduct());
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { 
                // Only auto-search for barcode if it's likely a barcode scan (longer input or contains digits)
                String text = searchField.getText();
                if (text.length() >= 8 || containsDigits(text)) {
                    searchProduct();
                }
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { searchProduct(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { searchProduct(); }
        });

        backButton = new JButton("Back");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        backButton.setBackground(new Color(220, 20, 60));
        backButton.setForeground(Color.WHITE);
        backButton.addActionListener(e -> {
            new Productpage();
            this.dispose();
        });

        clearButton = new JButton("Clear");
        clearButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        clearButton.setBackground(new Color(149, 165, 166));
        clearButton.setForeground(Color.WHITE);
        clearButton.addActionListener(e -> {
            searchField.setText("");
            searchField.requestFocus();
        });

        // Updated table model to include Barcode
        resultTable = new JTable();
        resultTable.setModel(new DefaultTableModel(new Object[]{"Name", "Price", "Stock", "Barcode"}, 0));
        tableScroll = new JScrollPane(resultTable);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(searchLabel, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(searchField, gbc);

        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(searchTypeCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(searchButton, gbc);

        gbc.gridx = 1;
        formPanel.add(clearButton, gbc);

        gbc.gridx = 2;
        formPanel.add(backButton, gbc);

        topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(tableScroll, BorderLayout.CENTER);

        this.setLayout(new BorderLayout());
        this.add(titleLabel, BorderLayout.NORTH);
        this.add(topPanel, BorderLayout.CENTER);
        this.add(eastBorderPanel, BorderLayout.EAST);
        this.add(westBorderPanel, BorderLayout.WEST);
        this.add(bottomBorderPanel, BorderLayout.SOUTH);

    this.setTitle("View Stock / Search Product Page");
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());
        WindowHelper.apply(this);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        // Set focus to search field for immediate barcode scanning
        searchField.requestFocusInWindow();

        // Load all products when the page is first opened
        searchProduct();

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                scaleComponents();
            }
        });
    }

    private void searchProduct() {
        String searchTerm = searchField.getText().trim();
        String searchType = (String) searchTypeCombo.getSelectedItem();

        DefaultTableModel model = (DefaultTableModel) resultTable.getModel();
        model.setRowCount(0);

        try {
            Connection conn = DBconnection.getConnection();
            PreparedStatement pst;
            ResultSet rs;

            if (searchTerm.isEmpty()) {
                // Show all products if no search term
                pst = conn.prepareStatement("SELECT * FROM product");
                rs = pst.executeQuery();
            } else {
                // Search based on selected type
                switch (searchType) {
                    case "Name":
                        pst = conn.prepareStatement("SELECT * FROM product WHERE Name LIKE ?");
                        pst.setString(1, "%" + searchTerm + "%");
                        break;
                    case "Barcode":
                        pst = conn.prepareStatement("SELECT * FROM product WHERE barcode = ?");
                        pst.setString(1, searchTerm);
                        break;
                    case "Both":
                    default:
                        pst = conn.prepareStatement("SELECT * FROM product WHERE Name LIKE ? OR barcode = ?");
                        pst.setString(1, "%" + searchTerm + "%");
                        pst.setString(2, searchTerm);
                        break;
                }
                rs = pst.executeQuery();
            }

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("Name"),
                    rs.getDouble("Price"),
                    rs.getInt("Stock"),
                    rs.getString("barcode")
                });
            }

            // Auto-select and show message if exactly one result found (common with barcode scans)
            if (model.getRowCount() == 1 && !searchTerm.isEmpty()) {
                resultTable.setRowSelectionInterval(0, 0);
                resultTable.scrollRectToVisible(resultTable.getCellRect(0, 0, true));
                
                // Show success message for barcode exact match
                if ("Barcode".equals(searchType) || ("Both".equals(searchType) && isLikelyBarcode(searchTerm))) {
                    JOptionPane.showMessageDialog(this, 
                        "Product found: " + resultTable.getValueAt(0, 0), 
                        "Barcode Scan Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }

            rs.close();
            pst.close();
            conn.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error searching product.", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    // Helper method to check if string contains digits
    private boolean containsDigits(String text) {
        return text.matches(".*\\d.*");
    }

    // Helper method to determine if search term is likely a barcode
    private boolean isLikelyBarcode(String text) {
        // Barcodes are typically numeric and of certain lengths
        return text.matches("\\d+") && text.length() >= 8;
    }

    // Method to simulate barcode scan (can be called externally if needed)
    public void simulateBarcodeScan(String barcode) {
        searchTypeCombo.setSelectedItem("Barcode");
        searchField.setText(barcode);
        searchProduct();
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
        searchButton.setFont(buttonFont);
        backButton.setFont(buttonFont);
        clearButton.setFont(buttonFont);

        for (Component c : formPanel.getComponents()) {
            if (c instanceof JLabel) {
                int labelFontSize = Math.max(10, (h - topHeight - bottomHeight) / 28);
                c.setFont(new Font("Segoe UI", Font.PLAIN, labelFontSize));
            } else if (c instanceof JTextField) {
                int fieldHeight = Math.max(20, (h - topHeight - bottomHeight) / 12);
                c.setPreferredSize(new Dimension(Math.max(80, w / 5), fieldHeight));
                c.setFont(new Font("Segoe UI", Font.PLAIN, buttonFontSize));
            } else if (c instanceof JComboBox) {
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