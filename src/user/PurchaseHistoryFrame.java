package user;

import dao.PurchaseDAO;
import models.Purchase;
import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.List;

public class PurchaseHistoryFrame extends JFrame {
    private final JPanel historyPanel;
    private final User user;

    public PurchaseHistoryFrame(User user) {
        this.user = user;

        setTitle("Purchase History - " + user.getFullName());
        setSize(900, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(235, 238, 243));

        // ===== Top bar =====
        JLabel title = new JLabel("Your Purchase History", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBorder(new EmptyBorder(15, 0, 10, 0));
        title.setForeground(new Color(30, 30, 30));
        add(title, BorderLayout.NORTH);

        // ===== Scrollable Panel =====
        historyPanel = new JPanel(new GridLayout(0, 3, 15, 15)); // 3 columns
        historyPanel.setBackground(new Color(235, 238, 243));
        historyPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(historyPanel);
        scrollPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        loadHistory();
        setVisible(true);
    }

    private void loadHistory() {
        historyPanel.removeAll();
        PurchaseDAO dao = new PurchaseDAO();
        List<Purchase> list = dao.getPurchasesByUser(user.getId());

        if (list.isEmpty()) {
            JLabel noData = new JLabel("No purchases found.", SwingConstants.CENTER);
            noData.setFont(new Font("Arial", Font.ITALIC, 16));
            noData.setForeground(Color.GRAY);
            historyPanel.add(noData);
        } else {
            for (Purchase p : list) {
                JPanel card = createPurchaseCard(p);
                historyPanel.add(card);
            }
        }

        historyPanel.revalidate();
        historyPanel.repaint();
    }

    private JPanel createPurchaseCard(Purchase purchase) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(260, 280));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(8, 8, 8, 8)
        ));

        // === Image ===
        ImageIcon imgIcon = loadAndScaleImage(purchase.getImagePath(), 240, 120);
        JLabel imgLabel = new JLabel();
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        if (imgIcon != null) {
            imgLabel.setIcon(imgIcon);
        } else {
            imgLabel.setText("No Image");
            imgLabel.setForeground(Color.GRAY);
            imgLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        }
        card.add(imgLabel, BorderLayout.NORTH);

        // === Info section ===
        JPanel infoPanel = new JPanel(new GridLayout(0, 1, 2, 2));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel titleLbl = new JLabel(purchase.getPlotTitle(), SwingConstants.CENTER);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 14));
        infoPanel.add(titleLbl);

        infoPanel.add(new JLabel("Price Paid: ₹" + purchase.getPricePaid(), SwingConstants.CENTER));
        infoPanel.add(new JLabel("Date: " + purchase.getPurchasedAt(), SwingConstants.CENTER));
        infoPanel.add(new JLabel("Owner: " + purchase.getOwnerName(), SwingConstants.CENTER));
        infoPanel.add(new JLabel("Phone: " + (purchase.getOwnerContact() != null ? purchase.getOwnerContact() : "N/A"), SwingConstants.CENTER));

        card.add(infoPanel, BorderLayout.CENTER);

        return card;
    }

    private ImageIcon loadAndScaleImage(String relPath, int w, int h) {
        try {
            if (relPath == null || relPath.isBlank()) return null;
            File f = new File(System.getProperty("user.dir"), relPath);
            if (!f.exists()) return null;
            ImageIcon icon = new ImageIcon(f.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}