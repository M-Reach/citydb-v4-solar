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
package texture.worker;

import db.DBController;
import org.citydb.api.concurrent.DefaultWorkerImpl;
import texture.Texture;
import util.log.SunPotLogger;

import java.sql.Connection;

/**
 * TextureWorker.
 */
public class TextureWorker extends DefaultWorkerImpl<Texture> {

    private Connection con;
    private SunPotLogger spl = SunPotLogger.getInstance();

    public TextureWorker() {
        super();
        con = DBController.getConnection();
        spl.debug("Texture worker born!");
    }

    @Override
    public void doWork(Texture texture) {

        texture.setCon(con);
        texture.setAppearenceSequences();
        texture.doExtrapolation();
        texture.doInterpolation();
        texture.doClassification();
        texture.generateImage();
        texture.writeAppearanceToCityDB();

    }

    @Override
    public void shutdown() {
        spl.debug("Texture worker died!");
        DBController.close(con);
    }

}
