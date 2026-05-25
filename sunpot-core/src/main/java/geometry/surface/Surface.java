package geometry.surface;

import geometry.point.SurfacePoint;

import java.util.ArrayList;
import java.util.List;

public class Surface {

    // private fields -----------------------------------------------------------
    private int id; // suface_geometry.id
    private int thematicId; // thematic surface, city object
    private int buildingRootId; // building_root_id, city object
    private SurfaceType surfaceType;
    private double azimut;
    private double zenit;
    private double area;
    private String textureCoordinatesWKT;
    private List<SurfacePoint> points = new ArrayList<>();

    // constructor --------------------------------------------------------------

    /**
     * @param id          surface geometry id of the surface
     * @param thematicId  city object id of the thematic_surface, this id belongs to
     * @param buildingId  root id of the building, this surfaces belongs to
     * @param surfaceType Type (WallSurface|RoffSurface) of the surface
     * @param azimut      orientation of the surface in rad
     * @param zenit       inclination of the surface in rad
     * @param area        square meter area of the surface
     */
    public Surface(int id, int thematicId, int buildingId,
                   SurfaceType surfaceType, double azimut, double zenit, double area) {
        super();
        this.id = id;
        this.setThematicId(thematicId);
        this.buildingRootId = buildingId;
        this.surfaceType = surfaceType;
        this.azimut = azimut;
        this.zenit = zenit;
        this.area = area;
    }

    // public methods -----------------------------------------------------------
    @Override
    public String toString() {
        return String.format(
          "Surface [id=%s, thematicId=%s, buildingRootId=%s, surfaceType=%s, azimut=%s, zenit=%s, area=%s]",
          id, thematicId, buildingRootId, surfaceType, azimut, zenit, area);
    }

    public String getPointsAsString() {
        String format = "\t %5d [%12.3f | %12.3f | %6.3f]\n";

        StringBuilder stb = new StringBuilder();
        stb.append("\n");
        for (SurfacePoint pt : points) {
            stb.append(String.format(format, pt.getId(), pt.getX(), pt.getY(),
              pt.getZ()));
        }
        return stb.toString();
    }

    // getter -------------------------------------------------------------------
    public int getId() {
        return id;
    }

    public int getThematicId() {
        return thematicId;
    }

    public int getBuildingRootId() {
        return buildingRootId;
    }

    public SurfaceType getSurfaceType() {
        return surfaceType;
    }

    public double getAzimut() {
        return azimut;
    }

    public double getZenit() {
        return zenit;
    }

    public double getArea() {
        return area;
    }

    public List<SurfacePoint> getPoints() {
        return points;
    }

    public String getTextureCoordinatesWKT() {
        return textureCoordinatesWKT;
    }

    // setter -------------------------------------------------------------------
    public void setId(int id) {
        this.id = id;
    }

    public void setThematicId(int thematicId) {
        this.thematicId = thematicId;
    }

    public void setBuildingRootId(int buildingRootId) {
        this.buildingRootId = buildingRootId;
    }

    public void setSurfaceType(SurfaceType surfaceType) {
        this.surfaceType = surfaceType;
    }

    public void setAzimut(double azimut) {
        this.azimut = azimut;
    }

    public void setZenit(double zenit) {
        this.zenit = zenit;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public void setPoints(List<SurfacePoint> points) {
        this.points = points;
    }

    public void setTextureCoordinatesWKT(String textureCoordinatesWKT) {
        this.textureCoordinatesWKT = textureCoordinatesWKT;
    }
}
