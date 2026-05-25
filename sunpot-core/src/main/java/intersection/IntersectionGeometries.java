package intersection;

import com.sun.j3d.utils.geometry.GeometryInfo;
import com.sun.javafx.geom.Vec3d;
import config.ShadowingFeature;
import config.ShadowingFeatureType;
import config.SunpotConfig;
import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import geometry.BBox;
import octree.Indices;
import octree.Octree;
import octree.OctreeConfig;
import org.citydb.api.log.LogLevel;
import org.postgis.*;
import tiling.TileContainer;
import util.ErrorHandler;
import util.FilePath;
import util.NumberFormatUtil;
import util.Timer;
import util.log.MemoryLogUtil;
import util.log.SunPotLogger;

import javax.media.j3d.GeometryArray;
import javax.vecmath.Point3d;
import javax.vecmath.Point3f;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class IntersectionGeometries {

    // constants ----------------------------------------------------------------
    private final SunPotLogger spl = SunPotLogger.getInstance();

    // private fields -----------------------------------------------------------
    private SunpotConfig sunpotConfig;
    private TileContainer tileContainer;
    private Map<ShadowingFeatureType, ArrayList<Triangle>> mapTriangles;
    private Map<ShadowingFeatureType, BBox> mapBboxTotalArea;
    private Indices indices;
    private Map<ShadowingFeatureType, Octree> mapOctree;


    // constructor --------------------------------------------------------------
    public IntersectionGeometries(TileContainer tileContainer) {
        this.tileContainer = tileContainer;
    }

    public IntersectionGeometries(SunpotConfig sunpotConfig, TileContainer tileContainer) {
        this.sunpotConfig = sunpotConfig;
        this.tileContainer = tileContainer;
        mapTriangles = new HashMap<>(sunpotConfig.getShadowingFeatureTypes().size());
        mapBboxTotalArea = new HashMap<>(sunpotConfig.getShadowingFeatureTypes().size());
    }

    // public methods -----------------------------------------------------------

    public void readIntersectionGeometries(Connection con, ShadowingFeature shadowingFeature) throws Error {
        PGbox2d bbox_intersection = tileContainer.getIntersectionTile().getBbox().getPGbox2d();
        PGbox2d bbox_dgm = tileContainer.getDgmTile().getBbox().getPGbox2d();

        if (shadowingFeature.getType() == ShadowingFeatureType.LoD2WallRoof) {
            readIntersectionGeometriesBldg(con, bbox_intersection);
        }

        if (shadowingFeature
          .getType() == ShadowingFeatureType.LoD2BuildingInstallation) {
            readIntersectionGeometriesBldgInst(con, bbox_intersection);
        }

        if (shadowingFeature
          .getType() == ShadowingFeatureType.LoD2BldgMultiSurface) {
            readIntersectionGeometriesBldgLod2MultiSurface(con, bbox_intersection);
        }

        if (shadowingFeature
          .getType() == ShadowingFeatureType.LoD2SolitaryVegetationObject) {
            readIntersectionGeometriesSolitaryVegetationObjects(con, bbox_intersection);
        }

        if (shadowingFeature
          .getType() == ShadowingFeatureType.LoD2GenericCityObjectBrep) {

            try {
                readIntersectionGeometriesGenericCityObjects(con, bbox_intersection,
                  shadowingFeature);
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e,
                  SQLReader.readSQLFile(FilePath.GET_LOD2_GenericCityObjectBrep, DBSchemaName.MASTER_SCHEMA_NAME));
            }
        }

        if (shadowingFeature.getType() == ShadowingFeatureType.TIN) {
            try {
                readIntersectionGeometriesTin(con, bbox_intersection, shadowingFeature);
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e,
                  SQLReader.readSQLFile(FilePath.GET_Tin_Relief_Tile, DBSchemaName.MASTER_SCHEMA_NAME));
            }
        }

        if (shadowingFeature.getType() == ShadowingFeatureType.DGM) {

            try {
                readIntersectionGeometriesTinDGM(con, bbox_intersection, bbox_dgm,
                  shadowingFeature);
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e,
                  SQLReader.readSQLFile(FilePath.GET_DGM_Tile, DBSchemaName.getInstance().dbSchemaName()));
            }
        }

        if (shadowingFeature.getType() == ShadowingFeatureType.Bridge) {
            readIntersectionGeometriesBridge(con, bbox_intersection);
        }

        if (shadowingFeature.getType() == ShadowingFeatureType.LoD1BldgSolid) {
            readIntersectionGeometriesBldgLod1Solid(con, bbox_intersection);
        }
    }

    // private methods ----------------------------------------------------------

    /**
     * Read IntersectionGeometries from DB.
     *
     * @param con
     * @param rs
     * @return Number of triangles read
     */
    private int readIntersectionGeometries(Connection con, ResultSet rs, ShadowingFeatureType type) throws Error {

        ArrayList<Triangle> trianglesTemp = getArrayListTriangle(type);
        BBox bboxTemp = getBBoxMaxArea(type);

        try {
            while (rs.next()) {

                PGgeometry geom = (PGgeometry) rs.getObject(1);
                int surface_id = rs.getInt(2);
                PGbox2d bbox = (PGbox2d) rs.getObject(3);

                // system)

                double originX = bbox.getLLB().x;
                double originY = bbox.getLLB().y;

                if (geom.getGeoType() == Geometry.POLYGON) {
                    //
                    Polygon pl = (Polygon) geom.getGeometry();
                    // __________________________________________________________________
                    // INTERIOR RING(S) -----
                    // of [x] where x is the number of polygon points - 1 -----
                    // the triangulation! -----
                    // __________________________________________________________________

                    if (pl.numRings() == 1) {
                        // if-clause

                        // TODO egde or vertex?

                        // count on polygon/linear ring)
                        int[] stripCount = new int[1];
                        stripCount[0] = pl.numPoints() - 1;

                        // hole have an exterior but no interior ring
                        Point3f[] points = new Point3f[pl.numPoints() - 1];
                        // GeometryInfo no double !

                        for (int p = 0; p < pl.numPoints() - 1; p++) {
                            Point3f polygonPoint = new Point3f(
                              (float) (pl.getPoint(p).x - originX),
                              (float) (pl.getPoint(p).y - originY),
                              (float) pl.getPoint(p).z);
                            // need to cast to float (GeometryInfo)
                            points[p] = polygonPoint;
                        }

                        GeometryInfo ginfo = new GeometryInfo(GeometryInfo.POLYGON_ARRAY);

                        // Set geometry infos for GeometryInfo here
                        ginfo.setCoordinates(points);
                        ginfo.setStripCounts(stripCount);

                        // Wieso? Ringcout ist doch bereits bekannt hier?
                        // w-> entspricht wharsch stripcount
                        int outerRingCount = ginfo.getStripCounts()[0];

                        // GeometryInfo.TRIANGLE_ARRAY
                        ginfo.convertToIndexedTriangles();

                        // http://postgis.net/docs/ST_ForceRHR.html

                        int[] indexes = ginfo.getCoordinateIndices();
                        byte[] edges = {0, 1, 1, 2, 2, 0};
                        boolean hasFound = false;
                        boolean reverseIndexes = false;

                        for (int i = 0; !hasFound && i < indexes.length; i += 3) {
                            // skip degenerated triangles
                            if (indexes[i] == indexes[i + 1]
                              || indexes[i + 1] == indexes[i + 2]
                              || indexes[i] == indexes[i + 2]) {
                                continue;
                            }

                            // find the first edge on the exterior ring
                            for (int j = 0; j < edges.length; j += 2) {
                                int first = i + edges[j];
                                int second = i + edges[j + 1];

                                if (indexes[first] < outerRingCount
                                  && indexes[second] < outerRingCount
                                  && Math.abs(indexes[first] - indexes[second]) == 1) {
                                    hasFound = true;
                                    if (indexes[first] > indexes[second]) {
                                        reverseIndexes = true;
                                    }

                                    break;
                                }
                            }
                        }
                        if (reverseIndexes) {
                            int[] tmp = new int[indexes.length];
                            int j = 0;
                            for (int i = 0; i < indexes.length; i += 3) {
                                tmp[j++] = indexes[i + 2];
                                tmp[j++] = indexes[i + 1];
                                tmp[j++] = indexes[i];
                            }

                            indexes = tmp;
                        }

                        // Save coordinates in a GeometryArray
                        GeometryArray gArray = ginfo.getGeometryArray();

                        try {
                            for (int i = 0; i < indexes.length / 3; i++) {
                                Point3d coordPoint = new Point3d();
                                Point3d coordPoint1 = new Point3d();
                                Point3d coordPoint2 = new Point3d();
                                double tmp1, tmp2;
                                // ------------------------------------------------------------
                                // read triangle points
                                // ------------------------------------------------------------
                                gArray.getCoordinate(3 * i, coordPoint);
                                // First triangle point
                                tmp1 = coordPoint.x + originX;
                                tmp2 = coordPoint.y + originY;
                                coordPoint.setX((tmp1));
                                // Translate back to original position (x)
                                coordPoint.setY((tmp2));
                                // Translate back to original position (y)
                                // ------------------------------------------------------------
                                gArray.getCoordinate(3 * i + 1, coordPoint1);
                                // Second triangle point
                                tmp1 = coordPoint1.x + originX;
                                tmp2 = coordPoint1.y + originY;
                                coordPoint1.setX((tmp1));
                                // Translate back to original position (x)
                                coordPoint1.setY((tmp2));
                                // Translate back to original position (y)
                                // ------------------------------------------------------------
                                gArray.getCoordinate(3 * i + 2, coordPoint2);
                                // Third triangle point
                                tmp1 = coordPoint2.x + originX;
                                tmp2 = coordPoint2.y + originY;
                                coordPoint2.setX((tmp1));
                                // Translate back to original position (x)
                                coordPoint2.setY((tmp2));
                                // Translate back to original position (y)
                                // ------------------------------------------------------------
                                // IntersectionGeometry class
                                Vec3d v0 = new Vec3d(coordPoint.x, coordPoint.y,
                                  coordPoint.z);
                                Vec3d v1 = new Vec3d(coordPoint1.x, coordPoint1.y,
                                  coordPoint1.z);
                                Vec3d v2 = new Vec3d(coordPoint2.x, coordPoint2.y,
                                  coordPoint2.z);

                                Triangle ig = new Triangle(surface_id, v0, v1, v2, type);
                                bboxTemp.updateBBox(ig.getBbox());
                                trianglesTemp.add(ig);
                                // ------------------------------------------------------------
                            }
                        } catch (Exception e) {
                            spl.log(LogLevel.ERROR,
                              "Defective polygon / ArrayIndexOutOfBounds?!", e);
                        }
                    } // ________________________________________________________________
                    else {
                        // count on polygon/linear ring)
                        int[] stripCount = new int[pl.numRings()];
                        // ----------------------------------------------------
                        // Strip Count
                        for (int i = 0; i < pl.numRings(); i++) {
                            stripCount[i] = pl.getRing(i).numGeoms() - 1;
                        }
                        // ----------------------------------------------------
                        // ContourCount
                        int[] cCount = {pl.numRings()};
                        //
                        Point3f[] points = new Point3f[pl.numPoints() - pl.numRings()];
                        int counter = 0;
                        for (int j = 0; j < pl.numRings(); j++) {
                            for (int p = 0; p < pl.getRing(j).numPoints() - 1; p++) {
                                Point3f polygonPoint = new Point3f(
                                  (float) (pl.getRing(j).getPoint(p).x - originX),
                                  (float) (pl.getRing(j).getPoint(p).y - originY),
                                  (float) pl.getRing(j).getPoint(p).z);
                                // need to cast to float (GeometryInfo)
                                points[counter] = polygonPoint;
                                counter = counter + 1;
                            }
                        }
                        // Initialize new GeometryInfo object
                        GeometryInfo ginfo = new GeometryInfo(GeometryInfo.POLYGON_ARRAY);

                        // Set geometry infos for GeometryInfo here
                        ginfo.setCoordinates(points);
                        ginfo.setStripCounts(stripCount);
                        ginfo.setContourCounts(cCount);
                        int outerRingCount = ginfo.getStripCounts()[0];

                        // GeometryInfo.TRIANGLE_ARRAY
                        ginfo.convertToIndexedTriangles();

                        int[] indexes = ginfo.getCoordinateIndices();
                        byte[] edges = {0, 1, 1, 2, 2, 0};
                        boolean hasFound = false;
                        boolean reverseIndexes = false;

                        for (int i = 0; !hasFound && i < indexes.length; i += 3) {
                            // skip degenerated triangles
                            if (indexes[i] == indexes[i + 1]
                              || indexes[i + 1] == indexes[i + 2]
                              || indexes[i] == indexes[i + 2]) {
                                continue;
                            }

                            // find the first edge on the exterior ring
                            for (int j = 0; j < edges.length; j += 2) {
                                int first = i + edges[j];
                                int second = i + edges[j + 1];

                                if (indexes[first] < outerRingCount
                                  && indexes[second] < outerRingCount
                                  && Math.abs(indexes[first] - indexes[second]) == 1) {
                                    hasFound = true;
                                    if (indexes[first] > indexes[second]) {
                                        reverseIndexes = true;
                                    }

                                    break;
                                }
                            }
                        }
                        if (reverseIndexes) {
                            int[] tmp = new int[indexes.length];
                            int j = 0;
                            for (int i = 0; i < indexes.length; i += 3) {
                                tmp[j++] = indexes[i + 2];
                                tmp[j++] = indexes[i + 1];
                                tmp[j++] = indexes[i];
                            }

                            indexes = tmp;
                        }

                        // Save coordinates in a GeometryArray
                        GeometryArray gArray = ginfo.getGeometryArray();

                        try {
                            for (int i = 0; i < gArray.getVertexCount() / 3; i++) {
                                Point3d coordPoint = new Point3d();
                                Point3d coordPoint1 = new Point3d();
                                Point3d coordPoint2 = new Point3d();
                                double tmp1, tmp2;
                                // ------------------------------------------------------------
                                // read triangle points
                                // ------------------------------------------------------------
                                gArray.getCoordinate(3 * i, coordPoint);
                                // First triangle point
                                tmp1 = coordPoint.x + originX;
                                tmp2 = coordPoint.y + originY;
                                coordPoint.setX((tmp1));
                                // Translate back to original position (x)
                                coordPoint.setY((tmp2));
                                // Translate back to original position (y)
                                // ------------------------------------------------------------
                                gArray.getCoordinate(3 * i + 1, coordPoint1);
                                // Second triangle point
                                tmp1 = coordPoint1.x + originX;
                                tmp2 = coordPoint1.y + originY;
                                coordPoint1.setX((tmp1));
                                // Translate back to original position (x)
                                coordPoint1.setY((tmp2));
                                // Translate back to original position (y)
                                // ------------------------------------------------------------
                                gArray.getCoordinate(3 * i + 2, coordPoint2);
                                // Third triangle point
                                tmp1 = coordPoint2.x + originX;
                                tmp2 = coordPoint2.y + originY;
                                coordPoint2.setX((tmp1));
                                // Translate back to original position (x)
                                coordPoint2.setY((tmp2));
                                // Translate back to original position (y)
                                // ------------------------------------------------------------
                                // IntersectionGeometry class
                                Vec3d v0 = new Vec3d(coordPoint.x, coordPoint.y,
                                  coordPoint.z);
                                Vec3d v1 = new Vec3d(coordPoint1.x, coordPoint1.y,
                                  coordPoint1.z);
                                Vec3d v2 = new Vec3d(coordPoint2.x, coordPoint2.y,
                                  coordPoint2.z);

                                Triangle ig = new Triangle(surface_id, v0, v1, v2, type);
                                bboxTemp.updateBBox(ig.getBbox());
                                trianglesTemp.add(ig);
                                // ------------------------------------------------------------
                            }
                        } catch (Exception e) {
                            spl.log(LogLevel.ERROR,
                              "Defective polygon / ArrayIndexOutOfBounds?!", e);
                        }
                    }
                } else {
                    spl.warn("No valid geometry");
                }
            }
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
        return trianglesTemp.size();
    }

    /**
     * Initial method for indexed Triangles. Call this method after
     * readIntersectionGeometies() and before getIndexedTriangles().
     */
    public void initIndices(boolean tinOnly) throws Error {
        // This is called AFTER all IntersectionGeom have been read

        if (tinOnly) {

            OctreeConfig octrConf = new OctreeConfig();
            octrConf.setId(0);
            octrConf.setMaxlevels(7);
            octrConf.setMaxElements(200);
            BBox boxtemp = mapBboxTotalArea.get(ShadowingFeatureType.TIN);

            // Reshape bbox, if configured.
            if (sunpotConfig.isReshapeBBox())
                boxtemp.reshapeCube();

            octrConf.setMaxExtend(boxtemp);

            ArrayList<OctreeConfig> indexList = new ArrayList<>();
            indexList.add(octrConf);

            // Init indices
            indices = new Indices(indexList);
            spl.debug("BBox TIN index[" + octrConf.getId() + "]: " + mapBboxTotalArea.get(ShadowingFeatureType.TIN));

            // Add triangles
            for (Triangle triangle : mapTriangles.get(ShadowingFeatureType.TIN)) {
                indices.getIndices().get(0).insert(triangle);
            }

            // Log indices
            int indexId = 0;
            StringBuilder stb = new StringBuilder();
            BBox bbox = indices.getIndices().get(indexId).getBbox();
            String dx = Double.toString(NumberFormatUtil.roundndigit(bbox.getWidthX(), 2));
            String dy = Double.toString(NumberFormatUtil.roundndigit(bbox.getWidthY(), 2));
            String dz = Double.toString(NumberFormatUtil.roundndigit(bbox.getWidthZ(), 2));
            stb.append("-- Index summary ---------------------\n")
              .append("  tile id      ").append(tileContainer.getId())
              .append(": ").append(tileContainer.getI()).append(" x ").append(tileContainer.getJ()).append("\n")
              .append("  index id     ").append(indexId).append("\n")
              .append("  maxLevel     ").append(indices.getIndices().get(indexId).getMAX_LEVELS()).append("\n")
              .append("  maxElems     ").append(indices.getIndices().get(indexId).getMAX_OBJECTS()).append("\n")
              .append("  bbox lxbxh   ").append(dx).append(" x ")
              .append(dy).append(" x ").append(dz).append("\n")
              .append("  minNode lbh  ").append(indices.getIndices().get(indexId).lbhSmallestBox()).append("\n")
              .append("  memUsage     ").append(MemoryLogUtil.usedMemoryString())
              .append("\n--------------------------------------\n");
            spl.debug(stb.toString());
        } else {
            // Accum maxBBoxes for each index
            for (OctreeConfig octrConf : sunpotConfig.getIndexConfigList()) {

                BBox maxBBoxTemp = new BBox();
                maxBBoxTemp.setSRID(sunpotConfig.getSRID());

                for (ShadowingFeatureType sft : sunpotConfig.getIndexMap().getIndexMap().get(octrConf.getId()).getList()) {
                    maxBBoxTemp.updateBBox(mapBboxTotalArea.get(sft));
                }
                // Reshape bbox, if configured.
                if (sunpotConfig.isReshapeBBox())
                    maxBBoxTemp.reshapeCube();

                octrConf.setMaxExtend(maxBBoxTemp);
                spl.debug("BBox index[" + octrConf.getId() + "]: " + maxBBoxTemp);
            }

            // Init indices
            indices = new Indices(sunpotConfig.getIndexConfigList());


            // Add triangles to indices
            // for all indices
            for (int indexId = 0; indexId <= sunpotConfig.getIndexConfigList().size() - 1; indexId++) {
                // for all ShadowingFeatureType mapped for this index
                for (ShadowingFeatureType sft : sunpotConfig.getIndexMap().getIndexMap().get(indexId).getList()) {
                    // For all Triangles mapped for a ShadowingFeatureType
                    for (Triangle triangle : mapTriangles.get(sft)) {
                        indices.getIndices().get(indexId).insert(triangle);
                    }
                }
            }

            // Log indices
            for (int indexId = 0; indexId <= sunpotConfig.getIndexConfigList().size() - 1; indexId++) {
                StringBuilder stb = new StringBuilder();
                BBox bbox = indices.getIndices().get(indexId).getBbox();
                String dx = Double.toString(NumberFormatUtil.roundndigit(bbox.getWidthX(), 2));
                String dy = Double.toString(NumberFormatUtil.roundndigit(bbox.getWidthY(), 2));
                String dz = Double.toString(NumberFormatUtil.roundndigit(bbox.getWidthZ(), 2));
                stb.append("-- Index summary ---------------------\n")
                  .append("  tile id      ").append(tileContainer.getId()).append("\n")
                  .append(": ").append(tileContainer.getI()).append(" x ").append(tileContainer.getJ()).append("\n")
                  .append("  index id     ").append(indexId).append("\n")
                  .append("  maxLevel     ").append(indices.getIndices().get(indexId).getMAX_LEVELS()).append("\n")
                  .append("  maxElems     ").append(indices.getIndices().get(indexId).getMAX_OBJECTS()).append("\n")
                  .append("  bbox lxbxh   ").append(dx).append(" x ")
                  .append(dy).append(" x ").append(dz).append("\n")
                  .append("  minNode lbh  ").append(indices.getIndices().get(indexId).lbhSmallestBox()).append("\n")
                  .append("  memUsage     ").append(MemoryLogUtil.usedMemoryString())
                  .append("\n--------------------------------------\n");
                spl.debug(stb.toString());
            }
        }
    }

    /**
     * Returns the list of indices.
     *
     * @return
     */
//    public ArrayList<Octree> getIndices() {
//        return indices;
//    }
    public void writeTriangles(Connection con) {
        spl.info("Writing triangles to DB...");
        Timer timer = Timer.getInstance();
        StringBuilder stb = new StringBuilder();

        String sql = "INSERT INTO " + DBSchemaName.MASTER_SCHEMA_NAME + ".triangles(surface_id, tile_id, type, geom) "
          + "VALUES(?,?,?,?);";

        try {
            boolean autoCommit = con.getAutoCommit();
            if (con.getAutoCommit())
                con.setAutoCommit(false);

            PreparedStatement pst = con.prepareStatement(sql);

            int cnt = 1;

            for (ArrayList<Triangle> list : mapTriangles.values()) {
                for (Triangle tr : list) {
                    // make Points from Vec3D
                    Point[] points = {
                      new Point(tr.getVertex0().x, tr.getVertex0().y,
                        tr.getVertex0().z),
                      new Point(tr.getVertex1().x, tr.getVertex1().y,
                        tr.getVertex1().z),
                      new Point(tr.getVertex2().x, tr.getVertex2().y,
                        tr.getVertex2().z),
                      new Point(tr.getVertex0().x, tr.getVertex0().y,
                        tr.getVertex0().z)};

                    // make LineString from Points
                    LinearRing[] ring = {new LinearRing(points)};

                    // make Polygon from LineString
                    Polygon poly = new Polygon(ring);

                    if (sunpotConfig != null)
                        poly.setSrid(sunpotConfig.getSRID());

                    PGgeometry pggeom = new PGgeometry(poly);

                    pst.setInt(1, tr.getSurface_id());
                    pst.setInt(2, tileContainer.getId());
                    pst.setString(3, tr.getType().toString());
                    pst.setObject(4, pggeom);
                    pst.executeUpdate();
                    cnt++;
                }
            }

            con.commit();
            con.setAutoCommit(autoCommit);

            // commit and release DB resources
            DBController.close(pst);

            stb.append(cnt + " triangles written to DB." + System.lineSeparator());
            stb.append("Writing triangles to DB...done!\t");
            stb.append(timer.printTimeElapsed());

            spl.info(stb.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            ErrorHandler.handleSQLExeption(e, sql);
        }
    }

    /**
     * Compute maximum elevation of the intersection geometries.
     *
     * @return Maximum elevation [m] or <code>Double.NaN</code>, if intersection
     * geometries are empty.
     */
    public double maxElevation() {
        double max_height = Double.NaN;

        for (ArrayList<Triangle> listTriangles : mapTriangles.values()) {
            if (listTriangles != null || listTriangles.size() > 0) {
                for (Triangle t : listTriangles) {
                    if (t.getBbox().getZmax() > max_height)
                        max_height = t.getBbox().getZmax();
                }
            }
        }
        return max_height;
    }

    public String intersectionGeometryInfoMsg() {
        StringBuilder stb = new StringBuilder();
        stb.append("-- Intersection Geometries Summary ------------------");

        for (ShadowingFeatureType sft : sunpotConfig.getShadowingFeatureTypes()) {
            stb.append("\n  ").append(sft).append("\n")
              .append("  bbox: ").append(mapBboxTotalArea.get(sft)).append("\n")
              .append("  nTriangles: ").append(mapTriangles.get(sft).size()).append("\n");
        }
        stb.append("-----------------------------------------------------\n");
        return stb.toString();
    }

    /**
     * Read BuildingInstallations from DB and add to intersection pool *
     *
     * @param con  <code>Connection</code> to use
     * @param bbox Selection <code>BoundingBox</code>
     */
    private void readIntersectionGeometriesBldg(Connection con, PGbox2d bbox) throws Error {
        // read wall and roof surfaces
        StringBuilder stb = new StringBuilder();
        Object[] args = {bbox};
        ResultSet rs = DBController.getResultSetPrepared(con,
          SQLReader.readSQLFile(FilePath.GET_LOD2_WALLSROOFS_TILE.getPath(), DBSchemaName.MASTER_SCHEMA_NAME),
          args);
        stb.append("Reading and triangulating thematic building geometries...");
        Timer timer = Timer.getInstance();
        stb.append(System.lineSeparator());
        int cntTriangles = readIntersectionGeometries(con, rs,
          ShadowingFeatureType.LoD2WallRoof);
        stb.append(String.format("Triangles read: %8d", cntTriangles));
        stb.append(System.lineSeparator());
        stb.append("Reading and triangulating thematic building geometries...done!\t");
        stb.append(timer.printTimeElapsed());
        spl.debug(stb.toString());
    }

    /**
     * Read Building LoD2MultiSurfaces from DB and add to intersection pool *
     *
     * @param con  <code>Connection</code> to use
     * @param bbox Selection <code>BoundingBox</code>
     */
    private void readIntersectionGeometriesBldgLod2MultiSurface(Connection con,
                                                                PGbox2d bbox) throws Error {
        // read bldg lod2multisurface (non thematic)
        StringBuilder stb = new StringBuilder();
        Object[] args = {bbox};

        ResultSet rs = DBController.getResultSetPrepared(con,
          SQLReader.readSQLFile(FilePath.GET_LOD2_BLDG_MultiSurface.getPath(), DBSchemaName.MASTER_SCHEMA_NAME),
          args);
        stb.append("Reading and triangulating building geometries...");
        Timer timer = Timer.getInstance();
        stb.append(System.lineSeparator());
        int cntTriangles = readIntersectionGeometries(con, rs,
          ShadowingFeatureType.LoD2BldgMultiSurface);
        stb.append(String.format("Triangles read: %8d", cntTriangles));
        stb.append(System.lineSeparator());
        stb.append("Reading and triangulating building geometries...done!\t");
        stb.append(timer.printTimeElapsed());
        spl.debug(stb.toString());
    }

    /**
     * Read Building LoD1Solid from DB and add to intersection pool *
     *
     * @param con  <code>Connection</code> to use
     * @param bbox Selection <code>BoundingBox</code>
     */
    private void readIntersectionGeometriesBldgLod1Solid(Connection con, PGbox2d bbox) throws Error {
        // read bldg lod2multisurface (non thematic)
        StringBuilder stb = new StringBuilder();
        Object[] args = {bbox};

        ResultSet rs = DBController.getResultSetPrepared(con,
          SQLReader.readSQLFile(FilePath.GET_LOD1_SOLID_TILE.getPath(), DBSchemaName.MASTER_SCHEMA_NAME),
          args);
        stb.append("Reading and triangulating building geometries...");
        Timer timer = Timer.getInstance();
        stb.append(System.lineSeparator());
        int cntTriangles = readIntersectionGeometries(con, rs,
          ShadowingFeatureType.LoD1BldgSolid);
        stb.append(String.format("Triangles read: %8d", cntTriangles));
        stb.append(System.lineSeparator());
        stb.append("Reading and triangulating building geometries...done!\t");
        stb.append(timer.printTimeElapsed());
        spl.debug(stb.toString());
    }

    /**
     * Read BuildingInstallations from DB and add to intersection pool
     *
     * @param con  <code>Connection</code> to use
     * @param bbox Selection <code>BoundingBox</code>
     */
    private void readIntersectionGeometriesBldgInst(Connection con,
                                                    PGbox2d bbox) throws Error {
        // read building installations
        StringBuilder stb = new StringBuilder();
        Object[] args = {bbox};
        stb.append("Reading and BuildingInstallation geometries...");
        Timer timer = Timer.getInstance();
        stb.append(System.lineSeparator());
        ResultSet rs = DBController.getResultSetPrepared(con,
          SQLReader.readSQLFile(FilePath.GET_LOD2_BuildingInstallations, DBSchemaName.MASTER_SCHEMA_NAME),
          args);
        int cntTriangles = readIntersectionGeometries(con, rs,
          ShadowingFeatureType.LoD2BuildingInstallation);
        stb.append(String.format("Triangles read: %8d", cntTriangles));
        stb.append(System.lineSeparator());
        stb.append("Reading and BuildingInstallation geometries...done!\t");
        stb.append(timer.printTimeElapsed());
        spl.debug(stb.toString());
    }

    /**
     * Read Solitary Vegetation Objects from DB and add to intersection pool
     *
     * @param con  <code>Connection</code> to use
     * @param bbox Selection <code>BoundingBox</code>
     */
    private void readIntersectionGeometriesSolitaryVegetationObjects(
      Connection con, PGbox2d bbox) throws Error {
        // read building installations
        StringBuilder stb = new StringBuilder();

        Object[] args = {bbox};
        stb.append("Reading and SolitaryVegetation geometries...");
        Timer timer = Timer.getInstance();
        stb.append(System.lineSeparator());
        ResultSet rs = DBController.getResultSetPrepared(con,
          SQLReader.readSQLFile(FilePath.GET_LOD2_SolitaryVegetationObjects, DBSchemaName.MASTER_SCHEMA_NAME),
          args);
        int cntTriangles = readIntersectionGeometries(con, rs,
          ShadowingFeatureType.LoD2SolitaryVegetationObject);

        stb.append(String.format("Triangles read: %8d", cntTriangles));
        stb.append(System.lineSeparator());
        stb.append("Reading and SolitaryVegetation geometries...done!\t");
        stb.append(timer.printTimeElapsed());
        spl.debug(stb.toString());
    }

    /**
     * Read IntersectionGeometries from DB for TIN.
     *
     * @param con
     * @param rs
     * @return Number of triangles read
     * @throws SQLException
     */
    private int readIntersectionGeometriesTin(Connection con, ResultSet rs,
                                              ShadowingFeatureType type) throws SQLException, Error {

        ArrayList<Triangle> trianglesTemp = getArrayListTriangle(type);
        BBox bboxTemp = getBBoxMaxArea(type);

        while (rs.next()) {
            PGgeometry geom = (PGgeometry) rs.getObject(1);
            int surface_id = rs.getInt(2);
            Polygon pl = (Polygon) geom.getGeometry();

            Vec3d v0 = new Vec3d(pl.getPoint(0).x, pl.getPoint(0).y,
              pl.getPoint(0).z);
            Vec3d v1 = new Vec3d(pl.getPoint(1).x, pl.getPoint(1).y,
              pl.getPoint(1).z);
            Vec3d v2 = new Vec3d(pl.getPoint(2).x, pl.getPoint(2).y,
              pl.getPoint(2).z);

            Triangle ig = new Triangle(surface_id, v0, v1, v2, type);
            bboxTemp.updateBBox(ig.getBbox());
            trianglesTemp.add(ig);
        }
        return trianglesTemp.size();
    }

    /**
     * Load GenericCityObject LoD2 Brep geometries
     *
     * @param con
     * @param bbox
     * @param shadowingFeature
     * @throws SQLException
     */
    private void readIntersectionGeometriesGenericCityObjects(Connection con, PGbox2d bbox,
                                                              ShadowingFeature shadowingFeature) throws SQLException, Error {

        StringBuilder stb = new StringBuilder();
        stb.append("Reading GenericCityObjects ...");
        Timer timer = Timer.getInstance();

        // TODO Implement, if no GMLIDs specified, all features to be loaded
        String[] gmlidsArray = new String[shadowingFeature.getGmlids().size()];
        gmlidsArray = shadowingFeature.getGmlids().toArray(gmlidsArray);

        stb.append(System.lineSeparator());
        stb.append("GMLIDs:");
        stb.append(System.lineSeparator());

        for (int i = 0; i < gmlidsArray.length; i++) {
            stb.append("\t" + gmlidsArray[i] + System.lineSeparator());
        }

        stb.append("BBox:" + System.lineSeparator() + bbox.toString()
          + System.lineSeparator());

        Object[] args = {gmlidsArray, bbox};

        // read IntersectionGeometries just for a given BBox of the tin
        ResultSet rs = DBController.getResultSetPrepared(con, SQLReader
            .readSQLFile(FilePath.GET_LOD2_GenericCityObjectBrep.getPath(), DBSchemaName.MASTER_SCHEMA_NAME),
          args);
        int cntTriangles = readIntersectionGeometriesTin(con, rs,
          ShadowingFeatureType.LoD2GenericCityObjectBrep);

        stb.append(String.format("Triangles read: %8d", cntTriangles));
        stb.append(System.lineSeparator());
        stb.append("Reading GenericCityObjects ...done!\t");
        stb.append(timer.printTimeElapsed());
        spl.debug(stb.toString());
    }

    /**
     * @param con
     * @param bbox
     * @param shadowingFeature
     * @throws SQLException
     */
    private void readIntersectionGeometriesTin(Connection con, PGbox2d bbox,
                                               ShadowingFeature shadowingFeature) throws SQLException, Error {

        StringBuilder stb = new StringBuilder();
        stb.append("Reading TINs ...");
        Timer timer = Timer.getInstance();

        // TODO Implement, if no GMLIDs specified, all features to be loaded
        String[] gmlidsArray = new String[shadowingFeature.getGmlids().size()];
        gmlidsArray = shadowingFeature.getGmlids().toArray(gmlidsArray);

        stb.append(System.lineSeparator());
        stb.append("GMLIDs:");
        stb.append(System.lineSeparator());

        for (int i = 0; i < gmlidsArray.length; i++) {
            stb.append("\t" + gmlidsArray[i] + System.lineSeparator());
        }

        stb.append("BBox TIN\t\t\t\t" + bbox.toString()
          + System.lineSeparator());

        Object[] args = {gmlidsArray, bbox};

        // read IntersectionGeometries just for a given BBox of the tin
        ResultSet rs = DBController.getResultSetPrepared(con,
          SQLReader.readSQLFile(FilePath.GET_Tin_Relief_Tile.getPath(), DBSchemaName.MASTER_SCHEMA_NAME), args);
        int cntTriangles = readIntersectionGeometriesTin(con, rs,
          shadowingFeature.getType());

        stb.append(String.format("Triangles read:  %8d", cntTriangles));
        stb.append(System.lineSeparator());
        stb.append("Reading TINs ...done!  ");
        stb.append(timer.printTimeElapsed());
        spl.debug(stb.toString());
    }

    private void readIntersectionGeometriesTinDGM(Connection con, PGbox2d bboxIntersectionGeom, PGbox2d bboxDGM,
                                                  ShadowingFeature shadowingFeature) throws SQLException, Error {

        StringBuilder stb = new StringBuilder();
        stb.append("Reading DGMs ...");
        Timer timer = Timer.getInstance();

        // TODO Implement, if no GMLIDs specified, all features to be loaded
        String[] gmlidsArray = new String[shadowingFeature.getGmlids().size()];
        gmlidsArray = shadowingFeature.getGmlids().toArray(gmlidsArray);

        stb.append(System.lineSeparator());
        stb.append("GMLIDs:");
        stb.append(System.lineSeparator());

        for (int i = 0; i < gmlidsArray.length; i++) {
            stb.append("\t" + gmlidsArray[i] + System.lineSeparator());
        }

        stb.append("BBox DGM\t\t\t\t");
        stb.append(bboxDGM);
        stb.append(System.lineSeparator());
        stb.append("BBox Intersection\t\t");
        stb.append(bboxIntersectionGeom);

        Object[] args = {bboxDGM, sunpotConfig.getSRID(), bboxDGM, bboxIntersectionGeom, bboxIntersectionGeom, sunpotConfig.getSRID()};

        // read IntersectionGeometries just for a given BBox of the tin
        ResultSet rs = DBController.getResultSetPrepared(con,
          SQLReader.readSQLFile(FilePath.GET_DGM_Tile.getPath(), DBSchemaName.MASTER_SCHEMA_NAME), args);

        int cntTriangles = readIntersectionGeometriesTin(con, rs,
          shadowingFeature.getType());

        stb.append(System.lineSeparator());
        stb.append(String.format("Triangles read:\t\t%8d", cntTriangles));
        stb.append(System.lineSeparator());
        stb.append("Reading DGMs ...done!\t");
        stb.append(timer.printTimeElapsed());
        spl.debug(stb.toString());
    }

    /**
     * Read LoD2 Bride from DB and add to intersection pool
     *
     * @param con  <code>Connection</code> to use
     * @param bbox Selection <code>BoundingBox</code>
     */
    private void readIntersectionGeometriesBridge(Connection con, PGbox2d bbox) throws Error {
        // read wall and roof surfaces
        StringBuilder stb = new StringBuilder();
        Object[] args = {bbox};
        ResultSet rs = DBController.getResultSetPrepared(con,
          SQLReader.readSQLFile(FilePath.GET_LOD2_BRIDGE_TILE.getPath(), DBSchemaName.MASTER_SCHEMA_NAME),
          args);

        stb.append("Reading and triangulating bridge geometries...");
        Timer timer = Timer.getInstance();
        stb.append(System.lineSeparator());
        int cntTriangles = readIntersectionGeometries(con, rs, ShadowingFeatureType.Bridge);
        stb.append(String.format("Triangles read: %8d", cntTriangles));
        stb.append(System.lineSeparator());
        stb.append("Reading and triangulating bridge geometries...done!\t");
        stb.append(timer.printTimeElapsed());
        spl.debug(stb.toString());
    }

    public SunpotConfig getSunpotConfig() {
        return sunpotConfig;
    }

    public void setSunpotConfig(SunpotConfig sunpotConfig) {
        this.sunpotConfig = sunpotConfig;
    }

    public TileContainer getTileContainer() {
        return tileContainer;
    }

    public void setTileContainer(TileContainer tileContainer) {
        this.tileContainer = tileContainer;
    }

    /**
     * Lazy init ArrayList for ShadowingFeature, or return it from map if already exists
     *
     * @param type
     * @return
     */
    private ArrayList<Triangle> getArrayListTriangle(ShadowingFeatureType type) {
        ArrayList<Triangle> trianglesTemp;
        if (mapTriangles.get(type) == null) {
            trianglesTemp = new ArrayList<Triangle>();
            mapTriangles.put(type, trianglesTemp);
        } else {
            trianglesTemp = mapTriangles.get(type);
        }
        return trianglesTemp;
    }

    /**
     * Lazy init BBox total area or get from map if exists
     *
     * @param type
     * @return
     */
    private BBox getBBoxMaxArea(ShadowingFeatureType type) {
        BBox bboxTemp;
        if (mapBboxTotalArea.get(type) == null) {
            bboxTemp = new BBox();
            mapBboxTotalArea.put(type, bboxTemp);
        } else {
            bboxTemp = mapBboxTotalArea.get(type);
        }
        return bboxTemp;
    }

//    private void initIndices(ShadowingFeatureType type, int maxElem, int maxLevel) {
//        // Init Octree
//        Octree oct = new Octree(0, mapBboxTotalArea.get(type), maxElem, maxLevel);
//        String logmsg = "Initializing Octree [type=" + type.toString() + ", maxLevel=" + maxLevel + ", maxElem=" + maxElem
//                + ", l_smallestCube=" + NumberFormatUtil.roundndigit(oct.lengthSmallestBox(), 2) + " m]...";
//        spl.info(logmsg);
//        // Add triangles
//        for (Triangle t : mapTriangles.get(type))
//            oct.insert(t);
//        //  mapOctree.add(oct);
//        spl.info(logmsg + "done!");
//    }
//
//    private void initIndices(ShadowingFeatureType type, BBox bboxFullArea, int maxElem, int maxLevel) {
//        // Init Octree
//        Octree oct = new Octree(0, bboxFullArea, maxElem, maxLevel);
//        String logmsg = "Initializing Octree [type=" + type.toString() + ", maxLevel=" + maxLevel + ", maxElem=" + maxElem
//                + ", l_smallestCube=" + NumberFormatUtil.roundndigit(oct.lengthSmallestBox(), 2) + " m]...";
//        spl.info(logmsg);
//        // Add triangles
//        for (Triangle t : mapTriangles.get(type))
//            oct.insert(t);
//        // mapOctree.add(oct);
//        spl.info(logmsg + "done!");
//    }

    public void writeTriangleStats(String outputFolderPath, String sep) throws IOException {

        spl.info("Writing triangle stats...");
        StringBuilder stats = new StringBuilder();

        File outputFolder = new File(outputFolderPath);

        if (!outputFolder.exists())
            spl.warn("CSV output folder path  invalid, csv not written: " + outputFolder.getCanonicalPath());

        int cntTrianglesPerSft = 0;
        int cntTrianglesTotal = 0;

        for (ShadowingFeatureType sft : mapTriangles.keySet()) {


            // Init csv writing
            String filename = "triangles_tile_" + String.format("%04d", tileContainer.getId()) + "_" + sft + ".csv";
            File file = new File(outputFolder, filename);
            FileWriter fw = new FileWriter(file);
            BufferedWriter br = new BufferedWriter(fw);

            for (Triangle t : mapTriangles.get(sft)) {
                cntTrianglesPerSft++;

                StringBuilder stb = new StringBuilder();
                stb.append(tileContainer.getId()).append(sep)
                  .append(sft).append(sep)
                  .append(NumberFormatUtil.roundndigit(t.getBbox().getWidthX(), 4)).append(sep)
                  .append(NumberFormatUtil.roundndigit(t.getBbox().getWidthY(), 4)).append(sep)
                  .append(NumberFormatUtil.roundndigit(t.getBbox().getWidthZ(), 4));
                br.write(stb.toString());
                br.newLine();
            }
            stats.append("\t").append(sft).append("\t").append(cntTrianglesPerSft).append(System.lineSeparator());
            cntTrianglesTotal += cntTrianglesPerSft;
            cntTrianglesPerSft = 0;

            br.close();
            fw.close();
        }
        stats.append("\tTotal").append("\t\t\t").append(cntTrianglesTotal).append(System.lineSeparator());
        spl.debug(stats.toString());
        spl.info("Writing triangle stats...done!");
    }

    public Indices getIndices() {
        return indices;
    }

    public void setIndices(Indices indices) {
        this.indices = indices;
    }

}
