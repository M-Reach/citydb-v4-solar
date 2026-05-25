
package worker;

import geometry.sky.hemisphere.Hemisphere;
import geometry.sky.sun.Sun;
import geometry.surface.Surface;
import intersection.IntersectionGeometries;
import org.citydb.api.concurrent.Worker;
import org.citydb.api.concurrent.WorkerFactory;
import util.log.SunPotLogger;

public class IntersectionWorkerFactory implements WorkerFactory<Surface> {

    private Integer cnt = 0;
    private final IntersectionGeometries inters_geom;
    private final Sun sun;
    private final Hemisphere hemisphere;
    private SunPotLogger spl = SunPotLogger.getInstance();

    public IntersectionWorkerFactory(Sun sun, Hemisphere hemisphere,
                                     IntersectionGeometries inters_geom) {
        super();
        this.inters_geom = inters_geom;
        this.sun = sun;
        this.hemisphere = hemisphere;
    }

    @Override
    public Worker<Surface> createWorker() {
        cnt++;
        String name = String.format("Worker_%02d", cnt);
        spl.debug("Created worker\t" + name);
        return new IntersectionWorker(name, sun, hemisphere, inters_geom);
    }
}
