
package worker;

import geometry.surface.Surface;
import org.citydb.api.concurrent.PoolSizeAdaptationStrategy;
import org.citydb.api.concurrent.WorkerFactory;
import org.citydb.api.concurrent.WorkerPool;

public class IntersectionPool extends WorkerPool<Surface> {

    public IntersectionPool(int corePoolSize, int maximumPoolSize,
                            PoolSizeAdaptationStrategy poolAdaptionStrategy,
                            WorkerFactory<Surface> workerFactory, int queueSize) {
        super("Intersection Pool", corePoolSize, maximumPoolSize,
          poolAdaptionStrategy, workerFactory, queueSize);
    }
}
