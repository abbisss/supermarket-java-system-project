import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.*;
import javax.swing.*;

public class MainOwnerPage extends JFrame {
    JLabel welcomelabel;
    JPanel buttonspanel;
    JPanel east_border_panel;
    JPanel west_border_panel;
    JPanel bottom_border_panel;
    JButton managersButton, salesButton, purchasesButton, profitButton, offersButton, LogoutButton;

    public MainOwnerPage() {
        String ownerName = getActiveOwnerUsername(); // get owner username

        welcomelabel = new JLabel("Welcome to supermarket system, " + ownerName + "!", SwingConstants.CENTER);
        buttonspanel = new JPanel();
        east_border_panel = new JPanel();
        west_border_panel = new JPanel();
        bottom_border_panel = new JPanel();

        welcomelabel.setOpaque(true);
        welcomelabel.setBackground(new Color(255, 215, 0)); // Gold
        welcomelabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        bottom_border_panel.setOpaque(true);
        bottom_border_panel.setBackground(new Color(255, 215, 0));

        west_border_panel.setOpaque(true);
        west_border_panel.setBackground(new Color(255, 215, 0));

        east_border_panel.setOpaque(true);
        east_border_panel.setBackground(new Color(255, 215, 0));

        // Buttons
        managersButton = new JButton("Managers");
        managersButton.setBackground(new Color(72, 61, 139)); // Dark Slate Blue
        managersButton.setForeground(Color.WHITE);
        managersButton.addActionListener(e -> {
            new OwnerManagersPage();
            this.dispose();
        });

        salesButton = new JButton("Sales Report");
        salesButton.setBackground(new Color(46, 139, 87)); // Sea Green
        salesButton.setForeground(Color.WHITE);
        salesButton.addActionListener(e -> {
           new OwnerSalesReportPage();
            this.dispose();
        });

        purchasesButton = new JButton("Purchases Report");
        purchasesButton.setBackground(new Color(70, 130, 180)); // Steel Blue
        purchasesButton.setForeground(Color.WHITE);
        purchasesButton.addActionListener(e -> {
           new OwnerPurchasesReportPage();
            this.dispose();
        });

        profitButton = new JButton("Profit Overview");
        profitButton.setBackground(new Color(255, 99, 71)); // Tomato
        profitButton.setForeground(Color.WHITE);
        profitButton.addActionListener(e -> {
            new OwnerProfitReportPage();
            this.dispose();
        });

        offersButton = new JButton("AI Offers");
        offersButton.setBackground(new Color(186, 85, 211)); // Orchid
        offersButton.setForeground(Color.WHITE);
        offersButton.addActionListener(e -> {
            new OwnerAIOffersPage();
            this.dispose();
        });

        LogoutButton = new JButton("Logout");
        LogoutButton.setBackground(new Color(178, 34, 34)); // Firebrick
        LogoutButton.setForeground(Color.WHITE);
        LogoutButton.addActionListener(e -> {
            int response = JOptionPane.showConfirmDialog(this, "Do you really want to Logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (response == JOptionPane.YES_OPTION) {
                new Loginpage();
                this.dispose();
            }
        });

        buttonspanel.setLayout(new GridLayout(6, 1, 10, 1));
        buttonspanel.setOpaque(true);
        buttonspanel.setBackground(new Color(245, 245, 245));

        buttonspanel.add(managersButton);
        buttonspanel.add(salesButton);
        buttonspanel.add(purchasesButton);
        buttonspanel.add(profitButton);
        buttonspanel.add(offersButton);
        buttonspanel.add(LogoutButton);

        WindowHelper.apply(this);
        this.setLayout(new BorderLayout());
        this.add(welcomelabel, BorderLayout.NORTH);
        this.add(buttonspanel, BorderLayout.CENTER);
        this.add(east_border_panel, BorderLayout.EAST);
        this.add(west_border_panel, BorderLayout.WEST);
        this.add(bottom_border_panel, BorderLayout.SOUTH);

    this.setTitle("Owner Main Page");
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                scaleComponents();
            }
        });
    }

    private void scaleComponents() {
        int w = this.getWidth();
        int h = this.getHeight();

        int sideWidth = w / 10;
        int bottomHeight = h / 10;
        int topHeight = h / 8;

        west_border_panel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        east_border_panel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        bottom_border_panel.setPreferredSize(new Dimension(w, bottomHeight));
        welcomelabel.setPreferredSize(new Dimension(w, topHeight));

        int buttonFontSize = Math.max(12, (h - topHeight - bottomHeight) / 25);
        Font buttonFont = new Font("Segoe UI", Font.PLAIN, buttonFontSize);
        managersButton.setFont(buttonFont);
        salesButton.setFont(buttonFont);
        purchasesButton.setFont(buttonFont);
        profitButton.setFont(buttonFont);
        offersButton.setFont(buttonFont);
        LogoutButton.setFont(buttonFont);

        int titleFontSize = Math.max(16, topHeight / 2);
        welcomelabel.setFont(new Font("Segoe UI", Font.BOLD, titleFontSize));

        this.revalidate();
        this.repaint();
    }

    private String getActiveOwnerUsername() {
        String name = "Owner";
        String sql = "SELECT username FROM users WHERE role = 'owner' ORDER BY lastlogin DESC LIMIT 1";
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
