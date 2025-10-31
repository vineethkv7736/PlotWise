package models;

public class PlotImage {
    private int id;
    private int plotId;
    private String imagePath;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPlotId() { return plotId; }
    public void setPlotId(int plotId) { this.plotId = plotId; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}