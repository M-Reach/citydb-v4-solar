/*
 * CityDB v4 Solar - Solar Potential Analysis for CityGML Semantic 3D City Models
 * Copyright (C) 2015-2026 Chair of Geoinformatics, Technical University of Munich (TUM)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Authors:
 *   - Bruno Willenborg
 *   - Maximilian Sindram
 *   - Thomas H. Kolbe (thomas.kolbe@tum.de)
 *
 * The implementation is based on concepts and findings developed
 * at the Chair of Geoinformatics, Technical University of Munich (TUM),
 * all of which have been published in articles and technical reports.
 */
package texture;

import db.DBController;
import db.DBSchemaName;
import org.postgis.PGgeometry;
import texture.classification.ClassificationStrategy;
import texture.extrapolation.ExtrapolationStrategy;
import texture.interpolation.InterpolationStrategy;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Arrays;
import java.util.UUID;

public class Texture {

    private InterpolationStrategy interpolationStrategy = null;
    private ClassificationStrategy classStrategy = null;
    private ExtrapolationStrategy extrapolationStrategy = null;

    private static final double zeroValue = -9999.0;
    private int surface_id;
    private int imax;
    private int jmax;
    private PGgeometry textureCoordinates;
    double[][] initialPoints;
    private int[][] coloredPoints;

    private BufferedImage image;
    private Connection con;
    private int appearanceId;
    private int surfaceDataId;
    private int texImageId;

    /**
     * @param surface_id
     * @param imax
     * @param jmax
     * @param textureCoordinates
     * @param appearanceId
     */
    public Texture(int surface_id, int imax, int jmax,
                   PGgeometry textureCoordinates, int appearanceId) {
        super();
        this.surface_id = surface_id;
        this.imax = imax;
        this.jmax = jmax;
        this.textureCoordinates = textureCoordinates;
        this.appearanceId = appearanceId;

        fillArrayZero();

    }

    /**
     * Fill the initialPoints array with value <code>zeroValue</code>. Mandatory
     * method to call in constructor.
     */
    private void fillArrayZero() {
        initialPoints = new double[jmax + 1][imax + 1];
        for (double[] row : initialPoints) {
            Arrays.fill(row, zeroValue);

        }
    }

    /**
     * Performs the interpolation based on the interpolation strategy.
     */
    public void doInterpolation() {
        if (interpolationStrategy != null) {
            initialPoints = interpolationStrategy.interpolate(initialPoints);
        } else {
        }
    }

    /**
     * Performs the Extrapolation for zeroValues based on given extrapolation
     * strategy.
     */
    public void doExtrapolation() {
        if (extrapolationStrategy != null) {
            initialPoints = extrapolationStrategy.extrapolate(initialPoints,
              zeroValue);
        } else {
        }
    }

