import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

public class OwnerPurchasesReportPage extends JFrame {

    private PurchasesHistogramPanel histogramPanel;
    private JLabel titleLabel;
    private JPanel eastBorderPanel, westBorderPanel, bottomBorderPanel;
    private JButton backButton;

    public OwnerPurchasesReportPage() {
        setTitle("Owner - Monthly Purchases Report");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        WindowHelper.apply(this);
        setLocationRelativeTo(null);

        // Logo
        ImageIcon image = new ImageIcon("images/supermarketicon.png");

        // Top title
        titleLabel = new JLabel("Monthly Purchases Report", SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(173, 216, 230)); // Light Blue
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));

        // Border panels
        eastBorderPanel = new JPanel();
        westBorderPanel = new JPanel();
        bottomBorderPanel = new JPanel();
        eastBorderPanel.setBackground(new Color(173, 216, 230));
        westBorderPanel.setBackground(new Color(173, 216, 230));
        bottomBorderPanel.setBackground(new Color(173, 216, 230));

        // Back button
        backButton = new JButton("Back");
        backButton.setBackground(new Color(70, 130, 180)); // Steel Blue
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backButton.addActionListener(e -> {
            new MainOwnerPage();
            dispose();
        });
        bottomBorderPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        bottomBorderPanel.add(backButton);

        // Histogram
        Map<Integer, Double> monthPurchases = getMonthlyPurchasesData();
        histogramPanel = new PurchasesHistogramPanel(monthPurchases);

        setLayout(new BorderLayout());
        add(titleLabel, BorderLayout.NORTH);
        add(histogramPanel, BorderLayout.CENTER);
        add(eastBorderPanel, BorderLayout.EAST);
        add(westBorderPanel, BorderLayout.WEST);
        add(bottomBorderPanel, BorderLayout.SOUTH);

        // Responsive scaling
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                scaleComponents();
            }
        });

        setVisible(true);
    }

    private void scaleComponents() {
        int w = getWidth();
        int h = getHeight();

        int sideWidth = w / 20;
        int bottomHeight = h / 12;
        int topHeight = h / 8;

        eastBorderPanel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        westBorderPanel.setPreferredSize(new Dimension(sideWidth, h - topHeight - bottomHeight));
        bottomBorderPanel.setPreferredSize(new Dimension(w, bottomHeight));
        titleLabel.setPreferredSize(new Dimension(w, topHeight));

        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, Math.max(16, topHeight / 3)));
        backButton.setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, bottomHeight / 3)));

        histogramPanel.revalidate();
        histogramPanel.repaint();
    }

    private Map<Integer, Double> getMonthlyPurchasesData() {
        Map<Integer, Double> monthPurchases = new HashMap<>();
        for (int i = 1; i <= 12; i++) monthPurchases.put(i, 0.0);

        String sql = "SELECT totalAmount, orderDate FROM supply_order";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                double amount = rs.getDouble("totalAmount");
                String dateStr = rs.getString("orderDate");
                LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                int month = date.getMonthValue();
                monthPurchases.put(month, monthPurchases.get(month) + amount);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return monthPurchases;
    }

}

// Custom panel to draw histogram with responsive design
class PurchasesHistogramPanel extends JPanel {

    private Map<Integer, Double> monthPurchases;

    public PurchasesHistogramPanel(Map<Integer, Double> monthPurchases) {
        this.monthPurchases = monthPurchases;
        setBackground(new Color(225, 245, 254)); // Very light blue
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (monthPurchases == null || monthPurchases.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int padding = Math.max(70, width / 30);
        int labelPadding = Math.max(30, height / 20);

        double maxPurchase = monthPurchases.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);

        int barWidth = Math.max(20, (width - 2 * padding) / 12);
        int i = 0;

        // Draw axes
        g2.setColor(Color.BLACK);
        g2.drawLine(padding, padding, padding, height - padding); // y-axis
        g2.drawLine(padding, height - padding, width - padding, height - padding); // x-axis

        // Y-axis label
        g2.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, height / 40)));
        g2.drawString("Purchases ($)", padding - 60, padding - 10);

        // Y-axis ticks and values
        int numYLabels = 6;
        for (int j = 0; j <= numYLabels; j++) {
            int y = height - padding - (j * (height - 2 * padding - labelPadding) / numYLabels);
            g2.drawLine(padding - 5, y, padding + 5, y);
            double val = j * maxPurchase / numYLabels;
            g2.drawString(String.format("%.2f", val), padding - 60, y + 5);
        }

        // Draw bars and labels
        for (int month = 1; month <= 12; month++) {
            double value = monthPurchases.get(month);
            int barHeight = (int) ((value / maxPurchase) * (height - 2 * padding - labelPadding));
            int x = padding + i * barWidth;
            int y = height - padding - barHeight;

            // Gradient bar in light blue
            GradientPaint gp = new GradientPaint(x, y, new Color(135, 206, 250), // Light Sky Blue
                    x, height - padding, new Color(70, 130, 180)); // Steel Blue
            g2.setPaint(gp);
            g2.fillRect(x, y, barWidth - 5, barHeight);

            g2.setColor(Color.BLACK);
            g2.drawRect(x, y, barWidth - 5, barHeight);

            // Month label below x-axis
            String monthName = LocalDate.of(2025, month, 1).getMonth().name().substring(0, 3);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(10, barWidth / 3)));
            g2.setColor(Color.BLACK);
            int labelY = height - padding + labelPadding - 5;
            g2.drawString(monthName, x + (barWidth - 5) / 2 - g2.getFontMetrics().stringWidth(monthName)/2, labelY);

            // Purchase value above bar (centered)
            String purchaseStr = String.format("%.2f", value);
            FontMetrics fm = g2.getFontMetrics();
            int strWidth = fm.stringWidth(purchaseStr);
            int strX = x + (barWidth - 5)/2 - strWidth/2;
            int strY = y - 5;
            g2.drawString(purchaseStr, strX, strY);

            i++;
        }
    }
}

