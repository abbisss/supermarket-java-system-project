import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;

public class SViewSupplierReceiptsPage extends JFrame {

    JTable receiptsTable, itemsTable;
    DefaultTableModel receiptsModel, itemsModel;
    JScrollPane receiptsScrollPane, itemsScrollPane;
    JLabel receiptsLabel, itemsLabel, searchLabel;
    JTextField searchField;
    JButton backButton;
    JPanel mainPanel, leftPanel, rightPanel;

    public SViewSupplierReceiptsPage() {
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());
        this.setTitle("Supplier Receipts Page");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main panel with green background
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(40, 167, 69));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Left panel for receipts
        leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(new Color(60, 190, 90));
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(30, 140, 60), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Right panel for receipt items
        rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(new Color(60, 190, 90));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(30, 140, 60), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Labels and search field
        receiptsLabel = new JLabel("Supplier Receipts");
        receiptsLabel.setFont(new Font("Arial", Font.BOLD, 24));
        receiptsLabel.setForeground(Color.WHITE);

        itemsLabel = new JLabel("Receipt Items");
        itemsLabel.setFont(new Font("Arial", Font.BOLD, 24));
        itemsLabel.setForeground(Color.WHITE);

        searchLabel = new JLabel("Search by Supplier Name:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 16));
        searchLabel.setForeground(Color.WHITE);

        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 16));
        searchField.setBackground(Color.WHITE);
        searchField.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e){ loadReceipts(); }
            public void removeUpdate(DocumentEvent e){ loadReceipts(); }
            public void changedUpdate(DocumentEvent e){ loadReceipts(); }
        });

        backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 16));
        backButton.setBackground(new Color(220, 220, 220));
        backButton.addActionListener(e -> {
            new SuppliersPage(); // Go back to suppliers page
            this.dispose();
        });

        // Top panel
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(new Color(40, 167, 69));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5); gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; topPanel.add(searchLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1; topPanel.add(searchField, gbc);
        gbc.gridx = 2; gbc.weightx = 0; topPanel.add(backButton, gbc);

        // Supplier receipts table
        String[] receiptsCols = {"Order ID", "Supplier Name", "Total($)", "Order Date"};
        receiptsModel = new DefaultTableModel(receiptsCols, 0){
            public boolean isCellEditable(int row,int col){ return false; }
            public Class<?> getColumnClass(int col){
                switch(col){
                    case 0: return Integer.class;
                    case 2: return Double.class;
                    case 3: return Timestamp.class;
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
        receiptsTable.getTableHeader().setBackground(new Color(30, 140, 60));
        receiptsTable.getTableHeader().setForeground(Color.WHITE);
        
        // Set column widths for better readability
        receiptsTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Order ID
        receiptsTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Supplier Name
        receiptsTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Total
        receiptsTable.getColumnModel().getColumn(3).setPreferredWidth(150); // Order Date
        
        receiptsScrollPane = new JScrollPane(receiptsTable);

        // Updated Receipt items table to include Barcode
        String[] itemsCols = {"Product Name", "Price($)", "Quantity", "Barcode"};
        itemsModel = new DefaultTableModel(itemsCols,0){
            public boolean isCellEditable(int row,int col){ return false; }
        };
        itemsTable = new JTable(itemsModel);
        itemsTable.setFont(new Font("Arial", Font.PLAIN, 14));
        itemsTable.setRowHeight(30);
        itemsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        itemsTable.getTableHeader().setBackground(new Color(30, 140, 60));
        itemsTable.getTableHeader().setForeground(Color.WHITE);
        
        // Set column widths for items table
        itemsTable.getColumnModel().getColumn(0).setPreferredWidth(200); // Product Name
        itemsTable.getColumnModel().getColumn(1).setPreferredWidth(80);  // Price
        itemsTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Quantity
        itemsTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Barcode (new column)
        
        itemsScrollPane = new JScrollPane(itemsTable);

        // Add components
        leftPanel.add(receiptsLabel, BorderLayout.NORTH);
        leftPanel.add(receiptsScrollPane, BorderLayout.CENTER);

        rightPanel.add(itemsLabel, BorderLayout.NORTH);
        rightPanel.add(itemsScrollPane, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        WindowHelper.apply(this);
        this.add(mainPanel);

        this.addComponentListener(new ComponentAdapter(){
            public void componentResized(ComponentEvent e){
                int width = mainPanel.getWidth();
                leftPanel.setPreferredSize(new Dimension(width*6/10,leftPanel.getHeight()));
                rightPanel.setPreferredSize(new Dimension(width*4/10,rightPanel.getHeight()));
                scaleComponents();
            }
        });

        WindowHelper.apply(this);
        loadReceipts();
        scaleComponents();
        this.setVisible(true);
    }

    // --- SCALE COMPONENTS METHOD ---
    private void scaleComponents(){
        int w = this.getWidth();
        int h = this.getHeight();

        // Dynamic font sizes
        int titleFontSize = Math.max(16, h / 30);
        int labelFontSize = Math.max(12, h / 40);
        int fieldFontSize = Math.max(12, h / 45);
        int buttonFontSize = Math.max(12, h / 45);

        if(receiptsLabel!=null) receiptsLabel.setFont(new Font("Arial", Font.BOLD, titleFontSize));
        if(itemsLabel!=null) itemsLabel.setFont(new Font("Arial", Font.BOLD, titleFontSize));
        if(searchLabel!=null) searchLabel.setFont(new Font("Arial", Font.PLAIN, labelFontSize));
        if(searchField!=null) searchField.setFont(new Font("Arial", Font.PLAIN, fieldFontSize));
        if(backButton!=null) backButton.setFont(new Font("Arial", Font.BOLD, buttonFontSize));

        if(receiptsTable!=null){
            receiptsTable.setFont(new Font("Arial", Font.PLAIN, fieldFontSize));
            receiptsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, fieldFontSize));
            receiptsTable.setRowHeight(Math.max(25, h/30));
        }

        if(itemsTable!=null){
            itemsTable.setFont(new Font("Arial", Font.PLAIN, fieldFontSize));
            itemsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, fieldFontSize));
            itemsTable.setRowHeight(Math.max(25, h/30));
        }

        this.revalidate();
        this.repaint();
    }

    // --- LOAD RECEIPTS ---
    private void loadReceipts(){
        receiptsModel.setRowCount(0);
        String searchText = searchField.getText().trim();
        String sql = "SELECT * FROM supply_order";
        if(!searchText.isEmpty()) sql += " WHERE suppliername LIKE ?";
        sql += " ORDER BY orderDate DESC";

        try(Connection conn = DBconnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql)){
            if(!searchText.isEmpty()) pst.setString(1,"%"+searchText+"%");
            ResultSet rs = pst.executeQuery();
            while(rs.next()){
                receiptsModel.addRow(new Object[]{
                    rs.getInt("orderID"),
                    rs.getString("suppliername"),
                    rs.getDouble("totalAmount"),
                    rs.getTimestamp("orderDate")
                });
            }
        }catch(Exception ex){ ex.printStackTrace(); }
    }

    // --- LOAD RECEIPT ITEMS ---
    private void loadReceiptItems(){
        itemsModel.setRowCount(0);
        int selectedRow = receiptsTable.getSelectedRow();
        if(selectedRow<0) return;
        int orderID = (int) receiptsModel.getValueAt(selectedRow,0);
        
        // Updated SQL to include barcode by joining with product table
        String sql = "SELECT sop.productname, sop.price, sop.quantity, p.barcode " +
                     "FROM supply_order_products sop " +
                     "LEFT JOIN product p ON sop.productname = p.name " +
                     "WHERE sop.orderID=?";
        
        try(Connection conn = DBconnection.getConnection();
            PreparedStatement pst = conn.prepareStatement(sql)){
            pst.setInt(1, orderID);
            ResultSet rs = pst.executeQuery();
            while(rs.next()){
                itemsModel.addRow(new Object[]{
                    rs.getString("productname"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getString("barcode") != null ? rs.getString("barcode") : "N/A"
                });
            }
        }catch(Exception ex){ ex.printStackTrace(); }
    }
}