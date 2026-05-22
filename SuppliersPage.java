import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.*;

public class SuppliersPage extends JFrame {
    JPanel supplierChoicesPanel;
    JLabel titleLabel;
    JPanel eastBorderPanel;
    JPanel westBorderPanel;
    JPanel bottomBorderPanel;

    JButton viewSuppliersButton;
    JButton addSupplierButton;
    JButton removeSupplierButton;
    JButton addSupplierProductsButton;
    JButton viewSupplierReceiptsButton;
    JButton backToMainMenuButton;

    public SuppliersPage() {
        this.setTitle("Suppliers Page");

        // title label
        titleLabel = new JLabel("Suppliers Page", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setBackground(new Color(123, 104, 238)); // Medium Slate Blue
        titleLabel.setOpaque(true);
        titleLabel.setPreferredSize(new Dimension(800, 70));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);

        // border panels
        eastBorderPanel = new JPanel();
        eastBorderPanel.setBackground(new Color(123, 104, 238));
        eastBorderPanel.setPreferredSize(new Dimension(100, 530));

        westBorderPanel = new JPanel();
        westBorderPanel.setBackground(new Color(123, 104, 238));
        westBorderPanel.setPreferredSize(new Dimension(100, 530));

        bottomBorderPanel = new JPanel();
        bottomBorderPanel.setBackground(new Color(123, 104, 238));
        bottomBorderPanel.setPreferredSize(new Dimension(800, 70));

        // supplier choices panel
        supplierChoicesPanel = new JPanel();

        // buttons
        viewSuppliersButton = new JButton("View Suppliers");
        viewSuppliersButton.setBackground(new Color(72, 201, 176));
        viewSuppliersButton.setForeground(Color.WHITE);
        viewSuppliersButton.addActionListener(e -> {
            new SViewSuppliersPage();
            this.dispose();
        });

        addSupplierButton = new JButton("Add Supplier");
        addSupplierButton.setBackground(new Color(52, 152, 219));
        addSupplierButton.setForeground(Color.WHITE);
        addSupplierButton.addActionListener(e -> {
            new SAddSupplierPage();
            this.dispose();
        });

        removeSupplierButton = new JButton("Delete Supplier");
        removeSupplierButton.setBackground(new Color(220, 53, 69));
        removeSupplierButton.setForeground(Color.WHITE);
        removeSupplierButton.addActionListener(e -> {
            new SDeleteSupplierPage();
            this.dispose();
        });

        addSupplierProductsButton = new JButton("Add Supplier Products");
        addSupplierProductsButton.setBackground(new Color(255, 193, 7));
        addSupplierProductsButton.setForeground(Color.WHITE);
        addSupplierProductsButton.addActionListener(e -> {
            new SAddSupplierProductsPage();
            this.dispose();
        });

        viewSupplierReceiptsButton = new JButton("View Supplier Receipts");
        viewSupplierReceiptsButton.setBackground(new Color(40, 167, 69));
        viewSupplierReceiptsButton.setForeground(Color.WHITE);
        viewSupplierReceiptsButton.addActionListener(e -> {
            new SViewSupplierReceiptsPage();
            this.dispose();
        });

        backToMainMenuButton = new JButton("Back to Main Menu");
        backToMainMenuButton.setBackground(new Color(108, 117, 125));
        backToMainMenuButton.setForeground(Color.WHITE);
        backToMainMenuButton.addActionListener(e -> {
            new MainManagerPage();
            this.dispose();
        });

        // layout for supplier choices
        supplierChoicesPanel.setLayout(new GridLayout(6, 1, 10, 1));
        supplierChoicesPanel.add(viewSuppliersButton);
        supplierChoicesPanel.add(addSupplierButton);
        supplierChoicesPanel.add(removeSupplierButton);
        supplierChoicesPanel.add(addSupplierProductsButton);
        supplierChoicesPanel.add(viewSupplierReceiptsButton);
        supplierChoicesPanel.add(backToMainMenuButton);

        // add panels to frame
        this.setLayout(new BorderLayout());
        this.add(titleLabel, BorderLayout.NORTH);
        this.add(supplierChoicesPanel, BorderLayout.CENTER);
        this.add(eastBorderPanel, BorderLayout.EAST);
        this.add(westBorderPanel, BorderLayout.WEST);
        this.add(bottomBorderPanel, BorderLayout.SOUTH);

    // set icon and frame properties
    ImageIcon image = new ImageIcon("images/supermarketicon.png");
    this.setIconImage(image.getImage());
    WindowHelper.apply(this);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        // resize scaling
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
        viewSuppliersButton.setFont(buttonFont);
        addSupplierButton.setFont(buttonFont);
        removeSupplierButton.setFont(buttonFont);
        addSupplierProductsButton.setFont(buttonFont);
        viewSupplierReceiptsButton.setFont(buttonFont);
        backToMainMenuButton.setFont(buttonFont);

        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, buttonFontSize));

        this.revalidate();
        this.repaint();
    }
}
