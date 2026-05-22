import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class OwnerAIOffersPage extends JFrame {

    JLabel titleLabel;
    JPanel buttonPanel, eastBorderPanel, westBorderPanel, bottomBorderPanel, centerPanel;
    JButton generateButton, backButton;
    JTextArea offerArea;
    JProgressBar progressBar;

    public OwnerAIOffersPage() {
        titleLabel = new JLabel("Supermarket AI Offers", SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(72, 209, 204));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));

        eastBorderPanel = new JPanel();
        westBorderPanel = new JPanel();
        bottomBorderPanel = new JPanel();
        eastBorderPanel.setBackground(new Color(175, 238, 238));
        westBorderPanel.setBackground(new Color(175, 238, 238));
        bottomBorderPanel.setBackground(new Color(175, 238, 238));

        centerPanel = new JPanel(new BorderLayout());
        offerArea = new JTextArea();
        offerArea.setEditable(false);
        offerArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
        offerArea.setLineWrap(true);
        offerArea.setWrapStyleWord(true);
        offerArea.setText("Click 'Generate New AI-like Offer' to create clear promotional offers for your customers.");
        centerPanel.add(new JScrollPane(offerArea), BorderLayout.CENTER);

        progressBar = new JProgressBar();
        progressBar.setVisible(false);
        centerPanel.add(progressBar, BorderLayout.SOUTH);

        generateButton = new JButton("Generate New AI Offer");
        generateButton.setBackground(new Color(0, 128, 128));
        generateButton.setForeground(Color.WHITE);
        generateButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        generateButton.addActionListener(e -> generateOffers());

        backButton = new JButton("Back");
        backButton.setBackground(new Color(255, 140, 0));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        backButton.addActionListener(e -> {
            new MainOwnerPage();
            dispose();
        });

        buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(175, 238, 238));
        buttonPanel.add(generateButton);
        buttonPanel.add(backButton);

        bottomBorderPanel.setLayout(new BorderLayout());
        bottomBorderPanel.add(buttonPanel, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(titleLabel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(eastBorderPanel, BorderLayout.EAST);
        add(westBorderPanel, BorderLayout.WEST);
        add(bottomBorderPanel, BorderLayout.SOUTH);

        eastBorderPanel.setPreferredSize(new Dimension(20, 0));
        westBorderPanel.setPreferredSize(new Dimension(20, 0));
        bottomBorderPanel.setPreferredSize(new Dimension(0, 70));
        titleLabel.setPreferredSize(new Dimension(0, 60));

        setTitle("Owner - AI Offers");
        ImageIcon image = new ImageIcon("images/supermarketicon.png");
        this.setIconImage(image.getImage());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        WindowHelper.apply(this);
        setLocationRelativeTo(null);
        setVisible(true);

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

        westBorderPanel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        eastBorderPanel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        bottomBorderPanel.setPreferredSize(new Dimension(w, bottomHeight));
        titleLabel.setPreferredSize(new Dimension(w, topHeight));

        int buttonFontSize = Math.max(12, (h - topHeight - bottomHeight) / 25);
        Font buttonFont = new Font("Segoe UI", Font.PLAIN, buttonFontSize);
        generateButton.setFont(buttonFont);
        backButton.setFont(buttonFont);

        int titleFontSize = Math.max(16, topHeight / 2);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, titleFontSize));

        this.revalidate();
        this.repaint();
    }

    private void generateOffers() {
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        generateButton.setEnabled(false);
        offerArea.setText("Generating AI offers...");

        new Thread(() -> {
            Map<String, Integer> salesData = getSalesData();
            String result = buildCustomerFriendlyOffers(salesData);

            SwingUtilities.invokeLater(() -> {
                offerArea.setText(result);
                progressBar.setVisible(false);
                generateButton.setEnabled(true);
            });
        }).start();
    }

    private Map<String, Integer> getSalesData() {
        Map<String, Integer> sales = new LinkedHashMap<>();
        Connection conn = null;
        try {
            conn = DBconnection.getConnection();
            if (conn != null) {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                    "SELECT productName, SUM(quantity) as totalSold FROM receipt_items GROUP BY productName ORDER BY totalSold DESC"
                );
                while (rs.next()) {
                    sales.put(rs.getString("productName"), rs.getInt("totalSold"));
                }
            } else {
                sales = sampleSalesData();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sales = sampleSalesData();
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        }
        return sales;
    }

    private Map<String, Integer> sampleSalesData() {
        Map<String, Integer> sample = new LinkedHashMap<>();
        sample.put("pencil", 105);
        sample.put("carrots", 40);
        sample.put("koosa", 54);
        sample.put("tomato", 38);
        sample.put("notebook", 43);
        return sample;
    }

    private String buildCustomerFriendlyOffers(Map<String, Integer> salesData) {
        StringBuilder sb = new StringBuilder();
        sb.append("🔥 WEEKLY PROMOTIONAL OFFERS 🔥\n");
        sb.append("================================\n\n");

        for (Map.Entry<String, Integer> entry : salesData.entrySet()) {
            String product = entry.getKey();
            int sold = entry.getValue();
            String offer;

            // Decide discount based on sold quantity
            if (sold >= 50) offer = "Buy 10+, get 25% off";
            else if (sold >= 30) offer = "Buy 5+, get 15% off";
            else if (sold >= 15) offer = "Buy 3+, get 10% off";
            else offer = "Buy 2, get 5% off";

            sb.append(product).append(" - ").append(offer).append(" (Sold: ").append(sold).append(")\n");
        }

        sb.append("\n🛒 Hurry! Offers valid until Sunday.\n");
        sb.append("Visit our store for more amazing deals!\n");

        return sb.toString();
    }
}
