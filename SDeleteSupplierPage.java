import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class SDeleteSupplierPage extends JFrame {
    JPanel supplierPanel;
    JLabel titleLabel;
    JPanel eastPanel, westPanel, bottomPanel;
    JTextField searchField;
    JTable supplierTable;
    DefaultTableModel tableModel;
    JButton deleteButton, backButton;

    Color mainColor = new Color(220, 53, 69); // red theme

    public SDeleteSupplierPage() {
        this.setTitle("Delete Supplier");

        // Title label
        titleLabel = new JLabel("Delete Suppliers", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setBackground(mainColor);
        titleLabel.setOpaque(true);
        titleLabel.setPreferredSize(new Dimension(800, 70));

        // Border panels
        eastPanel = new JPanel();
        eastPanel.setBackground(mainColor);
        eastPanel.setPreferredSize(new Dimension(100, 530));

        westPanel = new JPanel();
        westPanel.setBackground(mainColor);
        westPanel.setPreferredSize(new Dimension(100, 530));

        bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(mainColor);
        bottomPanel.setPreferredSize(new Dimension(800, 70));

        // Buttons
        deleteButton = new JButton("Delete Selected Supplier");
        deleteButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        deleteButton.setBackground(Color.WHITE);
        deleteButton.setForeground(mainColor);
        deleteButton.setFocusPainted(false);

        backButton = new JButton("Back");
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        backButton.setBackground(Color.WHITE);
        backButton.setForeground(mainColor);
        backButton.setFocusPainted(false);

        bottomPanel.add(backButton);
        bottomPanel.add(deleteButton);

        // Supplier Panel (search + table)
        supplierPanel = new JPanel(new BorderLayout(10, 10));

        // Search Bar
        JPanel searchPanel = new JPanel(new BorderLayout());
        JLabel searchLabel = new JLabel("Search Supplier: ");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        // Table
        String[] columns = {"Supplier ID", "Name", "Phone", "Email", "Address"};
        tableModel = new DefaultTableModel(columns, 0);
        supplierTable = new JTable(tableModel);
        supplierTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        supplierTable.setRowHeight(25);
        JScrollPane tableScroll = new JScrollPane(supplierTable);

        supplierPanel.add(searchPanel, BorderLayout.NORTH);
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

        // Delete action
        deleteButton.addActionListener(e -> deleteSupplier());

        // Back action
        backButton.addActionListener(e -> {
            new SuppliersPage(); // assumes you have a SuppliersPage class
            this.dispose();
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

            tableModel.setRowCount(0);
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

    private void deleteSupplier() {
        int selectedRow = supplierTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supplier to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int supplierID = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this supplier?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DBconnection.getConnection();
                String sql = "DELETE FROM supplier WHERE supplierID = ?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setInt(1, supplierID);
                pst.executeUpdate();

                pst.close();
                conn.close();

                JOptionPane.showMessageDialog(this, "Supplier deleted successfully.");
                loadSuppliers(searchField.getText().trim());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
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
        deleteButton.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        backButton.setFont(new Font("Segoe UI", Font.BOLD, fontSize));

        this.revalidate();
        this.repaint();
    }
}

