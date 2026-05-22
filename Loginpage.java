import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import javax.swing.*;

public class Loginpage extends JFrame {
    JLabel titleLabel;
    JLabel usernameLabel;
    JTextField usernameField;
    JLabel passwordLabel;
    JPasswordField passwordField;
    JButton loginButton;
    JButton exitButton;
    JLabel messageLabel;
    JPanel loginPanel;
    JLabel lastLoginLabel;

    public Loginpage() {
        titleLabel = new JLabel("Login to Supermarket System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));

        usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        usernameField = new JTextField(15); 
        usernameField.setPreferredSize(new Dimension(200, 30)); // set preferred size for username field
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 16)); 
        usernameField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        public void insertUpdate(javax.swing.event.DocumentEvent e) { fetchLastLogin(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { fetchLastLogin(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { fetchLastLogin(); }
    });
        usernameField.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            passwordField.requestFocusInWindow();
        }
    });

        
        passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16)); 
        
        passwordField = new JPasswordField(15);
        passwordField.setPreferredSize(new Dimension(200, 30)); 
        passwordField.setPreferredSize(new Dimension(200, 30)); 
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 16)); 
    
        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(34, 139, 34)); // Forest Green
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        exitButton = new JButton("Exit");
        exitButton.setBackground(new Color(220, 20, 60)); // Crimson
        exitButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        lastLoginLabel = new JLabel("", SwingConstants.CENTER);
        lastLoginLabel.setForeground(Color.BLUE);
        lastLoginLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lastLoginLabel.setVisible(false); // hidden by default

        // login panel
        loginPanel = new JPanel();
        loginPanel.setOpaque(true);
        loginPanel.setBackground(new Color(230, 230, 250)); // Lavender
        loginPanel.setLayout(new GridBagLayout());
        loginPanel.setPreferredSize(new Dimension(450, 350));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 4, 4, 4);

        // title
        gbc.gridx = 0; 
        gbc.gridy = 0; 
        gbc.gridwidth = 2; // title is considered as 2 components wide
        gbc.anchor = GridBagConstraints.CENTER;
        loginPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1; // reset gridwidth for 1 component wide

        // username 
        gbc.gridx = 0; 
        gbc.gridy = 1; 
        gbc.anchor = GridBagConstraints.EAST; // align label to the right
        loginPanel.add(usernameLabel, gbc);
        gbc.gridx = 1; 
        gbc.gridy = 1; 
        gbc.anchor = GridBagConstraints.CENTER; // align text field to the center
        gbc.fill = GridBagConstraints.HORIZONTAL; // allow text field to fill the space
        loginPanel.add(usernameField, gbc);

        // password
        gbc.fill = GridBagConstraints.NONE; // reset fill to none for password label
        gbc.gridx = 0; 
        gbc.gridy = 2; 
        gbc.anchor = GridBagConstraints.EAST;
        loginPanel.add(passwordLabel, gbc);
        gbc.gridx = 1; 
        gbc.gridy = 2; 
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL; // allow password field to fill the space
        loginPanel.add(passwordField, gbc);

        // buttons
        gbc.fill = GridBagConstraints.NONE; // reset fill to none for buttons
        gbc.gridx = 0; 
        gbc.gridy = 3; 
        gbc.anchor = GridBagConstraints.CENTER;
        loginPanel.add(loginButton, gbc);
        gbc.gridx = 1; 
        gbc.gridy = 3; 
        gbc.anchor = GridBagConstraints.CENTER;
        loginPanel.add(exitButton, gbc);

        // last login label
        gbc.gridx = 0; 
        gbc.gridy = 4; 
        gbc.gridwidth = 2; 
        gbc.anchor = GridBagConstraints.CENTER;
        loginPanel.add(lastLoginLabel, gbc);  

        // error message label
        gbc.gridx = 0; 
        gbc.gridy = 5; 
        gbc.gridwidth = 2; 
        gbc.anchor = GridBagConstraints.CENTER;
        loginPanel.add(messageLabel, gbc);

        // wrapper panel to center the login panel inside the frame
        JPanel wrapperPanel = new JPanel(new GridBagLayout());
        wrapperPanel.setBackground(new Color(70, 130, 180)); // Steel Blue
        wrapperPanel.add(loginPanel);
        WindowHelper.apply(this);
        this.setLayout(new BorderLayout());
        this.add(wrapperPanel, BorderLayout.CENTER);
        this.setTitle("Login Page");
        ImageIcon image = new ImageIcon("images/supermarketicon.png");
        this.setIconImage(image.getImage());
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       // this.setSize(800, 600);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        // action listeners
        exitButton.addActionListener(e -> System.exit(0));
        loginButton.addActionListener(e -> loginAction());
        passwordField.addActionListener(e -> loginButton.doClick()); //use enter to login

        // method to scale components depending on the window size
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                scaleComponents();
            }
        });
    }

    // Method to scale components based on the window size
    //here fonts and sizes will be adjusted dynamically
    private void scaleComponents() {
        int panelWidth = loginPanel.getWidth();
        int panelHeight = loginPanel.getHeight();

        // calculate font sizes based on panel dimensions
        int titleFontSize = Math.min(panelWidth / 15, panelHeight / 10);
        int labelFontSize = Math.min(panelWidth / 30, panelHeight / 25);
        int fieldFontSize = Math.min(panelWidth / 40, panelHeight / 30);
        int buttonFontSize = fieldFontSize;

        // title
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, Math.max(16, titleFontSize)));

        // labels
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, labelFontSize)));
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, labelFontSize)));

        // text filed
        int maxFieldWidth = Math.min(panelWidth / 3, 250); 
        int maxFieldHeight = Math.min(panelHeight / 12, 35); 
        usernameField.setPreferredSize(new Dimension(maxFieldWidth, maxFieldHeight));
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, fieldFontSize)));
        passwordField.setPreferredSize(new Dimension(maxFieldWidth, maxFieldHeight));
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, fieldFontSize)));

        //buttons
        int maxButtonWidth = Math.min(panelWidth / 4, 120);
        int maxButtonHeight = Math.min(panelHeight / 12, 35);
        loginButton.setPreferredSize(new Dimension(maxButtonWidth, maxButtonHeight));
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, buttonFontSize)));
        exitButton.setPreferredSize(new Dimension(maxButtonWidth, maxButtonHeight));
        exitButton.setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, buttonFontSize)));

        loginPanel.revalidate(); // ensure layout is updated
        loginPanel.repaint();    // repaint the panel to reflect changes
    }


    private void loginAction() { // a method to handle login action, called inside the action listener for better organization
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter username and password.");
            return; // return to repeate login action
        }

        Connection conn = null;
        java.sql.PreparedStatement pst = null;
        java.sql.ResultSet rs = null;

        try {
            conn = DBconnection.getConnection();
            if (conn == null) {
                messageLabel.setText("Database connection failed.");
                return;
            }
            String query = "SELECT * FROM users WHERE username = ? AND password = ?";
            pst = conn.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);
            rs = pst.executeQuery();
            if (rs.next()) {
                updateLastLogin(username);
                String role = rs.getString("role");

                switch (role.toLowerCase()) {
                    case "cashier": new MainCashierPage(); 
                    break;
                    case "manager": new MainManagerPage(); 
                    break;
                    case "owner": new MainOwnerPage(); 
                    break;
                    default: messageLabel.setForeground(Color.RED);
                             messageLabel.setText("Unknown role: " + role);
                             return;
                }
                this.dispose();
            } else {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Invalid username or password.");
            }
        } catch (Exception ex) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("An error occurred.");
            ex.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } 
            catch (Exception ex) {}
            try { if (pst != null) pst.close(); } 
            catch (Exception ex) {}
            try { if (conn != null) conn.close(); } 
            catch (Exception ex) {}
        }
    }

    private void fetchLastLogin() {
    String username = usernameField.getText().trim();
    if (username.isEmpty()) {
        lastLoginLabel.setVisible(false);
        return;
    }

    Connection conn = null;
    java.sql.PreparedStatement pst = null;
    java.sql.ResultSet rs = null;

    try {
        conn = DBconnection.getConnection();
        if (conn == null) return;

        String query = "SELECT lastlogin FROM users WHERE username = ?";
        pst = conn.prepareStatement(query);
        pst.setString(1, username);
        rs = pst.executeQuery();

        if (rs.next()) {
            String lastLogin = rs.getString("lastlogin");
            lastLoginLabel.setText("Last Login: " + (lastLogin != null ? lastLogin : "Never"));
            lastLoginLabel.setVisible(true);
        } else {
            lastLoginLabel.setVisible(false); // no such username
        }
    } catch (Exception ex) {
        ex.printStackTrace();
    } finally {
        try { if (rs != null) rs.close(); } catch (Exception ex) {}
        try { if (pst != null) pst.close(); } catch (Exception ex) {}
        try { if (conn != null) conn.close(); } catch (Exception ex) {}
    }
}

    private void updateLastLogin(String username) {
    Connection conn = null;
    java.sql.PreparedStatement pst = null;
    try {
        conn = DBconnection.getConnection();
        if (conn == null) return;

        String query = "UPDATE users SET lastlogin = NOW() WHERE username = ?";
        pst = conn.prepareStatement(query);
        pst.setString(1, username);
        pst.executeUpdate();

    } catch (Exception ex) {
        ex.printStackTrace();
    } finally {
        try { if (pst != null) pst.close(); } catch (Exception ex) {}
        try { if (conn != null) conn.close(); } catch (Exception ex) {}
    }
}


    public static void main(String[] args) {
        new Loginpage();
    }
}

