import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.regex.Pattern;
import javax.swing.*;

public class CartAddCustomerPage extends JFrame {
    JLabel titleLabel, nameLabel, emailLabel, addressLabel;
    JPanel formPanel, eastBorderPanel, westBorderPanel, bottomBorderPanel;
    JTextField nameField, emailField, addressField;
    JButton addButton, backButton;

    public CartAddCustomerPage() {
        titleLabel = new JLabel("Register New Customer", SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(34, 139, 34)); // green
        titleLabel.setPreferredSize(new Dimension(800, 70));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        bottomBorderPanel = new JPanel();
        bottomBorderPanel.setOpaque(true);
        bottomBorderPanel.setBackground(new Color(34, 139, 34)); // green
        bottomBorderPanel.setPreferredSize(new Dimension(800, 50));

        westBorderPanel = new JPanel();
        westBorderPanel.setOpaque(true);
        westBorderPanel.setBackground(new Color(34, 139, 34)); // green
        westBorderPanel.setPreferredSize(new Dimension(100, 530));

        eastBorderPanel = new JPanel();
        eastBorderPanel.setOpaque(true);
        eastBorderPanel.setBackground(new Color(34, 139, 34)); // green
        eastBorderPanel.setPreferredSize(new Dimension(100, 530));

        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(240, 255, 240)); // light green
        formPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        nameLabel = new JLabel("Customer Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        nameField = new JTextField();

        emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        emailField = new JTextField();

        addressLabel = new JLabel("Address:");
        addressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        addressField = new JTextField();

        addButton = new JButton("Add Customer");
        addButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        addButton.setBackground(new Color(60, 179, 113)); // medium sea green
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> insertCustomer());
        addressField.addActionListener(e -> insertCustomer());

        backButton = new JButton("Back");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        backButton.setBackground(new Color(178, 34, 34)); // firebrick red
        backButton.setForeground(Color.WHITE);
        backButton.addActionListener(e -> {
            
            try {
                new Cartpage();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            this.dispose();
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(nameLabel, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(emailLabel, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(addressLabel, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        formPanel.add(addressField, gbc);

        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(addButton, gbc);
        gbc.gridx = 1;
        formPanel.add(backButton, gbc);

        this.setLayout(new BorderLayout());
        this.add(titleLabel, BorderLayout.NORTH);
        this.add(formPanel, BorderLayout.CENTER);
        this.add(eastBorderPanel, BorderLayout.EAST);
        this.add(westBorderPanel, BorderLayout.WEST);
        this.add(bottomBorderPanel, BorderLayout.SOUTH);

        this.setTitle("Add Customer Page");
        ImageIcon image = new ImageIcon("images/supermarketicon.png");
        this.setIconImage(image.getImage());
     //   this.setSize(800, 600);
        WindowHelper.apply(this);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                scaleComponents();
            }
        });
    }

    private void insertCustomer() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // email validation using regex
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Connection conn = DBconnection.getConnection();

            PreparedStatement checkPst = conn.prepareStatement("SELECT * FROM customers WHERE email = ?");
            checkPst.setString(1, email);
            ResultSet rs = checkPst.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Customer with this email already exists!", "Warning", JOptionPane.WARNING_MESSAGE);
            } else {
                String sql = "INSERT INTO customers (customername, email, address) VALUES (?, ?, ?)";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, name);
                pst.setString(2, email);
                pst.setString(3, address);

                int rows = pst.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Customer added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    nameField.setText("");
                    emailField.setText("");
                    addressField.setText("");
                }

                pst.close();
            }

            rs.close();
            checkPst.close();
            conn.close();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding customer.", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private boolean isValidEmail(String email) {
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return Pattern.matches(regex, email);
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
        addButton.setFont(buttonFont);
        backButton.setFont(buttonFont);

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
}

