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
