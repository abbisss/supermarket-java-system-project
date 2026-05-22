import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.*;
import javax.swing.*;

public class MainCashierPage extends JFrame {
    JLabel welcomelabel;
    JPanel buttonspanel;
    JPanel east_border_panel;
    JPanel west_border_panel;
    JPanel bottom_border_panel;
    JButton productsButton;
    JButton cartButton;
    JButton recieptButton;
    JButton LogoutButton;

    public MainCashierPage() {
        
        String cashierName = getActiveCashierUsername(); // get cashier username

        welcomelabel = new JLabel("Welcome to supermarket system, " + cashierName + "!", SwingConstants.CENTER);
        buttonspanel = new JPanel();
        east_border_panel = new JPanel();
        west_border_panel = new JPanel();
        bottom_border_panel = new JPanel();

        welcomelabel.setOpaque(true);
        welcomelabel.setBackground(new Color(70, 130, 180)); 
        welcomelabel.setFont(new Font("Segoe UI", Font.BOLD, 19));

        bottom_border_panel.setOpaque(true);
        bottom_border_panel.setBackground(new Color(70, 130, 180)); 

        west_border_panel.setOpaque(true);
        west_border_panel.setBackground(new Color(70, 130, 180)); 

        east_border_panel.setOpaque(true);
        east_border_panel.setBackground(new Color(70, 130, 180)); 

        productsButton = new JButton("Products");
        productsButton.setBackground(new Color(100, 149, 237)); 
        productsButton.setForeground(Color.WHITE);

        cartButton = new JButton("Cart");
        cartButton.setBackground(new Color(60, 179, 113)); 
        cartButton.setForeground(Color.WHITE);

        recieptButton = new JButton("Reciepts");
        recieptButton.setBackground(new Color(255, 165, 0)); 
        recieptButton.setForeground(Color.WHITE);
        recieptButton.addActionListener(e->{
            
            try {
                new ReceiptsPage();
            } catch (SQLException e1) {
                e1.printStackTrace();
            }
            this.dispose();
        });


        LogoutButton = new JButton("Logout");
        LogoutButton.setBackground(new Color(220, 20, 60)); 
        LogoutButton.setForeground(Color.WHITE);
        LogoutButton.addActionListener(e -> { //logout action
            int response = JOptionPane.showConfirmDialog(this, "Do you really want to Logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (response == JOptionPane.YES_OPTION) {
                new Loginpage();
                this.dispose();
            }
        });
        
        buttonspanel.setLayout(new GridLayout(4, 1, 10, 1));
        buttonspanel.setOpaque(true);
        buttonspanel.setBackground(new Color(240, 248, 255)); 

        buttonspanel.add(productsButton);
        buttonspanel.add(cartButton);
        buttonspanel.add(recieptButton);
        buttonspanel.add(LogoutButton);
        
        WindowHelper.apply(this);
        this.setLayout(new BorderLayout());
        this.add(welcomelabel, BorderLayout.NORTH);
        this.add(buttonspanel, BorderLayout.CENTER);
        this.add(east_border_panel, BorderLayout.EAST);
        this.add(west_border_panel, BorderLayout.WEST);
        this.add(bottom_border_panel, BorderLayout.SOUTH);

        this.setTitle("Cashier Main Page");
        ImageIcon image = new ImageIcon("images/supermarketicon.png");
        this.setIconImage(image.getImage());
     //   this.setSize(800, 600);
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
        
        // action listeners for buttons
        productsButton.addActionListener(e -> {
            
            new Productpage();
            this.dispose();
        });

        cartButton.addActionListener(e -> {
            
            try {
                new Cartpage();
            } catch (SQLException ex) {
            }
            this.dispose();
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
        productsButton.setFont(buttonFont);
        cartButton.setFont(buttonFont);
        recieptButton.setFont(buttonFont);
        LogoutButton.setFont(buttonFont);

        // scale welcome label
        int titleFontSize = Math.max(16, topHeight / 2);
        welcomelabel.setFont(new Font("Segoe UI", Font.BOLD, titleFontSize));

        // revalidate and repaint to apply changes
        this.revalidate();
        this.repaint();
    }

    // get latest cashier username from db
    private String getActiveCashierUsername() {
        String name = "Cashier";
        String sql = "SELECT username FROM users WHERE role = 'cashier' ORDER BY lastlogin DESC LIMIT 1";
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
