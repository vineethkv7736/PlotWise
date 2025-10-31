package user;

import dao.PlotDAO;
import dao.PlotImageDAO;
import dao.PurchaseDAO;
import models.Plot;
import models.Purchase;
import models.User;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

public class PlotDetailFrame extends JFrame {
    private final Plot plot;
    private final User user;
    private final UserDashboard dashboard;
    private JLabel imgLbl;
    private List<String> images;
    private int current = 0;

    public PlotDetailFrame(Plot plot, User user, UserDashboard dashboard) {
        this.plot = plot;
        this.user = user;
        this.dashboard = dashboard;
        setTitle("Plot - " + plot.getTitle());
        setSize(420, 580);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(235, 238, 243));

        JLabel header = new JLabel("PLOT DETAILS", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 18));
        header.setBounds(0, 10, 420, 30);
        add(header);

        PlotImageDAO imgDAO = new PlotImageDAO();
        images = imgDAO.getImagesByPlot(plot.getId());
        if (images.isEmpty() && plot.getImagePath() != null) {
            images = java.util.List.of(plot.getImagePath());
        }

        imgLbl = new JLabel("", SwingConstants.CENTER);
        imgLbl.setBounds(30, 50, 360, 180);
        add(imgLbl);
        updateImage();

        JButton prev = new JButton("<");
        JButton next = new JButton(">");
        prev.setBounds(30, 240, 60, 25);
        next.setBounds(330, 240, 60, 25);
        add(prev);
        add(next);
        prev.addActionListener(e -> showPrev());
        next.addActionListener(e -> showNext());

        int lx = 30, vx = 200, y = 280, gap = 35;
        addLabel("TITLE:", plot.getTitle(), lx, vx, y);
        addLabel("ADDRESS:", plot.getAddress(), lx, vx, y + gap);
        addLabel("ACRES:", String.valueOf(plot.getAcres()), lx, vx, y + gap * 2);
        addLabel("PRICE:", "₹" + plot.getPrice(), lx, vx, y + gap * 3);
        addLabel("STATUS:", plot.getStatus(), lx, vx, y + gap * 4);

        JButton confirm = new JButton("Confirm Purchase");
        confirm.setBounds(110, y + gap * 5 + 10, 200, 35);
        add(confirm);
        confirm.setEnabled(!"SOLD".equalsIgnoreCase(plot.getStatus()));
        confirm.addActionListener(e -> showOwnerConfirmation());

        JButton close = new JButton("Close");
        close.setBounds(110, y + gap * 5 + 55, 200, 30);
        add(close);
        close.addActionListener(e -> dispose());
    }

    private void showPrev() {
        if (images.isEmpty()) return;
        current = (current - 1 + images.size()) % images.size();
        updateImage();
    }

    private void showNext() {
        if (images.isEmpty()) return;
        current = (current + 1) % images.size();
        updateImage();
    }

    private void updateImage() {
        if (images.isEmpty()) {
            imgLbl.setText("No Image");
            imgLbl.setIcon(null);
            return;
        }
        String path = images.get(current);
        ImageIcon img = loadAndScaleImage(path, 360, 180);
        imgLbl.setIcon(img);
        imgLbl.setText("");
    }

    private ImageIcon loadAndScaleImage(String relPath, int w, int h) {
        try {
            if (relPath == null) return null;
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

    private void addLabel(String label, String value, int lx, int vx, int y) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        l.setBounds(lx, y, 150, 25);
        add(l);
        JLabel v = new JLabel(value);
        v.setFont(new Font("Arial", Font.PLAIN, 13));
        v.setBounds(vx, y, 180, 25);
        add(v);
    }

    private void showOwnerConfirmation() {
        String msg = "<html><b>Owner Details:</b><br><br>" +
                "Name: " + plot.getOwnerName() + "<br>" +
                "Phone: " + plot.getOwnerPhone() + "<br>" +
                "Email: " + plot.getOwnerEmail() + "<br><br>Proceed?</html>";
        int choice = JOptionPane.showConfirmDialog(this, msg, "Confirm Purchase", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) recordPurchase();
    }

    private void recordPurchase() {
        if (!"AVAILABLE".equalsIgnoreCase(plot.getStatus())) {
            JOptionPane.showMessageDialog(this, "Plot not available");
            return;
        }

        Purchase p = new Purchase();
        p.setUserId(user.getId());
        p.setPlotId(plot.getId());
        p.setPricePaid(plot.getPrice());
        p.setPurchasedAt(Timestamp.valueOf(LocalDateTime.now()));

        boolean ok = new PurchaseDAO().recordPurchase(p);
        if (ok) {
            new PlotDAO().markPlotSold(plot.getId());
            JOptionPane.showMessageDialog(this, "Purchase confirmed!");
            dashboard.refreshPlots();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error saving purchase");
        }
    }
}