    /**
     * writes Image for each texture as file to project folder.
     */
    public void imageTest() {
        BufferedImage image = new BufferedImage(coloredPoints[0].length,
          coloredPoints.length, BufferedImage.TYPE_3BYTE_BGR);
        File file = new File(surface_id + "myPic.png");

        for (int u = 0; u < coloredPoints.length; u++) {
            for (int k = 0; k < coloredPoints[0].length; k++) {
                image.setRGB(k, u, coloredPoints[u][k]);
            }
        }

        try {
            ImageIO.write(image, "png", file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Performs the classification based on the classification strategy.
     */
    public void doClassification() {
        if (classStrategy != null) {
            coloredPoints = classStrategy.colorRamp(initialPoints);
        } else {
            // TODO Add error handling.
        }
    }

    /**
     * Generates the image from classified points.
     */
    public void generateImage() {
        image = new BufferedImage(coloredPoints[0].length, coloredPoints.length,
          BufferedImage.TYPE_3BYTE_BGR);
        for (int y = 0; y < coloredPoints.length; y++) {
            for (int x = 0; x < coloredPoints[0].length; x++) {
                image.setRGB(x, y, coloredPoints[coloredPoints.length - 1 - y][x]);
            }
        }
    }

    /**
     * Sets Appearence
     */
    public void setAppearenceSequences() {
        texImageId = DBController.getNextVal(con, DBSchemaName.CITYDB_SCHEMA_NAME + ".tex_image_seq");
        surfaceDataId = DBController.getNextVal(con, DBSchemaName.CITYDB_SCHEMA_NAME + ".surface_data_seq");
    }

    /**
     *
     */
    public void writeAppearanceToCityDB() {

        writeTexImageToDB();
        writeSurfaceDataToDB();
        writeTextureParamToDB();
        writeAppearToSurfaceDataToDB();

    }

    /**
     * Writes values to table citydb.appear_to_surface_data.
     */
    private void writeAppearToSurfaceDataToDB() {
        try {
            PreparedStatement ps = con.prepareStatement(
              "INSERT INTO " + DBSchemaName.CITYDB_SCHEMA_NAME + ".appear_to_surface_data  (appearance_id, surface_data_id) VALUES (?, ?)");
            ps.setInt(1, appearanceId);
            ps.setInt(2, surfaceDataId);
            ps.execute();
            ps.close();
        } catch (Exception e) {
        }
    }

    /**
     * Writes values to table citydb.textureparam.
     */
    private void writeTextureParamToDB() {
        try {
            PreparedStatement ps = con.prepareStatement(
              "INSERT INTO " + DBSchemaName.CITYDB_SCHEMA_NAME + ".textureparam  (surface_geometry_id, is_texture_parametrization, texture_coordinates, surface_data_id) VALUES ( ?, ?, ?, ?)");
            ps.setInt(1, surface_id);
            ps.setInt(2, 1);
            ps.setObject(3, textureCoordinates);
            ps.setInt(4, surfaceDataId);
            ps.execute();
            ps.close();
        } catch (Exception e) {
        }
    }

    /**
     * Writes values to table citydb.surface_data.
     */
    private void writeSurfaceDataToDB() {
        try {
            PreparedStatement ps = con.prepareStatement(
              "INSERT INTO " + DBSchemaName.CITYDB_SCHEMA_NAME + ".surface_data  (id, gmlid, is_front, objectclass_id, tex_image_id, tex_texture_type, tex_wrap_mode, tex_border_color) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
            ps.setInt(1, surfaceDataId);
            ps.setString(2, "UUID_" + UUID.randomUUID().toString());
            ps.setInt(3, 1);
            ps.setInt(4, 54);
            ps.setInt(5, texImageId);
            ps.setString(6, "specific");
            ps.setString(7, "wrap");
            ps.setString(8, "0.0 0.0 0.0 1.0");
            ps.execute();
            ps.close();
        } catch (Exception e) {
        }
    }

    /**
     * Writes values to table citydb.tex_image
     */
    private void writeTexImageToDB() {
        try {

            ByteArrayOutputStream os = new ByteArrayOutputStream();
            ImageIO.write(image, "png", os);
            InputStream fis = new ByteArrayInputStream(os.toByteArray());
            PreparedStatement ps = con.prepareStatement(
              "INSERT INTO " + DBSchemaName.CITYDB_SCHEMA_NAME + ".tex_image (id,tex_image_uri, tex_image_data) VALUES (?, ?, ?)");
            ps.setInt(1, texImageId);
            ps.setString(2, texImageId + ".png");
            ps.setBinaryStream(3, fis);
            ps.execute();
            ps.close();
            fis.close();
            os.close();

        } catch (Exception e) {
        }
    }

    public InterpolationStrategy getInterpolationStrategy() {
        return interpolationStrategy;
    }

    public ClassificationStrategy getClassStrategy() {
        return classStrategy;
    }

    public ExtrapolationStrategy getExtrapolationStrategy() {
        return extrapolationStrategy;
    }

    public int getSurface_id() {
        return surface_id;
    }

    public int getImax() {
        return imax;
    }

    public int getJmax() {
        return jmax;
    }

    public PGgeometry getTextureCoordinates() {
        return textureCoordinates;
    }

    public double[][] getInitialPoints() {
        return initialPoints;
    }

    public int[][] getColoredPoints() {
        return coloredPoints;
    }

    public BufferedImage getImage() {
        return image;
    }

    public Connection getCon() {
        return con;
    }

    public int getAppearanceId() {
        return appearanceId;
    }

    public int getSurfaceDataId() {
        return surfaceDataId;
    }

    public int getTexImageId() {
        return texImageId;
    }

    public void setInterpolationStrategy(
      InterpolationStrategy interpolationStrategy) {
        this.interpolationStrategy = interpolationStrategy;
    }

    public void setClassStrategy(ClassificationStrategy classStrategy) {
        this.classStrategy = classStrategy;
    }

    public void setExtrapolationStrategy(
      ExtrapolationStrategy extrapolationStrategy) {
        this.extrapolationStrategy = extrapolationStrategy;
    }

    public void setSurface_id(int surface_id) {
        this.surface_id = surface_id;
    }

    public void setImax(int imax) {
        this.imax = imax;
    }

    public void setJmax(int jmax) {
        this.jmax = jmax;
    }

    public void setTextureCoordinates(PGgeometry textureCoordinates) {
        this.textureCoordinates = textureCoordinates;
    }

    public void setInitialPoints(double[][] initialPoints) {
        this.initialPoints = initialPoints;
    }

    public void setColoredPoints(int[][] coloredPoints) {
        this.coloredPoints = coloredPoints;
    }

    public void setImage(BufferedImage image) {
        this.image = image;
    }

    public void setCon(Connection con) {
        this.con = con;
    }

    public void setAppearanceId(int appearanceId) {
        this.appearanceId = appearanceId;
    }

    public void setSurfaceDataId(int surfaceDataId) {
        this.surfaceDataId = surfaceDataId;
    }

    public void setTexImageId(int texImageId) {
        this.texImageId = texImageId;
    }
}
