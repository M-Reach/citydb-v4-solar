/*******************************************************************************
 * IMPORTANT NOTICE: This software is neither free nor Open Source.
 * It has been privately developed and implemented by 
 * @author Bruno Willenborg, <a href=mailto:bruno.willenborg@gmx.de>bruno.willenborg@gmx.de</a>
 * @author Maximilian Sindram, <a href=mailto:master@geotrend.de>master@geotrend.de</a>
 * @author Thomas H. Kolbe, <a href=mailto:tk@acm.org>tk@acm.org</a>
 *
 * The full copyright 2015-2018 of this software is with the authors. 
 * Usage and extension of the software is allowed to licensed users only.
 *
 * The implementation is based on concepts and findings developed
 * at the Chair of Geoinformatics, Technical University of Munich (TUM),
 * all of which have been published in articles and technical reports.
 *******************************************************************************/
package texture;

import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import db.TestConnection;
import org.citydb.api.registry.ObjectRegistry;
import texture.classification.context.DefaultClassificationContext;
import texture.classification.strategies.HSVColorRamp240;
import texture.extrapolation.strategies.DefaultExtrapolation;
import texture.interpolation.context.BilinearInterpolationContext;
import texture.interpolation.strategies.BilinearInterpolation;
import util.Constants;
import util.FilePath;

import java.sql.Connection;
import java.sql.ResultSet;

// TODO Thsi class should be repalced with a proper unit test!
public class TextureMain implements Constants {

    public static void main(String[] args) {

        TestConnection tc = new TestConnection("", 5432,
          "", "", "");
        ObjectRegistry.getInstance().register(Constants.TestConObjName, tc);
        Connection con = DBController.getConnection();

        // create result set with specific point information

        /*
         * @foramtter:off
         * ************************************************************************
         * Monthly exports
         * ************************************************************************
         * - Set single month in month array: Object[] month = {1}; - Select monthly
         * export sql script: FilePath.GET_TEXTURES_global_month - Adapt texture
         * style name: Textures text = new Textures( "RadMonth-01", bi,
         * defaultExtrapolstion, colorramp ); - redo export for each month required
         * @foramtter:on
         */

        Object[] month = {};

        ResultSet rs = DBController.getResultSetPrepared(con,
          SQLReader.readSQLFile(FilePath.GET_TEXTURES_global_year.getPath(), DBSchemaName.MASTER_SCHEMA_NAME),
          DB_FETCHSIZE, month);

        BilinearInterpolationContext bicontext = new BilinearInterpolationContext();
        bicontext.setIterations(4);
        BilinearInterpolation bi = new BilinearInterpolation();
        bi.setInterpolationContext(bicontext);

        DefaultExtrapolation defaultExtrapolstion = new DefaultExtrapolation();

    /*
     * @foramtter:off
     **************************************************************************
     * SQL for Min/Max Rad
     **************************************************************************
     * Note: Adapt SQL to required type!!    
               
      select
        floor(min(globalrad)) "globalrad-min",
        ceil(max(globalrad)) "globalrad-max"
      from (
        Select p.id,
          p.thematic_id,
          sum(p.globalrad) globalrad
        from " + DBSchemaName.MASTER_SCHEMA_NAME + ".results_points p
        group by p.id, 
          p.thematic_id
        ) sub;
                
     * @formatter:on
     */

        DefaultClassificationContext rampcontext = new DefaultClassificationContext();
        rampcontext.setLowerBound(0.0);
        rampcontext.setUpperBound(1056.0);

        HSVColorRamp240 colorramp = new HSVColorRamp240();
        colorramp.setClassificationContext(rampcontext);

        Textures text = new Textures("GlobalRadYear", bi, defaultExtrapolstion,
          colorramp);
        text.readTexturesYear(con, rs);

        DBController.close(con);

        System.out.println("Done!!");

    }
}
