import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

public class OwnerSalesReportPage extends JFrame {

    private SalesHistogramPanel histogramPanel;
    private JLabel titleLabel;
    private JPanel eastBorderPanel, westBorderPanel, bottomBorderPanel;
    private JButton backButton;

    public OwnerSalesReportPage() {
        setTitle("Owner - Monthly Sales Report");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        WindowHelper.apply(this);
        setLocationRelativeTo(null);

    // Logo
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    setIconImage(image.getImage());

        // Top title
        titleLabel = new JLabel("Monthly Sales Report", SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(255, 215, 0)); // Gold
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));

        // Border panels
        eastBorderPanel = new JPanel();
        westBorderPanel = new JPanel();
        bottomBorderPanel = new JPanel();
        eastBorderPanel.setBackground(new Color(255, 215, 0));
        westBorderPanel.setBackground(new Color(255, 215, 0));
        bottomBorderPanel.setBackground(new Color(255, 215, 0));

        // Back button
        backButton = new JButton("Back");
        backButton.setBackground(new Color(178, 34, 34));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backButton.addActionListener(e -> {
            new MainOwnerPage();
            dispose();
        });
        bottomBorderPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        bottomBorderPanel.add(backButton);

        // Histogram
        Map<Integer, Double> monthSales = getMonthlySalesData();
        histogramPanel = new SalesHistogramPanel(monthSales);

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

    private Map<Integer, Double> getMonthlySalesData() {
        Map<Integer, Double> monthSales = new HashMap<>();
        for (int i = 1; i <= 12; i++) monthSales.put(i, 0.0);

        String sql = "SELECT totalAmount, receiptDate FROM receipt";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                double amount = rs.getDouble("totalAmount");
                String dateStr = rs.getString("receiptDate");
                LocalDate date = LocalDate.parse(dateStr.substring(0, 10), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                int month = date.getMonthValue();
                monthSales.put(month, monthSales.get(month) + amount);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return monthSales;
    }
}

// Custom panel to draw histogram with responsive design
class SalesHistogramPanel extends JPanel {

    private Map<Integer, Double> monthSales;

    public SalesHistogramPanel(Map<Integer, Double> monthSales) {
        this.monthSales = monthSales;
        setBackground(new Color(245, 245, 245)); // light grey background
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (monthSales == null || monthSales.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int padding = Math.max(50, width / 30);
        int labelPadding = Math.max(30, height / 20);

        double maxSales = monthSales.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);

        int barWidth = Math.max(20, (width - 2 * padding) / 12);
        int i = 0;

        // Draw Y-axis and X-axis
        g2.setColor(Color.BLACK);
        g2.drawLine(padding, padding, padding, height - padding); // y-axis
        g2.drawLine(padding, height - padding, width - padding, height - padding); // x-axis

        // Y-axis label
        g2.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, height / 40)));
        g2.drawString("Sales ($)", padding - 50, padding - 10);

        // Y-axis ticks and values
        int numYLabels = 6;
        for (int j = 0; j <= numYLabels; j++) {
            int y = height - padding - (j * (height - 2 * padding - labelPadding) / numYLabels);
            g2.drawLine(padding - 5, y, padding + 5, y);
            double val = j * maxSales / numYLabels;
            g2.drawString(String.format("%.2f", val), padding - 50, y + 5);
        }

        // Draw bars and labels
for (int month = 1; month <= 12; month++) {
    double value = monthSales.get(month);
    int barHeight = (int) ((value / maxSales) * (height - 2 * padding - labelPadding));
    int x = padding + i * barWidth;
    int y = height - padding - barHeight;

    // Gradient bar
    GradientPaint gp = new GradientPaint(x, y, new Color(72, 61, 139),
            x, height - padding, new Color(123, 104, 238));
    g2.setPaint(gp);
    g2.fillRect(x, y, barWidth - 5, barHeight);

    g2.setColor(Color.BLACK);
    g2.drawRect(x, y, barWidth - 5, barHeight);

    // Month label BELOW X-axis
    String monthName = LocalDate.of(2025, month, 1).getMonth().name().substring(0, 3);
    g2.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(10, barWidth / 3)));
    g2.setColor(Color.BLACK);
    int labelY = height - padding + labelPadding - 5; // below x-axis
    g2.drawString(monthName, x + (barWidth - 5) / 4, labelY);

    // Sales value above bar (centered)
    String salesStr = String.format("%.2f", value);
    FontMetrics fm = g2.getFontMetrics(); // get current font metrics
    int strWidth = fm.stringWidth(salesStr); // width of the text
    int strX = x + (barWidth - 5)/2 - strWidth/2; // center text above bar
    int strY = y - 5; // slightly above bar
    g2.drawString(salesStr, strX, strY);


    i++;
}

        }
    }
