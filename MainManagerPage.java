import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.*;
import javax.swing.*;

public class MainManagerPage extends JFrame {
    JLabel welcomelabel;
    JPanel buttonspanel;
    JPanel east_border_panel;
    JPanel west_border_panel;
    JPanel bottom_border_panel;
    JButton cashiersButton;
    JButton recieptsButton, suppliersButton;
    JButton productsButton;
    JButton LogoutButton;

    public MainManagerPage() {
        
        String managerName = getActiveManagerUsername(); // get manager username

        welcomelabel = new JLabel("Welcome to supermarket system, " + managerName + "!", SwingConstants.CENTER);
        buttonspanel = new JPanel();
        east_border_panel = new JPanel();
        west_border_panel = new JPanel();
        bottom_border_panel = new JPanel();

        welcomelabel.setOpaque(true);
        welcomelabel.setBackground(new Color(224, 232, 0));
        welcomelabel.setFont(new Font("Segoe UI", Font.BOLD, 19));

        bottom_border_panel.setOpaque(true);
        bottom_border_panel.setBackground(new Color(224, 232, 0)); 

        west_border_panel.setOpaque(true);
        west_border_panel.setBackground(new Color(224, 232, 0)); 

        east_border_panel.setOpaque(true);
        east_border_panel.setBackground(new Color(224, 232, 0)); 

        cashiersButton = new JButton("Cashiers");
        cashiersButton.setBackground(new Color(70, 130, 180)); // Steel Blue
        cashiersButton.setForeground(Color.WHITE);
        cashiersButton.addActionListener(e -> {
            new ManagerCashiersPage();
            this.dispose();
        });

        suppliersButton = new JButton("Suppliers");
        suppliersButton.setBackground(new Color(123, 104, 238)); 
        suppliersButton.setForeground(Color.WHITE);
        suppliersButton.addActionListener(e->{
            new SuppliersPage();
            this.dispose();
        });

        recieptsButton = new JButton("Reciepts");
        recieptsButton.setBackground(new Color(60, 179, 113)); // Medium Sea Green
        recieptsButton.setForeground(Color.WHITE);
        recieptsButton.addActionListener(e -> {
            try {
                new ManagerReceiptsPage();
            } catch (SQLException ex) {
            }
            this.dispose();
        });

        productsButton = new JButton("Products");
        productsButton.setBackground(new Color(255, 140, 0)); // Dark Orange
        productsButton.setForeground(Color.WHITE);
        productsButton.addActionListener(e -> {
            new ManagerProductsPage();
            this.dispose();
        });

        LogoutButton = new JButton("Logout");
        LogoutButton.setBackground(new Color(178, 34, 34)); // Firebrick
        LogoutButton.setForeground(Color.WHITE);
        LogoutButton.addActionListener(e -> { //logout action
            int response = JOptionPane.showConfirmDialog(this, "Do you really want to Logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (response == JOptionPane.YES_OPTION) {
                new Loginpage();
                this.dispose();
            }
        });
        
        buttonspanel.setLayout(new GridLayout(5, 1, 10, 1));
        buttonspanel.setOpaque(true);
        buttonspanel.setBackground(new Color(245, 245, 245)); // Light Gray

        buttonspanel.add(cashiersButton);
        buttonspanel.add(suppliersButton);
        buttonspanel.add(recieptsButton);
        buttonspanel.add(productsButton);
        buttonspanel.add(LogoutButton);
        
        WindowHelper.apply(this);
        this.setLayout(new BorderLayout());
        this.add(welcomelabel, BorderLayout.NORTH);
        this.add(buttonspanel, BorderLayout.CENTER);
        this.add(east_border_panel, BorderLayout.EAST);
        this.add(west_border_panel, BorderLayout.WEST);
        this.add(bottom_border_panel, BorderLayout.SOUTH);

    this.setTitle("Manager Main Page");
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        // action listener for scaling components
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                scaleComponents();
            }
        });
    }

    // function to scale components based on window size
       private void scaleComponents() {
        int w = this.getWidth();
        int h = this.getHeight();

        // scale border panels
        int sideWidth = w / 10;          
        int bottomHeight = h / 10;       
        int topHeight = h / 8;           

        west_border_panel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        east_border_panel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        bottom_border_panel.setPreferredSize(new Dimension(w, bottomHeight));
        welcomelabel.setPreferredSize(new Dimension(w, topHeight));

        // scale buttons
        int buttonFontSize = Math.max(12, (h - topHeight - bottomHeight) / 25);
        Font buttonFont = new Font("Segoe UI", Font.PLAIN, buttonFontSize);
        cashiersButton.setFont(buttonFont);
        suppliersButton.setFont(buttonFont);
        recieptsButton.setFont(buttonFont);
        productsButton.setFont(buttonFont);
        LogoutButton.setFont(buttonFont);

        // scale welcome label
        int titleFontSize = Math.max(16, topHeight / 2);
        welcomelabel.setFont(new Font("Segoe UI", Font.BOLD, titleFontSize));

        // revalidate and repaint to apply changes
        this.revalidate();
        this.repaint();
    }

    // get latest manager username from db
    private String getActiveManagerUsername() {
        String name = "Manager";
        String sql = "SELECT username FROM users WHERE role = 'manager' ORDER BY lastlogin DESC LIMIT 1";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                name = rs.getString("username");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return name;
    }
}