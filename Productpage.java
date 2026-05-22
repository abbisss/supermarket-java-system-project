import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;

public class Productpage extends JFrame {
    JPanel productchoicespanel;
    JLabel titlelabel;
    JLabel mostSoldLabel;
    JPanel east_border_panel;
    JPanel west_border_panel;
    JPanel bottom_border_panel;

    JButton addProductButton;
    JButton editProductButton;
    JButton deleteProductButton;
    JButton searchProductButton;
    JButton backToMainMenuButton;

    public Productpage() {
        // 1rst page products choices panel
        this.setTitle("Products Page");
        
        mostSoldLabel = new JLabel("Most Sold Product Today: ", JLabel.LEFT);
        mostSoldLabel.setText("Most Sold Product Today: " + getMostSoldProductToday());
        mostSoldLabel.setFont(new Font("Arial Black", Font.BOLD, 20));
        mostSoldLabel.setForeground(new Color(255, 255, 0));
        mostSoldLabel.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10)); // Minimal padding
        mostSoldLabel.setOpaque(false); // Keep transparent background


        // title label
        titlelabel = new JLabel("Products Page", JLabel.CENTER);
        titlelabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titlelabel.setBackground(new Color(100, 149, 237)); // Cornflower Blue
        titlelabel.setOpaque(true);
        titlelabel.setPreferredSize(new Dimension(800, 70));
        titlelabel.setHorizontalAlignment(JLabel.CENTER); // to center the title
        titlelabel.setLayout(new BorderLayout());
        titlelabel.add(mostSoldLabel, BorderLayout.WEST);

        // border panels
        east_border_panel = new JPanel();
        east_border_panel.setBackground(new Color(100, 149, 237)); // Cornflower Blue
        east_border_panel.setPreferredSize(new Dimension(100, 530));

        west_border_panel = new JPanel();
        west_border_panel.setBackground(new Color(100, 149, 237)); // Cornflower Blue
        west_border_panel.setPreferredSize(new Dimension(100, 530));

        bottom_border_panel = new JPanel();
        bottom_border_panel.setBackground(new Color(100, 149, 237)); // Cornflower Blue
        bottom_border_panel.setPreferredSize(new Dimension(800, 70));

        // product choices panel
        productchoicespanel = new JPanel();

        // buttons
        addProductButton = new JButton("Add Product");
        addProductButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        addProductButton.setBackground(new Color(72, 201, 176)); // Light Sea Green
        addProductButton.setForeground(Color.WHITE);
        addProductButton.addActionListener(e -> {
            new PAddproductpage();
            this.dispose();
        });


        editProductButton = new JButton("Edit Product");
        editProductButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        editProductButton.setBackground(new Color(255, 193, 7)); // Amber
        editProductButton.setForeground(Color.WHITE);
        editProductButton.addActionListener(e -> {
            new PEditProductPage();
            this.dispose();
        });

        searchProductButton = new JButton("View Stock / Search Product");
        searchProductButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        searchProductButton.setBackground(new Color(52, 152, 219)); // Peter River
        searchProductButton.setForeground(Color.WHITE);
        searchProductButton.addActionListener(e -> {
            new PSearchProductPage();
            this.dispose();
        });

    
        deleteProductButton = new JButton("Delete Product");
        deleteProductButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        deleteProductButton.setBackground(new Color(220, 53, 69)); // Danger Red
        deleteProductButton.setForeground(Color.WHITE);
        deleteProductButton.addActionListener(e -> {
            new PDeleteProductPage();
            this.dispose();
        });

        backToMainMenuButton = new JButton("Back to Main Menu");
        backToMainMenuButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        backToMainMenuButton.setBackground(new Color(108, 117, 125));
        backToMainMenuButton.setForeground(Color.WHITE);
        backToMainMenuButton.addActionListener(e -> {
            new MainCashierPage();
            this.dispose();
        });

        // add buttons to panel
        productchoicespanel.setLayout(new GridLayout(5, 1, 10, 1));
        productchoicespanel.add(addProductButton);
        productchoicespanel.add(editProductButton);
        productchoicespanel.add(searchProductButton);
        productchoicespanel.add(deleteProductButton);
        productchoicespanel.add(backToMainMenuButton);

        // add panels to frame
        this.setLayout(new BorderLayout());
        this.add(titlelabel, BorderLayout.NORTH);
        this.add(productchoicespanel, BorderLayout.CENTER);
        this.add(east_border_panel, BorderLayout.EAST);
        this.add(west_border_panel, BorderLayout.WEST);
        this.add(bottom_border_panel, BorderLayout.SOUTH);

    // set icon and frame properties
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());
      //  this.setSize(800, 600);
        WindowHelper.apply(this);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        
        // component listener to scale components when resizing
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

        // scale border panels
        int sideWidth = w / 10;          // 10% width for east/west
        int bottomHeight = h / 10;       // 10% height for bottom
        int topHeight = h / 8;           // 12.5% height for title label

        west_border_panel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        east_border_panel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        bottom_border_panel.setPreferredSize(new Dimension(w, bottomHeight));
        titlelabel.setPreferredSize(new Dimension(w, topHeight));

        // scale buttons font
        int buttonFontSize = Math.max(12, (h - topHeight - bottomHeight) / 25);
        Font buttonFont = new Font("Segoe UI", Font.PLAIN, buttonFontSize);
        addProductButton.setFont(buttonFont);
        editProductButton.setFont(buttonFont);
        searchProductButton.setFont(buttonFont);
        deleteProductButton.setFont(buttonFont);
        backToMainMenuButton.setFont(buttonFont);

        // scale title label like buttons
        titlelabel.setFont(new Font("Segoe UI", Font.BOLD, buttonFontSize));

        int noteFontSize = Math.max(12, h / 40);
        mostSoldLabel.setFont(new Font("Segoe UI", Font.BOLD, noteFontSize));


        // revalidate and repaint to apply changes
        this.revalidate();
        this.repaint();
    }
    private String getMostSoldProductToday() {
    String mostSold = "None";
    try {
        Connection conn = DBconnection.getConnection();
        String sql = "SELECT ri.productName, SUM(ri.quantity) AS totalQuantity FROM receipt_items ri JOIN receipt r ON ri.receiptID = r.receiptID WHERE DATE(r.receiptDate) = CURDATE() GROUP BY ri.productName ORDER BY totalQuantity DESC LIMIT 1";

        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            mostSold = rs.getString("productName");
        }
        rs.close();
        pst.close();
        conn.close();
    } catch (Exception e) {
        e.printStackTrace();
    }
    return mostSold;
}

}
