package admin;

import dao.PlotDAO;
import dao.PlotImageDAO;
import models.Plot;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Collections;

public class AddPlotFrame extends JFrame {
    private final JTextField titleField, addressField, acresField, priceField, ownerNameField, ownerPhoneField, ownerEmailField;
    private final PlotDAO dao;
    private final AdminDashboard dashboard;
    private final DefaultListModel<String> imageListModel = new DefaultListModel<>();
    private final JList<String> imageList = new JList<>(imageListModel);

    public AddPlotFrame(AdminDashboard dashboard) {
        this.dashboard = dashboard;
        this.dao = new PlotDAO();

        setTitle("Add New Plot");
        setSize(520, 650);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(235, 238, 243));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(panel);

        JLabel titleLabel = new JLabel("ADD NEW PLOT", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setBounds(0, 10, 500, 30);
        panel.add(titleLabel);

        int lx = 60, fx = 220, y = 70, gap = 45;

        titleField = addField(panel, "TITLE:", lx, fx, y);
        addressField = addField(panel, "ADDRESS:", lx, fx, y + gap);
        acresField = addField(panel, "ACRES:", lx, fx, y + gap * 2);
        priceField = addField(panel, "PRICE:", lx, fx, y + gap * 3);
        ownerNameField = addField(panel, "OWNER NAME:", lx, fx, y + gap * 4);
        ownerPhoneField = addField(panel, "OWNER PHONE:", lx, fx, y + gap * 5);
        ownerEmailField = addField(panel, "OWNER EMAIL:", lx, fx, y + gap * 6);

        JLabel l8 = new JLabel("PLOT IMAGES:");
        l8.setFont(new Font("Arial", Font.BOLD, 13));
        l8.setBounds(lx, y + gap * 7, 140, 25);
        panel.add(l8);

        JButton uploadBtn = new JButton("Upload Images");
        uploadBtn.setBounds(fx, y + gap * 7, 160, 25);
        panel.add(uploadBtn);
        uploadBtn.addActionListener(e -> chooseImages());

        JScrollPane imgScroll = new JScrollPane(imageList);
        imgScroll.setBounds(fx, y + gap * 8, 160, 60);
        panel.add(imgScroll);

        JButton save = new JButton("Save Plot");
        save.setBounds(200, y + gap * 9 + 20, 120, 35);
        panel.add(save);
        save.addActionListener(e -> savePlot());
    }

    private JTextField addField(JPanel panel, String label, int lx, int fx, int y) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        l.setBounds(lx, y, 140, 25);
        panel.add(l);
        JTextField f = new JTextField();
        f.setBounds(fx, y, 160, 25);
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true));
        panel.add(f);
        return f;
    }

    private void chooseImages() {
        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File[] files = chooser.getSelectedFiles();
            for (File f : files) {
                try {
                    File destDir = new File(System.getProperty("user.dir"), "images");
                    if (!destDir.exists()) destDir.mkdirs();
                    String destPath = "images/" + System.currentTimeMillis() + "_" + f.getName();
                    File destFile = new File(destPath);
                    Files.copy(f.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    imageListModel.addElement(destPath);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    private void savePlot() {
        try {
            Plot p = new Plot();
            p.setTitle(titleField.getText().trim());
            p.setAddress(addressField.getText().trim());
            p.setAcres(Double.parseDouble(acresField.getText().trim()));
            p.setPrice(Double.parseDouble(priceField.getText().trim()));
            p.setOwnerName(ownerNameField.getText().trim());
            p.setOwnerPhone(ownerPhoneField.getText().trim());
            p.setOwnerEmail(ownerEmailField.getText().trim());
            p.setStatus("AVAILABLE");

            if (!imageListModel.isEmpty()) p.setImagePath(imageListModel.get(0));

            int newPlotId = dao.addPlot(p);
            if (newPlotId > 0) {
                new PlotImageDAO().saveImages(newPlotId, Collections.list(imageListModel.elements()));
                JOptionPane.showMessageDialog(this, "Plot added successfully!");
                dashboard.loadPlots("ALL");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error adding plot.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving plot: " + ex.getMessage());
        }
    }
}