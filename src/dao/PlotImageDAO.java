package dao;

import models.PlotImage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlotImageDAO {

    public void saveImages(int plotId, List<String> imagePaths) {
        String sql = "INSERT INTO plot_images (plot_id, image_path) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (String path : imagePaths) {
                ps.setInt(1, plotId);
                ps.setString(2, path);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<String> getImagesByPlot(int plotId) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT image_path FROM plot_images WHERE plot_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plotId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString("image_path"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}