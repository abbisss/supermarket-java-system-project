import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.PrintWriter;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.table.*;

public class ManagerReceiptsPage extends JFrame {

    JTable receiptsTable, itemsTable;
    DefaultTableModel receiptsModel, itemsModel;
    JScrollPane receiptsScrollPane, itemsScrollPane;
    JLabel receiptsLabel, itemsLabel, searchLabel;
    JTextField searchField;
    JButton backButton, printButton, editReceiptButton, deleteReceiptButton, editItemButton, deleteItemButton;
    JPanel mainPanel, leftPanel, rightPanel, buttonPanel;

    public ManagerReceiptsPage() throws SQLException {
    this.setTitle("Manager Receipts Page");
    this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());

        // Main panel with orange background
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(255, 165, 0));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Left panel for receipts
        leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(new Color(255, 180, 60));
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 120, 0), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Right panel for receipt items
        rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(new Color(255, 180, 60));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 120, 0), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // --- Components ---
        receiptsLabel = new JLabel("Receipts");
        receiptsLabel.setFont(new Font("Arial", Font.BOLD, 24));
        receiptsLabel.setForeground(Color.WHITE);

        itemsLabel = new JLabel("Receipt Items");
        itemsLabel.setFont(new Font("Arial", Font.BOLD, 24));
        itemsLabel.setForeground(Color.WHITE);

        searchLabel = new JLabel("Search by Customer Name:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 16));
        searchLabel.setForeground(Color.WHITE);

        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 16));
        searchField.setBackground(Color.WHITE);
        searchField.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e){ loadReceipts(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e){ loadReceipts(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e){ loadReceipts(); }
        });

        backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 16));
        backButton.setBackground(new Color(220, 220, 220));
        backButton.addActionListener(e -> {
            new MainManagerPage();
            this.dispose();
        });

        printButton = new JButton("Print Receipt");
        printButton.setFont(new Font("Arial", Font.BOLD, 16));
        printButton.setBackground(new Color(100, 150, 250));
        printButton.setForeground(Color.WHITE);
        printButton.addActionListener(e -> printReceipt());

        // Manager-specific buttons
        editReceiptButton = new JButton("Edit Receipt");
        editReceiptButton.setFont(new Font("Arial", Font.BOLD, 16));
        editReceiptButton.setBackground(new Color(50, 200, 100));
        editReceiptButton.setForeground(Color.WHITE);
        editReceiptButton.addActionListener(e -> editReceipt());

        deleteReceiptButton = new JButton("Delete Receipt");
        deleteReceiptButton.setFont(new Font("Arial", Font.BOLD, 16));
        deleteReceiptButton.setBackground(new Color(200, 50, 50));
        deleteReceiptButton.setForeground(Color.WHITE);
        deleteReceiptButton.addActionListener(e -> deleteReceipt());

        editItemButton = new JButton("Edit Item");
        editItemButton.setFont(new Font("Arial", Font.BOLD, 16));
        editItemButton.setBackground(new Color(50, 200, 100));
        editItemButton.setForeground(Color.WHITE);
        editItemButton.addActionListener(e -> editItem());

        deleteItemButton = new JButton("Delete Item");
        deleteItemButton.setFont(new Font("Arial", Font.BOLD, 16));
        deleteItemButton.setBackground(new Color(200, 50, 50));
        deleteItemButton.setForeground(Color.WHITE);
        deleteItemButton.addActionListener(e -> deleteItem());

        // Top panel for search and buttons - BoxLayout for responsiveness
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.X_AXIS));
        topPanel.setBackground(new Color(255, 165, 0));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchPanel.setBackground(new Color(255, 165, 0));
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);

        JPanel topButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        topButtonPanel.setBackground(new Color(255, 165, 0));
        topButtonPanel.add(backButton);
        topButtonPanel.add(printButton);
        topButtonPanel.add(editReceiptButton);
        topButtonPanel.add(deleteReceiptButton);

        topPanel.add(searchPanel);
        topPanel.add(Box.createHorizontalGlue());
        topPanel.add(topButtonPanel);

        // Button panel for item operations
        buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(new Color(255, 180, 60));
        buttonPanel.add(editItemButton);
        buttonPanel.add(deleteItemButton);

        // Tables
        String[] receiptsCols = {"Receipt ID", "Customer Name", "Total($)", "Payment Method", "Date"};
        receiptsModel = new DefaultTableModel(receiptsCols, 0){
            public boolean isCellEditable(int row,int col){ return false; }
            public Class<?> getColumnClass(int column) {
                switch (column) {
                    case 0: return Integer.class;
                    case 2: return Double.class;
                    case 4: return Timestamp.class;
                    default: return String.class;
                }
            }
        };
        receiptsTable = new JTable(receiptsModel);
        receiptsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        receiptsTable.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()) loadReceiptItems();
        });
        receiptsTable.setFont(new Font("Arial", Font.PLAIN, 14));
        receiptsTable.setRowHeight(30);
        receiptsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        receiptsTable.getTableHeader().setBackground(new Color(255, 140, 0));
        receiptsTable.getTableHeader().setForeground(Color.WHITE);
        receiptsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Set column widths
        TableColumnModel receiptsColumnModel = receiptsTable.getColumnModel();
        receiptsColumnModel.getColumn(0).setPreferredWidth(80);
        receiptsColumnModel.getColumn(1).setPreferredWidth(150);
        receiptsColumnModel.getColumn(2).setPreferredWidth(80);
        receiptsColumnModel.getColumn(3).setPreferredWidth(150);
        receiptsColumnModel.getColumn(4).setPreferredWidth(150);

        // Date column renderer
        receiptsColumnModel.getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                if (value instanceof Timestamp) {
                    value = format.format((Timestamp) value);
                }
                return super.getTableCellRendererComponent(table, value, isSelected,
                        hasFocus, row, column);
            }
        });

        receiptsScrollPane = new JScrollPane(receiptsTable);

        // Updated items columns to include Barcode
        String[] itemsCols = {"Product Name", "Price($)", "Quantity", "Barcode"};
        itemsModel = new DefaultTableModel(itemsCols,0){
            public boolean isCellEditable(int row,int col){ return false; }
        };
        itemsTable = new JTable(itemsModel);
        itemsTable.setFont(new Font("Arial", Font.PLAIN, 14));
        itemsTable.setRowHeight(30);
        itemsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        itemsTable.getTableHeader().setBackground(new Color(255, 140, 0));
        itemsTable.getTableHeader().setForeground(Color.WHITE);
        itemsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Set column widths for items table
        TableColumnModel itemsColumnModel = itemsTable.getColumnModel();
        itemsColumnModel.getColumn(0).setPreferredWidth(200);
        itemsColumnModel.getColumn(1).setPreferredWidth(80);
        itemsColumnModel.getColumn(2).setPreferredWidth(80);
        itemsColumnModel.getColumn(3).setPreferredWidth(120); // Barcode column

        itemsScrollPane = new JScrollPane(itemsTable);

        // Add to panels
        leftPanel.add(receiptsLabel, BorderLayout.NORTH);
        leftPanel.add(receiptsScrollPane, BorderLayout.CENTER);

        rightPanel.add(itemsLabel, BorderLayout.NORTH);
        rightPanel.add(itemsScrollPane, BorderLayout.CENTER);
        rightPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Split pane (left/right) for better resizing control
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setResizeWeight(0.6);
        splitPane.setContinuousLayout(true);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        // Responsive scaling on frame resize
        this.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                scaleComponents();
            }
        });

        this.add(mainPanel);
        this.setSize(1100, 700);
        this.setLocationRelativeTo(null);
        WindowHelper.apply(this);
        loadReceipts();
        scaleComponents();
        this.setVisible(true);
    }

    private void scaleComponents(){
        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        // Proportional sizes
        int titleFontSize = Math.max(16, frameWidth / 60);
        int labelFontSize = Math.max(12, frameWidth / 80);
        int fieldFontSize = Math.max(12, frameWidth / 85);
        int buttonFontSize = Math.max(14, frameWidth / 75);

        // Update fonts
        receiptsLabel.setFont(new Font("Arial", Font.BOLD, titleFontSize));
        itemsLabel.setFont(new Font("Arial", Font.BOLD, titleFontSize));
        searchLabel.setFont(new Font("Arial", Font.BOLD, labelFontSize));
        searchField.setFont(new Font("Arial", Font.PLAIN, fieldFontSize));

        JButton[] buttons = {backButton, printButton, editReceiptButton, deleteReceiptButton, editItemButton, deleteItemButton};
        for(JButton btn : buttons){
            btn.setFont(new Font("Arial", Font.BOLD, buttonFontSize));
        }

        // Tables
        receiptsTable.setFont(new Font("Arial", Font.PLAIN, fieldFontSize));
        receiptsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, Math.max(fieldFontSize-1, 12)));
        receiptsTable.setRowHeight(Math.max(26, frameHeight / 25));

        itemsTable.setFont(new Font("Arial", Font.PLAIN, fieldFontSize));
        itemsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, Math.max(fieldFontSize-1, 12)));
        itemsTable.setRowHeight(Math.max(26, frameHeight / 25));

        // Buttons preferred size so text never clips
        int buttonWidth = Math.max(140, frameWidth / 9);
        int deleteButtonWidth = Math.max(170, frameWidth / 8); // "Delete Receipt" is longer
        int buttonHeight = Math.max(36, frameHeight / 18);

        backButton.setPreferredSize(new Dimension(buttonWidth, buttonHeight));
        printButton.setPreferredSize(new Dimension(buttonWidth, buttonHeight));
        editReceiptButton.setPreferredSize(new Dimension(buttonWidth, buttonHeight));
        deleteReceiptButton.setPreferredSize(new Dimension(deleteButtonWidth, buttonHeight));
        editItemButton.setPreferredSize(new Dimension(buttonWidth, buttonHeight));
        deleteItemButton.setPreferredSize(new Dimension(buttonWidth, buttonHeight));

        // Search field grows with width, capped by layout
        searchField.setPreferredSize(new Dimension(
            Math.max(220, frameWidth / 4),
            Math.max(30, frameHeight / 25)
        ));

        // Revalidate UI
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void loadReceipts(){
        receiptsModel.setRowCount(0);
        String searchText = searchField.getText().trim();
        String sql = "SELECT * FROM receipt";
        if(!searchText.isEmpty()) sql += " WHERE customerName LIKE ?";
        sql += " ORDER BY receiptDate DESC";  // newest first

        try(Connection conn = DBconnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql)){
            if(!searchText.isEmpty()) pst.setString(1, "%"+searchText+"%");
            ResultSet rs = pst.executeQuery();
            while(rs.next()){
                receiptsModel.addRow(new Object[]{
                        rs.getInt("receiptID"),
                        rs.getString("customerName"),
                        rs.getDouble("totalAmount"),
                        rs.getString("paymentMethod"),
                        rs.getTimestamp("receiptDate")
                });
            }
        }catch(Exception ex){ ex.printStackTrace(); }
    }

    private void loadReceiptItems(){
        itemsModel.setRowCount(0);
        int selectedRow = receiptsTable.getSelectedRow();
        if(selectedRow<0) return;
        int receiptID = (int) receiptsModel.getValueAt(selectedRow,0);
        
        // Updated SQL to include barcode by joining with product table
        String sql = "SELECT ri.productName, ri.price, ri.quantity, p.barcode " +
                     "FROM receipt_items ri " +
                     "LEFT JOIN product p ON ri.productName = p.name " +
                     "WHERE ri.receiptID=?";
        
        try(Connection conn = DBconnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql)){
            pst.setInt(1, receiptID);
            ResultSet rs = pst.executeQuery();
            while(rs.next()){
                itemsModel.addRow(new Object[]{
                        rs.getString("productName"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"),
                        rs.getString("barcode") != null ? rs.getString("barcode") : "N/A"
                });
            }
        }catch(Exception ex){ ex.printStackTrace(); }
    }

    private void printReceipt(){
        int selectedRow = receiptsTable.getSelectedRow();
        if(selectedRow<0){
            JOptionPane.showMessageDialog(this,"Select a receipt first.","Warning",JOptionPane.WARNING_MESSAGE);
            return;
        }
        int receiptID = (int) receiptsModel.getValueAt(selectedRow,0);
        String customerName = receiptsModel.getValueAt(selectedRow,1).toString();
        double total = (double) receiptsModel.getValueAt(selectedRow,2);
        String payment = receiptsModel.getValueAt(selectedRow,3).toString();
        String date = receiptsModel.getValueAt(selectedRow,4).toString();

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("receipt_"+receiptID+".txt"));
        if(fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        File file = fc.getSelectedFile();

        try(PrintWriter pw = new PrintWriter(file)){
            // Updated header to include barcode
            pw.println("================ RECEIPT ================");
            pw.println("Receipt ID:    " + receiptID);
            pw.println("Customer:      " + customerName);
            pw.println("Payment Method:" + payment);
            pw.println("Date:          " + date);
            pw.println("-----------------------------------------");
            pw.println("ITEMS:");
            pw.println("Product Name           Price    Qty  Barcode");
            pw.println("-----------------------------------------");

            // Updated SQL to include barcode
            String sql = "SELECT ri.productName, ri.price, ri.quantity, p.barcode " +
                         "FROM receipt_items ri " +
                         "LEFT JOIN product p ON ri.productName = p.name " +
                         "WHERE ri.receiptID=?";
            
            try(Connection conn = DBconnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)){
                pst.setInt(1,receiptID);
                ResultSet rs = pst.executeQuery();
                while(rs.next()){
                    String productName = rs.getString("productName");
                    double price = rs.getDouble("price");
                    int quantity = rs.getInt("quantity");
                    String barcode = rs.getString("barcode");

                    // Updated formatting to include barcode
                    String formattedLine = String.format("%-20s %8.2f %6d %-15s",
                        productName.length() > 20 ? productName.substring(0, 17) + "..." : productName,
                        price,
                        quantity,
                        barcode != null && barcode.length() > 15 ? barcode.substring(0, 12) + "..." : 
                        (barcode != null ? barcode : "N/A"));
                    pw.println(formattedLine);
                }
            }
            pw.println("-----------------------------------------");
            pw.println(String.format("TOTAL: $%.2f", total));
            pw.println("=========================================");

            JOptionPane.showMessageDialog(this,"Receipt saved to "+file.getAbsolutePath(),"Success",JOptionPane.INFORMATION_MESSAGE);
        }catch(Exception ex){ ex.printStackTrace(); }
    }

    private void editReceipt() {
        int selectedRow = receiptsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a receipt first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int receiptID = (int) receiptsModel.getValueAt(selectedRow, 0);
        String currentCustomerName = receiptsModel.getValueAt(selectedRow, 1).toString();
        double currentTotal = (double) receiptsModel.getValueAt(selectedRow, 2);
        String currentPaymentMethod = receiptsModel.getValueAt(selectedRow, 3).toString();

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.add(new JLabel("Customer Name:"));
        JTextField customerField = new JTextField(currentCustomerName);
        panel.add(customerField);

        panel.add(new JLabel("Total Amount:"));
        JTextField totalField = new JTextField(String.valueOf(currentTotal));
        panel.add(totalField);

        panel.add(new JLabel("Payment Method:"));
        JComboBox<String> paymentCombo = new JComboBox<>(new String[]{"Cash", "Credit Card", "Debit Card", "Other"});
        paymentCombo.setSelectedItem(currentPaymentMethod);
        panel.add(paymentCombo);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Receipt",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String newCustomerName = customerField.getText();
            double newTotal;
            try {
                newTotal = Double.parseDouble(totalField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid total amount.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String newPaymentMethod = (String) paymentCombo.getSelectedItem();

            try (Connection conn = DBconnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(
                         "UPDATE receipt SET customerName=?, totalAmount=?, paymentMethod=? WHERE receiptID=?")) {
                pst.setString(1, newCustomerName);
                pst.setDouble(2, newTotal);
                pst.setString(3, newPaymentMethod);
                pst.setInt(4, receiptID);
                pst.executeUpdate();

                receiptsModel.setValueAt(newCustomerName, selectedRow, 1);
                receiptsModel.setValueAt(newTotal, selectedRow, 2);
                receiptsModel.setValueAt(newPaymentMethod, selectedRow, 3);

                JOptionPane.showMessageDialog(this, "Receipt updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error updating receipt: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteReceipt() {
        int selectedRow = receiptsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a receipt first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int receiptID = (int) receiptsModel.getValueAt(selectedRow, 0);
        String customerName = receiptsModel.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete receipt #" + receiptID + " for " + customerName + "?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBconnection.getConnection()) {
                try (PreparedStatement pst = conn.prepareStatement("DELETE FROM receipt_items WHERE receiptID=?")) {
                    pst.setInt(1, receiptID);
                    pst.executeUpdate();
                }

                try (PreparedStatement pst = conn.prepareStatement("DELETE FROM receipt WHERE receiptID=?")) {
                    pst.setInt(1, receiptID);
                    pst.executeUpdate();
                }

                receiptsModel.removeRow(selectedRow);
                itemsModel.setRowCount(0);

                JOptionPane.showMessageDialog(this, "Receipt deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting receipt: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editItem() {
        int receiptSelectedRow = receiptsTable.getSelectedRow();
        if (receiptSelectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a receipt first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int itemSelectedRow = itemsTable.getSelectedRow();
        if (itemSelectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select an item to edit.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int receiptID = (int) receiptsModel.getValueAt(receiptSelectedRow, 0);
        String productName = itemsModel.getValueAt(itemSelectedRow, 0).toString();
        double currentPrice = (double) itemsModel.getValueAt(itemSelectedRow, 1);
        int currentQuantity = (int) itemsModel.getValueAt(itemSelectedRow, 2);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.add(new JLabel("Product Name:"));
        JTextField productField = new JTextField(productName);
        productField.setEditable(false);
        panel.add(productField);

        panel.add(new JLabel("Price:"));
        JTextField priceField = new JTextField(String.valueOf(currentPrice));
        panel.add(priceField);

        panel.add(new JLabel("Quantity:"));
        JTextField quantityField = new JTextField(String.valueOf(currentQuantity));
        panel.add(quantityField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            double newPrice;
            int newQuantity;

            try {
                newPrice = Double.parseDouble(priceField.getText());
                newQuantity = Integer.parseInt(quantityField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid price or quantity.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (Connection conn = DBconnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(
                         "UPDATE receipt_items SET price=?, quantity=? WHERE receiptID=? AND productName=?")) {
                pst.setDouble(1, newPrice);
                pst.setInt(2, newQuantity);
                pst.setInt(3, receiptID);
                pst.setString(4, productName);
                pst.executeUpdate();

                itemsModel.setValueAt(newPrice, itemSelectedRow, 1);
                itemsModel.setValueAt(newQuantity, itemSelectedRow, 2);

                updateReceiptTotal(receiptID);

                JOptionPane.showMessageDialog(this, "Item updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error updating item: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteItem() {
        int receiptSelectedRow = receiptsTable.getSelectedRow();
        if (receiptSelectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a receipt first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int itemSelectedRow = itemsTable.getSelectedRow();
        if (itemSelectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select an item to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int receiptID = (int) receiptsModel.getValueAt(receiptSelectedRow, 0);
        String productName = itemsModel.getValueAt(itemSelectedRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete " + productName + " from this receipt?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBconnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(
                         "DELETE FROM receipt_items WHERE receiptID=? AND productName=?")) {
                pst.setInt(1, receiptID);
                pst.setString(2, productName);
                pst.executeUpdate();

                itemsModel.removeRow(itemSelectedRow);

                updateReceiptTotal(receiptID);

                JOptionPane.showMessageDialog(this, "Item deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting item: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateReceiptTotal(int receiptID) {
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                     "SELECT SUM(price * quantity) AS total FROM receipt_items WHERE receiptID=?")) {
            pst.setInt(1, receiptID);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                double newTotal = rs.getDouble("total");

                try (PreparedStatement updatePst = conn.prepareStatement(
                         "UPDATE receipt SET totalAmount=? WHERE receiptID=?")) {
                    updatePst.setDouble(1, newTotal);
                    updatePst.setInt(2, receiptID);
                    updatePst.executeUpdate();
                }

                for (int i = 0; i < receiptsModel.getRowCount(); i++) {
                    if ((int) receiptsModel.getValueAt(i, 0) == receiptID) {
                        receiptsModel.setValueAt(newTotal, i, 2);
                        break;
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating receipt total: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}