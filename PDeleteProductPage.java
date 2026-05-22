import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PDeleteProductPage extends JFrame {
    JLabel titleLabel;
    JPanel topPanel, eastBorderPanel, westBorderPanel, bottomBorderPanel;
    JTable productTable;
    JScrollPane tableScroll;
    JButton deleteButton, backButton;
    JTextField searchField;

    public PDeleteProductPage() {
        titleLabel = new JLabel("Delete Product", SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(231, 76, 60));
        titleLabel.setPreferredSize(new Dimension(800, 70));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        bottomBorderPanel = new JPanel();
        bottomBorderPanel.setOpaque(true);
        bottomBorderPanel.setBackground(new Color(231, 76, 60));
        bottomBorderPanel.setPreferredSize(new Dimension(800, 50));

        westBorderPanel = new JPanel();
        westBorderPanel.setOpaque(true);
        westBorderPanel.setBackground(new Color(231, 76, 60));
        westBorderPanel.setPreferredSize(new Dimension(100, 530));

        eastBorderPanel = new JPanel();
        eastBorderPanel.setOpaque(true);
        eastBorderPanel.setBackground(new Color(231, 76, 60));
        eastBorderPanel.setPreferredSize(new Dimension(100, 530));

        productTable = new JTable() {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        // Updated table model to include Barcode
        productTable.setModel(new DefaultTableModel(new Object[]{"Name", "Price", "Stock", "Barcode"}, 0));
        tableScroll = new JScrollPane(productTable);

        // 🔎 Search field
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        searchField.setPreferredSize(new Dimension(200, 35));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadProducts(searchField.getText().trim());
            }
        });

        deleteButton = new JButton("Delete Selected");
        deleteButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        deleteButton.setBackground(new Color(192, 57, 43));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> deleteSelectedProduct());

        backButton = new JButton("Back");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        backButton.setBackground(new Color(192, 57, 43));
        backButton.setForeground(Color.WHITE);
        backButton.addActionListener(e -> {
            new Productpage();
            this.dispose();
        });

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(tableScroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        this.setLayout(new BorderLayout());
        this.add(titleLabel, BorderLayout.NORTH);
        this.add(topPanel, BorderLayout.CENTER);
        this.add(eastBorderPanel, BorderLayout.EAST);
        this.add(westBorderPanel, BorderLayout.WEST);
        this.add(bottomBorderPanel, BorderLayout.SOUTH);

    this.setTitle("Delete Product Page");
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());
        WindowHelper.apply(this);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        loadProducts("");

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                scaleComponents();
            }
        });
    }

    private void loadProducts(String keyword) {
        DefaultTableModel model = (DefaultTableModel) productTable.getModel();
        model.setRowCount(0);

        try {
            Connection conn = DBconnection.getConnection();
            PreparedStatement pst;
            if (keyword == null || keyword.isEmpty()) {
                pst = conn.prepareStatement("SELECT * FROM product");
            } else {
                // Search by both name and barcode
                pst = conn.prepareStatement("SELECT * FROM product WHERE Name LIKE ? OR barcode LIKE ?");
                pst.setString(1, "%" + keyword + "%");
                pst.setString(2, "%" + keyword + "%");
            }
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                // Add barcode to the row data
                model.addRow(new Object[]{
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
            JOptionPane.showMessageDialog(this, "Error loading products.", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void deleteSelectedProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = productTable.getValueAt(selectedRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
            this, 
            "Are you sure you want to delete product: " + name + "?", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection conn = DBconnection.getConnection();
            PreparedStatement pst = conn.prepareStatement("DELETE FROM product WHERE Name = ?");
            pst.setString(1, name);
            int deleted = pst.executeUpdate();

            if (deleted > 0) {
                JOptionPane.showMessageDialog(this, "Product deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadProducts(searchField.getText().trim());
            }

            pst.close();
            conn.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting product.", "Error", JOptionPane.ERROR_MESSAGE);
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

        int titleFontSize = Math.max(14, topHeight / 3);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, titleFontSize));

        tableScroll.setPreferredSize(new Dimension(w - 2 * sideWidth, h - topHeight - bottomHeight - 60));

        this.revalidate();
        this.repaint();
    }
}