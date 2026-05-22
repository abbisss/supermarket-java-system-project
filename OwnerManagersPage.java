import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class OwnerManagersPage extends JFrame {
    JTable table;
    DefaultTableModel tableModel;
    JButton saveButton, deleteButton, backButton, addManagerButton;
    JPanel buttonPanel, eastBorderPanel, westBorderPanel, bottomBorderPanel;

    public OwnerManagersPage() {
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());
        setTitle("Owner - Manage Managers");
        WindowHelper.apply(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Border Panels - use different elegant color scheme
        eastBorderPanel = new JPanel();
        westBorderPanel = new JPanel();
        bottomBorderPanel = new JPanel();
        Color themeColor = new Color(155, 89, 182); // Amethyst (Purple)
        eastBorderPanel.setBackground(themeColor);
        westBorderPanel.setBackground(themeColor);
        bottomBorderPanel.setBackground(themeColor);
        add(eastBorderPanel, BorderLayout.EAST);
        add(westBorderPanel, BorderLayout.WEST);
        add(bottomBorderPanel, BorderLayout.SOUTH);

        // Top Label
        JLabel titleLabel = new JLabel("Manage Managers", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(themeColor);
        titleLabel.setForeground(Color.WHITE);
        add(titleLabel, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Username", "Password", "Role", "Last Login"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col != 0 && col != 4; // ID and LastLogin not editable
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        loadManagers();

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        buttonPanel = new JPanel();
        saveButton = new JButton("Save Changes");
        deleteButton = new JButton("Delete Manager");
        backButton = new JButton("Back");
        addManagerButton = new JButton("Add Manager");

        buttonPanel.add(saveButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(addManagerButton);
        buttonPanel.add(backButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        saveButton.addActionListener(e -> saveChanges());
        deleteButton.addActionListener(e -> deleteManager());
        backButton.addActionListener(e -> {
            new MainOwnerPage();
            dispose();
        });
        addManagerButton.addActionListener(e -> showAddManagerDialog());

        // Responsive scaling
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                scaleComponents();
            }
        });

        setVisible(true);
    }

    private void loadManagers() {
        tableModel.setRowCount(0);
        try (Connection conn = DBconnection.getConnection()) {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id, username, password, role, lastlogin FROM users WHERE role='manager'");
            while (rs.next()) {
                Object[] row = {
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getString("lastlogin")
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading managers.", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void saveChanges() {
        try (Connection conn = DBconnection.getConnection()) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                int id = (int) tableModel.getValueAt(i, 0);
                String username = tableModel.getValueAt(i, 1).toString();
                String password = tableModel.getValueAt(i, 2).toString();
                String role = tableModel.getValueAt(i, 3).toString();

                PreparedStatement pst = conn.prepareStatement(
                        "UPDATE users SET username=?, password=?, role=? WHERE id=?");
                pst.setString(1, username);
                pst.setString(2, password);
                pst.setString(3, role);
                pst.setInt(4, id);
                pst.executeUpdate();
                pst.close();
            }
            JOptionPane.showMessageDialog(this, "Changes saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving changes.", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        loadManagers();
    }

    private void deleteManager() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a manager first!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this manager?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBconnection.getConnection()) {
                PreparedStatement pst = conn.prepareStatement("DELETE FROM users WHERE id=?");
                pst.setInt(1, id);
                pst.executeUpdate();
                pst.close();
                JOptionPane.showMessageDialog(this, "Manager deleted.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting manager.", "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
            loadManagers();
        }
    }

    private void showAddManagerDialog() {
        JDialog dialog = new JDialog(this, "Add New Manager", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel usernameLabel = new JLabel("Username:");
        JTextField usernameField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
        JTextField passwordField = new JTextField(20);
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        gbc.gridx = 0;
        gbc.gridy = 0;
        dialog.add(usernameLabel, gbc);
        gbc.gridx = 1;
        dialog.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        dialog.add(passwordLabel, gbc);
        gbc.gridx = 1;
        dialog.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel();
        btnPanel.add(saveButton);
        btnPanel.add(cancelButton);
        dialog.add(btnPanel, gbc);

        saveButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            if(username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try (Connection conn = DBconnection.getConnection()) {
                PreparedStatement pst = conn.prepareStatement(
                        "INSERT INTO users (username, password, role) VALUES (?, ?, 'manager')");
                pst.setString(1, username);
                pst.setString(2, password);
                pst.executeUpdate();
                pst.close();
                JOptionPane.showMessageDialog(dialog, "Manager added successfully!");
                dialog.dispose();
                loadManagers(); // refresh table after adding
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error adding manager.", "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void scaleComponents() {
        int w = this.getWidth();
        int h = this.getHeight();

        int sideWidth = Math.max(20, w / 15);
        int bottomHeight = Math.max(20, h / 12);
        eastBorderPanel.setPreferredSize(new Dimension(sideWidth, h - bottomHeight));
        westBorderPanel.setPreferredSize(new Dimension(sideWidth, h - bottomHeight));
        bottomBorderPanel.setPreferredSize(new Dimension(w, bottomHeight));

        Font tableFont = new Font("Segoe UI", Font.PLAIN, Math.max(12, h / 50));
        table.setFont(tableFont);
        table.setRowHeight(Math.max(25, h / 25));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, h / 40)));

        Font btnFont = new Font("Segoe UI", Font.PLAIN, Math.max(12, h / 45));
        saveButton.setFont(btnFont);
        deleteButton.setFont(btnFont);
        addManagerButton.setFont(btnFont);
        backButton.setFont(btnFont);
    }
}
