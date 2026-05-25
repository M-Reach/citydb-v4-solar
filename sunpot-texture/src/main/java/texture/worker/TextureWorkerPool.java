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

import org.citydb.api.concurrent.PoolSizeAdaptationStrategy;
import org.citydb.api.concurrent.WorkerFactory;
import org.citydb.api.concurrent.WorkerPool;
import texture.Texture;

/**
 * TextureWorkerPool.
 */
public class TextureWorkerPool extends WorkerPool<Texture> {

    public TextureWorkerPool(int corePoolSize, int maximumPoolSize,
                             WorkerFactory<Texture> workerFactory, int queueSize) {
        super("Texture Pool", corePoolSize, maximumPoolSize,
          PoolSizeAdaptationStrategy.AGGRESSIVE, workerFactory, queueSize);
    }

}
