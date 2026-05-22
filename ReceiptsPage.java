import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.PrintWriter;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.table.*;

public class ReceiptsPage extends JFrame {

    JTable receiptsTable, itemsTable;
    DefaultTableModel receiptsModel, itemsModel;
    JScrollPane receiptsScrollPane, itemsScrollPane;
    JLabel receiptsLabel, itemsLabel, searchLabel;
    JTextField searchField;
    JButton backButton, printButton;
    JPanel mainPanel, leftPanel, rightPanel;

    public ReceiptsPage() throws SQLException {
        
    this.setTitle("Receipts Page");
    this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());
        
        // Main panel with orange background
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(255, 165, 0)); // Orange background
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Left panel for receipts - now with more space
        leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(new Color(255, 180, 60)); // Lighter orange
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 120, 0), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        // Right panel for receipt items
        rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(new Color(255, 180, 60)); // Lighter orange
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
            this.dispose();
            new MainCashierPage();
        });

        printButton = new JButton("Print Receipt");
        printButton.setFont(new Font("Arial", Font.BOLD, 16));
        printButton.setBackground(new Color(100, 150, 250));
        printButton.setForeground(Color.WHITE);
        printButton.addActionListener(e -> printReceipt());

        // Top panel for search and buttons
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(new Color(255, 165, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        topPanel.add(searchLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1;
        topPanel.add(searchField, gbc);
        
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0;
        topPanel.add(backButton, gbc);
        
        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0;
        topPanel.add(printButton, gbc);

        // Tables
        String[] receiptsCols = {"Receipt ID", "Customer Name", "Total($)", "Payment Method", "Date"};
        receiptsModel = new DefaultTableModel(receiptsCols, 0){
            public boolean isCellEditable(int row,int col){ return false; }
            public Class<?> getColumnClass(int column) {
                // Return proper class types for columns
                switch (column) {
                    case 0: return Integer.class;    // Receipt ID
                    case 2: return Double.class;     // Total
                    case 4: return Timestamp.class;  // Date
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
        
        // Set column widths for better readability
        receiptsTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Receipt ID
        receiptsTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Customer Name
        receiptsTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Total
        receiptsTable.getColumnModel().getColumn(3).setPreferredWidth(150); // Payment Method (increased width)
        receiptsTable.getColumnModel().getColumn(4).setPreferredWidth(150); // Date
        
        // Set custom renderer for the Date column (index 4)
        receiptsTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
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
        
        // Set column widths for items table
        itemsTable.getColumnModel().getColumn(0).setPreferredWidth(200); // Product Name
        itemsTable.getColumnModel().getColumn(1).setPreferredWidth(80);  // Price
        itemsTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Quantity
        itemsTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Barcode (new column)
        
        itemsScrollPane = new JScrollPane(itemsTable);

        // Add components to left panel
        leftPanel.add(receiptsLabel, BorderLayout.NORTH);
        leftPanel.add(receiptsScrollPane, BorderLayout.CENTER);

        // Add components to right panel
        rightPanel.add(itemsLabel, BorderLayout.NORTH);
        rightPanel.add(itemsScrollPane, BorderLayout.CENTER);

        // Add panels to main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        // Set initial size to ensure enough space
        this.setPreferredSize(new Dimension(1200, 600));
        
        // Set more space for receipts table (60/40 split instead of 50/50)
        this.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                int width = mainPanel.getWidth();
                leftPanel.setPreferredSize(new Dimension(width * 6 / 10, leftPanel.getHeight()));
                rightPanel.setPreferredSize(new Dimension(width * 4 / 10, rightPanel.getHeight()));
                scaleComponents();
            }
        });

        this.add(mainPanel);
        this.pack(); // Pack after setting preferred size
        WindowHelper.apply(this);
        loadReceipts();
        scaleComponents();
        this.setVisible(true);
    }

    private void scaleComponents(){
        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        // Calculate proportional sizes
        int titleFontSize = Math.max(16, Math.min(frameWidth / 40, frameHeight / 30));
        int labelFontSize = Math.max(12, Math.min(frameWidth / 60, frameHeight / 40));
        int fieldFontSize = Math.max(12, Math.min(frameWidth / 70, frameHeight / 45));
        int buttonFontSize = Math.max(12, Math.min(frameWidth / 70, frameHeight / 45));

        // Update fonts
        if (receiptsLabel != null) receiptsLabel.setFont(new Font("Arial", Font.BOLD, titleFontSize));
        if (itemsLabel != null) itemsLabel.setFont(new Font("Arial", Font.BOLD, titleFontSize));
        if (searchLabel != null) searchLabel.setFont(new Font("Arial", Font.PLAIN, labelFontSize));
        
        if (searchField != null) searchField.setFont(new Font("Arial", Font.PLAIN, fieldFontSize));
        
        // Update button fonts
        if (backButton != null) backButton.setFont(new Font("Arial", Font.BOLD, buttonFontSize));
        if (printButton != null) printButton.setFont(new Font("Arial", Font.BOLD, buttonFontSize));

        // Update table fonts
        if (receiptsTable != null) {
            receiptsTable.setFont(new Font("Arial", Font.PLAIN, fieldFontSize));
            receiptsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, fieldFontSize));
            receiptsTable.setRowHeight(Math.max(25, frameHeight / 30));
        }
        if (itemsTable != null) {
            itemsTable.setFont(new Font("Arial", Font.PLAIN, fieldFontSize));
            itemsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, fieldFontSize));
            itemsTable.setRowHeight(Math.max(25, frameHeight / 30));
        }

        // Button sizes
        Dimension buttonSize = new Dimension(
            Math.min(140, frameWidth / 8),
            Math.min(40, frameHeight / 15)
        );
        if (backButton != null) backButton.setPreferredSize(buttonSize);
        if (printButton != null) printButton.setPreferredSize(new Dimension(
            Math.min(200, frameWidth / 6),
            Math.min(40, frameHeight / 15)
        ));

        // Text field size
        Dimension fieldSize = new Dimension(
            Math.min(250, frameWidth / 4),
            Math.min(35, frameHeight / 20)
        );
        if (searchField != null) searchField.setPreferredSize(fieldSize);

        this.revalidate();
        this.repaint();
    }

    private void loadReceipts(){
        receiptsModel.setRowCount(0);
        String searchText = searchField.getText().trim();
        // Modified SQL to order by date descending (newest first)
        String sql = "SELECT * FROM receipt";
        if(!searchText.isEmpty()) sql += " WHERE customerName LIKE ?";
        sql += " ORDER BY receiptDate DESC";  // Add ORDER BY clause
        
        try(Connection conn = DBconnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql)){
            if(!searchText.isEmpty()) pst.setString(1,"%"+searchText+"%");
            ResultSet rs = pst.executeQuery();
            while(rs.next()){
                receiptsModel.addRow(new Object[]{
                        rs.getInt("receiptID"),
                        rs.getString("customerName"),
                        rs.getDouble("totalAmount"),
                        rs.getString("paymentMethod"),
                        rs.getTimestamp("receiptDate")  // Keep as Timestamp for proper sorting
                });
            }
        }catch(Exception ex){ ex.printStackTrace(); }
    }

    private void loadReceiptItems(){
        itemsModel.setRowCount(0);
        int selectedRow = receiptsTable.getSelectedRow();
        if(selectedRow<0) return;
        int receiptID = (int) receiptsModel.getValueAt(selectedRow,0);
        
        // Updated SQL to get barcode information by joining with product table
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
            // Format the receipt with proper spacing to prevent overflow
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
                    
                    // Format each line with fixed column widths including barcode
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
}