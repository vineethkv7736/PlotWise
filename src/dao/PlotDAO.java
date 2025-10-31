package dao;

import models.Plot;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlotDAO {

    public List<Plot> getAvailablePlots() {
        List<Plot> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM plots WHERE status='AVAILABLE'");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Plot p = new Plot();
                p.setId(rs.getInt("id"));
                p.setTitle(rs.getString("title"));
                p.setAddress(rs.getString("address"));
                p.setAcres(rs.getDouble("acres"));
                p.setPrice(rs.getDouble("price"));
                p.setStatus(rs.getString("status"));
                p.setOwnerName(rs.getString("owner_name"));
                p.setOwnerPhone(rs.getString("owner_phone"));
                p.setOwnerEmail(rs.getString("owner_email"));
                p.setImagePath(rs.getString("image_path"));
                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
//        public List<Plot> getAllPlots() {
//        List<Plot> list = new ArrayList<>();
//        try (Connection con = DBConnection.getConnection()) {
//            PreparedStatement ps = con.prepareStatement("SELECT * FROM plots");
//            ResultSet rs = ps.executeQuery();
//            while (rs.next()) {
//                Plot p = new Plot();
//                p.setId(rs.getInt("id"));
//                p.setTitle(rs.getString("title"));
//                p.setAddress(rs.getString("address"));
//                p.setAcres(rs.getDouble("acres"));
//                p.setPrice(rs.getDouble("price"));
//                p.setStatus(rs.getString("status"));
//                p.setImagePath(rs.getString("image_path"));
//                list.add(p);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return list;
//    }
//        
        public List<Plot> getAllPlots() {
    List<Plot> list = new ArrayList<>();
    try (Connection con = DBConnection.getConnection()) {
        String sql = "SELECT * FROM plots ORDER BY status DESC";
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Plot p = new Plot();
            p.setId(rs.getInt("id"));
            p.setTitle(rs.getString("title"));
            p.setAddress(rs.getString("address"));
            p.setAcres(rs.getDouble("acres"));
            p.setPrice(rs.getDouble("price"));
            p.setStatus(rs.getString("status"));
            p.setOwnerName(rs.getString("owner_name"));
            p.setOwnerPhone(rs.getString("owner_phone"));
            p.setOwnerEmail(rs.getString("owner_email"));
            p.setImagePath(rs.getString("image_path"));
            list.add(p);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return list;
}

    public List<Plot> getPlotsByStatus(String status) {
        List<Plot> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM plots WHERE status=?");
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Plot p = new Plot();
                p.setId(rs.getInt("id"));
                p.setTitle(rs.getString("title"));
                p.setAddress(rs.getString("address"));
                p.setAcres(rs.getDouble("acres"));
                p.setPrice(rs.getDouble("price"));
                p.setStatus(rs.getString("status"));
                p.setImagePath(rs.getString("image_path"));
                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

   public int addPlot(Plot p) {
    int newId = -1;
    String sql = "INSERT INTO plots (title, address, acres, price, owner_name, owner_phone, owner_email, status, image_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setString(1, p.getTitle());
        ps.setString(2, p.getAddress());
        ps.setDouble(3, p.getAcres());
        ps.setDouble(4, p.getPrice());
        ps.setString(5, p.getOwnerName());
        ps.setString(6, p.getOwnerPhone());
        ps.setString(7, p.getOwnerEmail());
        ps.setString(8, p.getStatus());
        ps.setString(9, p.getImagePath());

        int rows = ps.executeUpdate();
        if (rows > 0) {
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) newId = rs.getInt(1);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
    return newId;
}

    public boolean updatePlot(Plot p) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "UPDATE plots SET title=?, address=?, acres=?, price=?, status=?, owner_name=?, owner_phone=?, owner_email=?, image_path=? WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, p.getTitle());
            ps.setString(2, p.getAddress());
            ps.setDouble(3, p.getAcres());
            ps.setDouble(4, p.getPrice());
            ps.setString(5, p.getStatus());
            ps.setString(6, p.getOwnerName());
            ps.setString(7, p.getOwnerPhone());
            ps.setString(8, p.getOwnerEmail());
            ps.setString(9, p.getImagePath());
            ps.setInt(10, p.getId()); 
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
}

    public boolean deletePlot(int id) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM plots WHERE id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Plot getPlotById(int id) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM plots WHERE id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Plot p = new Plot();
                p.setId(rs.getInt("id"));
                p.setTitle(rs.getString("title"));
                p.setAddress(rs.getString("address"));
                p.setAcres(rs.getDouble("acres"));
                p.setPrice(rs.getDouble("price"));
                p.setStatus(rs.getString("status"));
                p.setImagePath(rs.getString("image_path"));
                return p;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean markPlotSold(int id) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("UPDATE plots SET status='SOLD' WHERE id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // ✅ Get the last inserted plot ID (for linking images)
public int getLastInsertedPlotId() {
    int id = -1;
    try (Connection con = DBConnection.getConnection();
         Statement st = con.createStatement();
         ResultSet rs = st.executeQuery("SELECT LAST_INSERT_ID() AS id")) {
        if (rs.next()) id = rs.getInt("id");
    } catch (Exception e) {
        e.printStackTrace();
    }
    return id;
}

// ✅ Save all image paths for a given plot (used in AddPlotFrame)
public void savePlotImages(int plotId, java.util.List<String> imagePaths) {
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
    
}

