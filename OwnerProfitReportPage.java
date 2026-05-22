import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

public class OwnerProfitReportPage extends JFrame {

    private ProfitPiePanel piePanel;
    private JLabel titleLabel, yearLabel;
    private JPanel eastBorderPanel, westBorderPanel, bottomBorderPanel;
    private JButton backButton;

    public OwnerProfitReportPage() {
        setTitle("Owner - Monthly Profit Report");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        WindowHelper.apply(this);
        setLocationRelativeTo(null);

        // Logo
        ImageIcon image = new ImageIcon("images/supermarketicon.png");
        setIconImage(image.getImage());

        // Top title
        titleLabel = new JLabel("Monthly Profit Report", SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(173, 216, 230)); // light blue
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
        backButton.setBackground(new Color(34, 139, 34));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backButton.addActionListener(e -> {
            new MainOwnerPage();
            dispose();
        });
        bottomBorderPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

        // Profit data
        Map<Integer, Double> monthProfit = getMonthlyProfitData();
        double totalYearProfit = monthProfit.values().stream().mapToDouble(Double::doubleValue).sum();

        // Year label with total profit
        yearLabel = new JLabel("Year: " + LocalDate.now().getYear() + "   |   Total Profit: $" + String.format("%.2f", totalYearProfit), SwingConstants.CENTER);
        yearLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        bottomBorderPanel.add(backButton);
        bottomBorderPanel.add(yearLabel);

        // Pie chart panel
        piePanel = new ProfitPiePanel(monthProfit);

        setLayout(new BorderLayout());
        add(titleLabel, BorderLayout.NORTH);
        add(piePanel, BorderLayout.CENTER);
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
        yearLabel.setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, bottomHeight / 3)));

        piePanel.revalidate();
        piePanel.repaint();
    }

    private Map<Integer, Double> getMonthlyProfitData() {
        Map<Integer, Double> salesMap = new HashMap<>();
        Map<Integer, Double> purchaseMap = new HashMap<>();
        Map<Integer, Double> profitMap = new HashMap<>();

        for (int i = 1; i <= 12; i++) {
            salesMap.put(i, 0.0);
            purchaseMap.put(i, 0.0);
        }

        // Sales data
        String salesSQL = "SELECT totalAmount, receiptDate FROM receipt";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(salesSQL);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                double amount = rs.getDouble("totalAmount");
                String dateStr = rs.getString("receiptDate");
                LocalDate date = LocalDate.parse(dateStr.substring(0, 10), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                int month = date.getMonthValue();
                salesMap.put(month, salesMap.get(month) + amount);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Purchases data
        String purchaseSQL = "SELECT totalAmount, orderDate FROM supply_order";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(purchaseSQL);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                double amount = rs.getDouble("totalAmount");
                String dateStr = rs.getString("orderDate");
                LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                int month = date.getMonthValue();
                purchaseMap.put(month, purchaseMap.get(month) + amount);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Profit = sales - purchases
        for (int i = 1; i <= 12; i++) {
            double profit = salesMap.get(i) - purchaseMap.get(i);
            profitMap.put(i, profit); // keep all months
        }

        return profitMap;
    }

}

class ProfitPiePanel extends JPanel {

    private Map<Integer, Double> profitMap;
    private Color[] sliceColors;

    public ProfitPiePanel(Map<Integer, Double> profitMap) {
        this.profitMap = profitMap;
        setBackground(new Color(224, 255, 255));

        sliceColors = new Color[]{
                new Color(255, 0, 0),      new Color(0, 128, 0),      new Color(0, 0, 255),
                new Color(255, 165, 0),    new Color(128, 0, 128),    new Color(0, 255, 255),
                new Color(255, 192, 203),  new Color(128, 128, 0),    new Color(0, 128, 128),
                new Color(255, 255, 0),    new Color(139, 69, 19),    new Color(75, 0, 130)
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (profitMap == null || profitMap.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int size = Math.min(width, height) - 100;
        int x = (width - size) / 2;
        int y = (height - size) / 2;

        double totalAbsProfit = profitMap.values().stream().mapToDouble(Math::abs).sum();
        if (totalAbsProfit == 0) totalAbsProfit = 1;

        double startAngle = 0;

        for (int month = 1; month <= 12; month++) {
            double value = profitMap.getOrDefault(month, 0.0);
            double angle = (Math.abs(value) / totalAbsProfit) * 360;

            // Draw slice only if value != 0
            if (value != 0) {
                g2.setColor(sliceColors[month - 1]);
                g2.fillArc(x, y, size, size, (int) startAngle, (int) angle);
            }

            // Draw number inside slice if value != 0
            if (value != 0) {
                double midAngle = Math.toRadians(startAngle + angle / 2);
                int centerX = x + size / 2;
                int centerY = y + size / 2;
                int r = size / 3;
                int numX = centerX + (int) (r * Math.cos(midAngle));
                int numY = centerY - (int) (r * Math.sin(midAngle));
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.drawString("$" + String.format("%.2f", value), numX - 15, numY + 5);
            }

            startAngle += angle;
        }

        // Draw legend for all months
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        int legendX = x;
        int legendY = y + size + 20;
        for (int month = 1; month <= 12; month++) {
            g2.setColor(sliceColors[month - 1]);
            g2.fillRect(legendX, legendY, 15, 15);
            g2.setColor(Color.BLACK);
            String monthName = LocalDate.of(2025, month, 1).getMonth().name().substring(0, 3);
            g2.drawString(monthName, legendX + 20, legendY + 12);
            legendX += 60;
        }
    }
}

