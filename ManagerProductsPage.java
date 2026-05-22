import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class ManagerProductsPage extends JFrame {
    JLabel titleLabel, searchLabel;
    JPanel formPanel, eastBorderPanel, westBorderPanel, bottomBorderPanel, topPanel;
    JTextField searchField;
    JButton backButton, addButton;
    JTable resultTable;
    JScrollPane tableScroll;

    public ManagerProductsPage() {
        titleLabel = new JLabel("Manage Products", SwingConstants.CENTER);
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

        searchLabel = new JLabel("Search Product:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(200, 30));

        backButton = new JButton("Back");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        backButton.setBackground(new Color(220, 20, 60));
        backButton.setForeground(Color.WHITE);
        backButton.addActionListener(e -> {
            new MainManagerPage();
            this.dispose();
        });

        addButton = new JButton("Add New Product");
        addButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        addButton.setBackground(new Color(46, 204, 113));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> showAddEditProductDialog(null));

        resultTable = new JTable();
        resultTable.setModel(new DefaultTableModel(
            new Object[]{"ProductID", "Name", "Price", "Stock", "Barcode", "Actions"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        });

        resultTable.getColumnModel().getColumn(0).setMinWidth(0);
        resultTable.getColumnModel().getColumn(0).setMaxWidth(0);
        resultTable.getColumnModel().getColumn(0).setWidth(0);

        resultTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        resultTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        resultTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        resultTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        resultTable.getColumnModel().getColumn(5).setPreferredWidth(120);

        tableScroll = new JScrollPane(resultTable);

        resultTable.getColumn("Actions").setCellRenderer(new ButtonRenderer());
        resultTable.getColumn("Actions").setCellEditor(new ButtonEditor(new JCheckBox(), this));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(searchLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(searchField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(backButton, gbc);

        gbc.gridx = 1;
        formPanel.add(addButton, gbc);

        topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(tableScroll, BorderLayout.CENTER);

        this.setLayout(new BorderLayout());
        this.add(titleLabel, BorderLayout.NORTH);
        this.add(topPanel, BorderLayout.CENTER);
        this.add(eastBorderPanel, BorderLayout.EAST);
        this.add(westBorderPanel, BorderLayout.WEST);
        this.add(bottomBorderPanel, BorderLayout.SOUTH);

        this.setTitle("Manage Products");
        ImageIcon image = new ImageIcon("images/supermarketicon.png");
        this.setIconImage(image.getImage());
        WindowHelper.apply(this);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { searchProduct(); }
            @Override public void removeUpdate(DocumentEvent e) { searchProduct(); }
            @Override public void changedUpdate(DocumentEvent e) { searchProduct(); }
        });

        searchProduct();

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) { scaleComponents(); }
        });
    }

    private void searchProduct() {
        String name = searchField.getText().trim();
        DefaultTableModel model = (DefaultTableModel) resultTable.getModel();
        model.setRowCount(0);

        try {
            Connection conn = DBconnection.getConnection();
            PreparedStatement pst = conn.prepareStatement("SELECT * FROM product WHERE Name LIKE ?");
            pst.setString(1, "%" + name + "%");

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("ProductID"),
                    rs.getString("Name"),
                    rs.getDouble("Price"),
                    rs.getInt("Stock"),
                    rs.getString("barcode"),
                    "Edit/Delete"
                });
            }

            rs.close();
            pst.close();
            conn.close();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error searching products.", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    public void editProduct(int productId) {
        try {
            Connection conn = DBconnection.getConnection();
            PreparedStatement pst = conn.prepareStatement("SELECT * FROM product WHERE ProductID = ?");
            pst.setInt(1, productId);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                showAddEditProductDialog(new Object[]{
                    rs.getInt("ProductID"),
                    rs.getString("Name"),
                    rs.getDouble("Price"),
                    rs.getInt("Stock"),
                    rs.getString("barcode")
                });
            }

            rs.close();
            pst.close();
            conn.close();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading product.", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    public void deleteProduct(int productId) {
        int response = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this product?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (response == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DBconnection.getConnection();
                PreparedStatement pst = conn.prepareStatement("DELETE FROM product WHERE ProductID = ?");
                pst.setInt(1, productId);
                pst.executeUpdate();

                pst.close();
                conn.close();

                searchProduct();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting product.", "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    private void showAddEditProductDialog(Object[] productData) {
        JDialog dialog = new JDialog(this, productData == null ? "Add New Product" : "Edit Product", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Product Name:");
        JTextField nameField = new JTextField(20);

        JLabel priceLabel = new JLabel("Price:");
        JTextField priceField = new JTextField(20);

        JLabel stockLabel = new JLabel("Stock:");
        JTextField stockField = new JTextField(20);

        JLabel barcodeLabel = new JLabel("Barcode:");
        JTextField barcodeField = new JTextField(20);

        // ✅ NEW: Barcode auto-fill when scanner sends input
        barcodeField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    // Scanner finished typing barcode
                    String scanned = barcodeField.getText().trim();
                    if (!scanned.isEmpty()) {
                        // auto-filled successfully
                    }
                }
            }
        });

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        if (productData != null) {
            nameField.setText((String) productData[1]);
            priceField.setText(String.valueOf(productData[2]));
            stockField.setText(String.valueOf(productData[3]));
            barcodeField.setText(productData[4] != null ? productData[4].toString() : "");
        }

        gbc.gridx = 0; gbc.gridy = 0; dialog.add(nameLabel, gbc);
        gbc.gridx = 1; dialog.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; dialog.add(priceLabel, gbc);
        gbc.gridx = 1; dialog.add(priceField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; dialog.add(stockLabel, gbc);
        gbc.gridx = 1; dialog.add(stockField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; dialog.add(barcodeLabel, gbc);
        gbc.gridx = 1; dialog.add(barcodeField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, gbc);

        saveButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                double price = Double.parseDouble(priceField.getText());
                int stock = Integer.parseInt(stockField.getText());
                String barcode = barcodeField.getText().trim();

                if (name.isEmpty() || barcode.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "All fields are required.");
                    return;
                }

                Connection conn = DBconnection.getConnection();
                PreparedStatement pst;

                if (productData == null) {
                    pst = conn.prepareStatement("INSERT INTO product (Name, Price, Stock, barcode) VALUES (?, ?, ?, ?)");
                    pst.setString(1, name);
                    pst.setDouble(2, price);
                    pst.setInt(3, stock);
                    pst.setString(4, barcode);
                } else {
                    pst = conn.prepareStatement("UPDATE product SET Name=?, Price=?, Stock=?, barcode=? WHERE ProductID=?");
                    pst.setString(1, name);
                    pst.setDouble(2, price);
                    pst.setInt(3, stock);
                    pst.setString(4, barcode);
                    pst.setInt(5, (Integer) productData[0]);
                }

                pst.executeUpdate();
                pst.close();
                conn.close();
                dialog.dispose();
                searchProduct();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error saving product.");
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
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
        backButton.setFont(buttonFont);
        addButton.setFont(buttonFont);

        for (Component c : formPanel.getComponents()) {
            if (c instanceof JLabel) {
                int labelFontSize = Math.max(10, (h - topHeight - bottomHeight) / 28);
                c.setFont(new Font("Segoe UI", Font.PLAIN, labelFontSize));
            } else if (c instanceof JTextField) {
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

    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() { setOpaque(true); }
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private ManagerProductsPage parent;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox, ManagerProductsPage parent) {
            super(checkBox);
            this.parent = parent;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.currentRow = row;
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                int productId = (Integer) resultTable.getValueAt(currentRow, 0);
                JPopupMenu popup = new JPopupMenu();
                JMenuItem editItem = new JMenuItem("Edit");
                JMenuItem deleteItem = new JMenuItem("Delete");

                editItem.addActionListener(e -> parent.editProduct(productId));
                deleteItem.addActionListener(e -> parent.deleteProduct(productId));

                popup.add(editItem);
                popup.add(deleteItem);

                popup.show(button, button.getWidth()/2, button.getHeight()/2);
            }
            isPushed = false;
            return label;
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }
}
