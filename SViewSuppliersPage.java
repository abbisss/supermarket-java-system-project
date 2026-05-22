import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class SViewSuppliersPage extends JFrame {
    JPanel supplierPanel;
    JLabel titleLabel;
    JPanel eastPanel, westPanel, bottomPanel;
    JTextField searchField;
    JTable supplierTable;
    DefaultTableModel tableModel;
    JButton backButton;

    public SViewSuppliersPage() {
        this.setTitle("View Suppliers");

        // Title label
        titleLabel = new JLabel("Suppliers", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setBackground(new Color(52, 152, 219));
        titleLabel.setOpaque(true);
        titleLabel.setPreferredSize(new Dimension(800, 70));

        // Border panels
        eastPanel = new JPanel();
        eastPanel.setBackground(new Color(52, 152, 219));
        eastPanel.setPreferredSize(new Dimension(100, 530));

        westPanel = new JPanel();
        westPanel.setBackground(new Color(52, 152, 219));
        westPanel.setPreferredSize(new Dimension(100, 530));

        bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(52, 152, 219));
        bottomPanel.setPreferredSize(new Dimension(800, 70));

        // Supplier Panel (back + search + table)
        supplierPanel = new JPanel(new BorderLayout(10, 10));

        // Top section (back button + search)
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));

        // Back Button
        backButton = new JButton("Back");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        backButton.addActionListener(e -> {
            new SuppliersPage(); // navigate back
            this.dispose();
        });

        // Search Bar
        JPanel searchPanel = new JPanel(new BorderLayout());
        JLabel searchLabel = new JLabel("Search Supplier: ");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        topPanel.add(backButton, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.CENTER);

        // Table
        String[] columns = {"Supplier ID", "Name", "Phone", "Email", "Address"};
        tableModel = new DefaultTableModel(columns, 0);
        supplierTable = new JTable(tableModel);
        supplierTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        supplierTable.setRowHeight(25);
        JScrollPane tableScroll = new JScrollPane(supplierTable);

        supplierPanel.add(topPanel, BorderLayout.NORTH);
        supplierPanel.add(tableScroll, BorderLayout.CENTER);

        // Add panels to frame
        this.setLayout(new BorderLayout());
        this.add(titleLabel, BorderLayout.NORTH);
        this.add(supplierPanel, BorderLayout.CENTER);
        this.add(eastPanel, BorderLayout.EAST);
        this.add(westPanel, BorderLayout.WEST);
        this.add(bottomPanel, BorderLayout.SOUTH);

        // Load initial data
        loadSuppliers("");

        // Search listener
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { searchSuppliers(); }
            public void removeUpdate(DocumentEvent e) { searchSuppliers(); }
            public void changedUpdate(DocumentEvent e) { searchSuppliers(); }
        });

    // Frame settings
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());
        WindowHelper.apply(this);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        // Responsive scaling
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                scaleComponents();
            }
        });
    }

    private void loadSuppliers(String keyword) {
        try {
            Connection conn = DBconnection.getConnection();
            String sql = "SELECT * FROM supplier WHERE name LIKE ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, "%" + keyword + "%");
            ResultSet rs = pst.executeQuery();

            tableModel.setRowCount(0); // clear old rows
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("supplierID"),
                    rs.getString("name"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("address")
                };
                tableModel.addRow(row);
            }

            rs.close();
            pst.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchSuppliers() {
        String keyword = searchField.getText().trim();
        loadSuppliers(keyword);
    }

    private void scaleComponents() {
        int w = this.getWidth();
        int h = this.getHeight();

        int sideWidth = w / 10;
        int bottomHeight = h / 10;
        int topHeight = h / 8;

        westPanel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        eastPanel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        bottomPanel.setPreferredSize(new Dimension(w, bottomHeight));
        titleLabel.setPreferredSize(new Dimension(w, topHeight));

        int fontSize = Math.max(14, h / 40);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
        supplierTable.setFont(new Font("Segoe UI", Font.PLAIN, fontSize - 2));
        supplierTable.setRowHeight(fontSize + 8);
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));

        this.revalidate();
        this.repaint();
    }
}


