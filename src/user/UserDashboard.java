package user;

import dao.PlotDAO;
import dao.PlotImageDAO;
import models.Plot;
import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class UserDashboard extends JFrame {
    private final User user;
    private final JPanel plotPanel;
    private final JTextField searchField;
    private final JCheckBox chkChennai, chkCoimbatore, chkMadurai;
    private List<Plot> allPlots;

    public UserDashboard(User user) {
        this.user = user;

        setTitle("User Dashboard - " + user.getFullName());
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(235, 238, 243));

        // ===== Top Bar =====
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel welcome = new JLabel("Welcome, " + user.getFullName());
        welcome.setFont(new Font("Arial", Font.BOLD, 18));

        JButton historyBtn = createButton("Purchase History");
        JButton logoutBtn = createButton("Logout");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        btnPanel.setOpaque(false);
        btnPanel.add(historyBtn);
        btnPanel.add(logoutBtn);

        topPanel.add(welcome, BorderLayout.WEST);
        topPanel.add(btnPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ===== Search + Filter Bar =====
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        filterPanel.setBackground(new Color(245, 247, 250));
        filterPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));

        searchField = new JTextField(20);
        JButton searchBtn = createButton("Search");
        chkChennai = new JCheckBox("Chennai");
        chkCoimbatore = new JCheckBox("Coimbatore");
        chkMadurai = new JCheckBox("Madurai");

        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(searchBtn);
        filterPanel.add(new JLabel("Filter by Place:"));
        filterPanel.add(chkChennai);
        filterPanel.add(chkCoimbatore);
        filterPanel.add(chkMadurai);

        add(filterPanel, BorderLayout.SOUTH);

        // ===== Plot Panel =====
        plotPanel = new JPanel(new GridLayout(0, 3, 15, 15));
        plotPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        plotPanel.setBackground(new Color(235, 238, 243));

        JScrollPane scrollPane = new JScrollPane(plotPanel);
        scrollPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // ===== Actions =====
        historyBtn.addActionListener(e -> new PurchaseHistoryFrame(user).setVisible(true));
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        searchBtn.addActionListener(e -> filterPlots());
        chkChennai.addActionListener(e -> filterPlots());
        chkCoimbatore.addActionListener(e -> filterPlots());
        chkMadurai.addActionListener(e -> filterPlots());

        loadPlots();
        setVisible(true);
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true));
        btn.setPreferredSize(new Dimension(150, 35));
        return btn;
    }

    private void loadPlots() {
        PlotDAO dao = new PlotDAO();
        allPlots = dao.getAllPlots();
        allPlots.sort(Comparator.comparing(p -> p.getStatus().equalsIgnoreCase("SOLD") ? 1 : 0));
        displayPlots(allPlots);
    }

    public void refreshPlots() {
        SwingUtilities.invokeLater(this::loadPlots);
    }

    private void filterPlots() {
        String searchText = searchField.getText().toLowerCase().trim();
        boolean filterChennai = chkChennai.isSelected();
        boolean filterCoimbatore = chkCoimbatore.isSelected();
        boolean filterMadurai = chkMadurai.isSelected();

        List<Plot> filtered = allPlots.stream()
                .filter(p -> (p.getTitle().toLowerCase().contains(searchText)
                        || p.getAddress().toLowerCase().contains(searchText)))
                .filter(p -> {
                    if (!filterChennai && !filterCoimbatore && !filterMadurai) return true;
                    String addr = p.getAddress().toLowerCase();
                    return (filterChennai && addr.contains("chennai"))
                            || (filterCoimbatore && addr.contains("coimbatore"))
                            || (filterMadurai && addr.contains("madurai"));
                })
                .collect(Collectors.toList());

        displayPlots(filtered);
    }

    private void displayPlots(List<Plot> plots) {
        plotPanel.removeAll();
        if (plots.isEmpty()) {
            JLabel noResults = new JLabel("No plots found.", SwingConstants.CENTER);
            noResults.setFont(new Font("Arial", Font.ITALIC, 16));
            noResults.setForeground(Color.GRAY);
            plotPanel.add(noResults);
        } else {
            for (Plot p : plots) {
                plotPanel.add(createPlotCard(p));
            }
        }
        plotPanel.revalidate();
        plotPanel.repaint();
    }

    private JPanel createPlotCard(Plot p) {
        PlotImageDAO imgDAO = new PlotImageDAO();
        List<String> imgs = imgDAO.getImagesByPlot(p.getId());
        String thumb = imgs.isEmpty() ? p.getImagePath() : imgs.get(0);

        ImageIcon icon = loadAndScaleImage(thumb, 240, 120);

        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(260, 240));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(8, 8, 8, 8)
        ));

        JLabel imgLabel = new JLabel(icon != null ? icon : new ImageIcon(), SwingConstants.CENTER);
        imgLabel.setText(icon == null ? "No Image" : "");
        card.add(imgLabel, BorderLayout.NORTH);

        JPanel info = new JPanel(new GridLayout(0, 1));
        info.setBackground(Color.WHITE);
        info.add(new JLabel(p.getTitle(), SwingConstants.CENTER));
        info.add(new JLabel("Acres: " + p.getAcres(), SwingConstants.CENTER));
        info.add(new JLabel("₹" + p.getPrice(), SwingConstants.CENTER));
        info.add(new JLabel("Status: " + p.getStatus(), SwingConstants.CENTER));

        JButton viewBtn = new JButton("View Details");
        viewBtn.addActionListener(e -> new PlotDetailFrame(p, user, this).setVisible(true));
        info.add(viewBtn);

        card.add(info, BorderLayout.SOUTH);
        return card;
    }

    private ImageIcon loadAndScaleImage(String relPath, int w, int h) {
        try {
            if (relPath == null || relPath.isBlank()) return null;
            File f = new File(System.getProperty("user.dir"), relPath);
            if (!f.exists()) return null;
            Image img = new ImageIcon(f.getAbsolutePath()).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}