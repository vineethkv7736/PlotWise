package admin;

import dao.PlotDAO;
import models.Plot;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class UpdatePlotFrame extends JFrame {
    private final JTextField titleField, addressField, acresField, priceField, statusField, imagePathField;
    private final int plotId;
    private final AdminDashboard dashboard;
    private final dao.PlotDAO dao;
    private Plot existing;

    public UpdatePlotFrame(AdminDashboard dashboard, int plotId) {
        this.dashboard = dashboard;
        this.plotId = plotId;
        this.dao = new dao.PlotDAO();

        setTitle("Update Plot");
        setSize(520,520);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        existing = dao.getPlotById(plotId);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(235,238,243));
        panel.setBorder(new EmptyBorder(20,20,20,20));
        add(panel);

        JLabel titleLabel = new JLabel("UPDATE PLOT", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setBounds(0,10,500,30);
        panel.add(titleLabel);

        int lx=60, fx=220, y=70, gap=45;
        titleField = createTextField(existing.getTitle(), fx, y);
        panel.add(createLabel("TITLE:", lx, y)); panel.add(titleField);

        addressField = createTextField(existing.getAddress(), fx, y+gap);
        panel.add(createLabel("ADDRESS:", lx, y+gap)); panel.add(addressField);

        acresField = createTextField(String.valueOf(existing.getAcres()), fx, y+gap*2);
        panel.add(createLabel("ACRES:", lx, y+gap*2)); panel.add(acresField);

        priceField = createTextField(String.valueOf(existing.getPrice()), fx, y+gap*3);
        panel.add(createLabel("PRICE:", lx, y+gap*3)); panel.add(priceField);

        statusField = createTextField(existing.getStatus(), fx, y+gap*4);
        panel.add(createLabel("STATUS:", lx, y+gap*4)); panel.add(statusField);

        imagePathField = createTextField(existing.getImagePath()!=null?existing.getImagePath():"", fx, y+gap*5);
        imagePathField.setEditable(false);
        panel.add(createLabel("PHOTO:", lx, y+gap*5)); panel.add(imagePathField);

        JButton choose = new JButton("Choose Photo");
        choose.setBounds(fx+170, y+gap*5,120,25);
        panel.add(choose);
        choose.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                imagePathField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JButton save = new JButton("Update Plot");
        save.setBounds(200, y+gap*6+20,120,35);
        panel.add(save);
        save.addActionListener(e -> updatePlot());
    }

    private JLabel createLabel(String t, int x, int y) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        l.setBounds(x,y,140,25);
        return l;
    }

    private JTextField createTextField(String val, int x, int y) {
        JTextField f = new JTextField(val);
        f.setBounds(x,y,160,25);
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createLineBorder(new Color(200,200,200),1,true));
        return f;
    }

    private void updatePlot() {
        try {
            Plot p = new Plot();
            p.setId(plotId);
            p.setTitle(titleField.getText().trim());
            p.setAddress(addressField.getText().trim());
            p.setAcres(Double.parseDouble(acresField.getText().trim()));
            p.setPrice(Double.parseDouble(priceField.getText().trim()));
            p.setStatus(statusField.getText().trim());
            String chosen = imagePathField.getText();
            if (chosen!=null && !chosen.isBlank()) {
                File src = new File(chosen);
                File imagesDir = new File(System.getProperty("user.dir"), "images");
                if (!imagesDir.exists()) imagesDir.mkdirs();
                String destName = System.currentTimeMillis()+"_"+src.getName();
                File dest = new File(imagesDir, destName);
                Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                p.setImagePath("images/"+destName);
            } else {
                p.setImagePath(existing.getImagePath());
            }

            if (dao.updatePlot(p)) {
                JOptionPane.showMessageDialog(this, "Plot updated");
                dashboard.loadPlots("ALL");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error updating plot");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
