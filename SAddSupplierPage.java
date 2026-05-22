import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.regex.Pattern;
import javax.swing.*;

public class SAddSupplierPage extends JFrame {
    JPanel mainPanel, eastPanel, westPanel, bottomPanel;
    JLabel titleLabel;
    JTextField nameField, phoneField, emailField;
    JTextArea addressField;
    JButton addButton, backButton;

    public SAddSupplierPage() {
        this.setTitle("Add Supplier");

        // Title
        titleLabel = new JLabel("Add New Supplier", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(52, 152, 219));
        titleLabel.setPreferredSize(new Dimension(800, 70));

        // Panels for border styling
        eastPanel = new JPanel();
        eastPanel.setBackground(new Color(52, 152, 219));
        eastPanel.setPreferredSize(new Dimension(100, 530));

        westPanel = new JPanel();
        westPanel.setBackground(new Color(52, 152, 219));
        westPanel.setPreferredSize(new Dimension(100, 530));

        bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(52, 152, 219));
        bottomPanel.setPreferredSize(new Dimension(800, 70));

        // Main form panel
        mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Name:");
        nameField = new JTextField(20);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneField = new JTextField(20);

        JLabel emailLabel = new JLabel("Email:");
        emailField = new JTextField(20);

        JLabel addressLabel = new JLabel("Address:");
        addressField = new JTextArea(3, 20);
        addressField.setLineWrap(true); //go down (if alot of text)
        addressField.setWrapStyleWord(true); // go down by words dont divide word to half
        JScrollPane addressScroll = new JScrollPane(addressField);

        addButton = new JButton("Add Supplier");
        backButton = new JButton("Back");

        // Row 1: Name
        gbc.gridx = 0; gbc.gridy = 0; mainPanel.add(nameLabel, gbc);
        gbc.gridx = 1; mainPanel.add(nameField, gbc);

        // Row 2: Phone
        gbc.gridx = 0; gbc.gridy = 1; mainPanel.add(phoneLabel, gbc);
        gbc.gridx = 1; mainPanel.add(phoneField, gbc);

        // Row 3: Email
        gbc.gridx = 0; gbc.gridy = 2; mainPanel.add(emailLabel, gbc);
        gbc.gridx = 1; mainPanel.add(emailField, gbc);

        // Row 4: Address
        gbc.gridx = 0; gbc.gridy = 3; mainPanel.add(addressLabel, gbc);
        gbc.gridx = 1; mainPanel.add(addressScroll, gbc);

        // Row 5: Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setOpaque(true);
        buttonPanel.add(addButton);
        buttonPanel.add(backButton);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(buttonPanel, gbc);

        // Frame Layout
        this.setLayout(new BorderLayout());
        this.add(titleLabel, BorderLayout.NORTH);
        this.add(mainPanel, BorderLayout.CENTER);
        this.add(eastPanel, BorderLayout.EAST);
        this.add(westPanel, BorderLayout.WEST);
        this.add(bottomPanel, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addSupplier());
        backButton.addActionListener(e -> {
            new SuppliersPage(); // go back to suppliers view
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

    private void addSupplier() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();

        // Validation
        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!phone.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Phone must contain only digits!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!Pattern.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$", email)) {
            JOptionPane.showMessageDialog(this, "Invalid email format!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Insert into DB
        try {
            Connection conn = DBconnection.getConnection();
            String sql = "INSERT INTO supplier (name, phone, email, address) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, phone);
            pst.setString(3, email);
            pst.setString(4, address);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Supplier added successfully!");
                nameField.setText("");
                phoneField.setText("");
                emailField.setText("");
                addressField.setText("");
            }

            pst.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding supplier: " + e.getMessage());
            e.printStackTrace();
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
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, fontSize + 4));
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
        phoneField.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
        addressField.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
        addButton.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        backButton.setFont(new Font("Segoe UI", Font.BOLD, fontSize));

        this.revalidate();
        this.repaint();
    }
}

