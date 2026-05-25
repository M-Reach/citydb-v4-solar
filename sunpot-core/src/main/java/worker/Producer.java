package worker;

import geometry.sky.hemisphere.Hemisphere;
import geometry.sky.sun.Sun;
import geometry.surface.Surface;
import geometry.surface.Surfaces;
import intersection.IntersectionGeometries;
import org.citydb.api.concurrent.PoolSizeAdaptationStrategy;
import org.citydb.api.log.LogLevel;
import util.Constants;
import util.Timer;
import util.log.MemoryLogUtil;
import util.log.SunPotLogger;


public class Producer implements Constants {

    // private fields -----------------------------------------------------------
    private final Surfaces surfaces;

    private final IntersectionWorkerFactory factory_intersection;
    private final IntersectionPool pool_intersection;

    private int cntSurfacesTotal = 0;
    private int cntSurfaces = 0;
    private int cntPointCurrentSurface = 0;

    private final Timer timer = new Timer();

    private SunPotLogger spl = SunPotLogger.getInstance();

    private Timer logTimer = new Timer();

    // constructor --------------------------------------------------------------
    public Producer(Surfaces surfaces, Sun sun, Hemisphere hemisphere,
                    IntersectionGeometries inters_geom, int corePoolSize, int maxPoolSize,
                    PoolSizeAdaptationStrategy poolAdaptionStrategy, int queueSize) {
        this.surfaces = surfaces;

        // init pool
        factory_intersection = new IntersectionWorkerFactory(sun, hemisphere,
          inters_geom);

        pool_intersection = new IntersectionPool(corePoolSize, maxPoolSize,
          poolAdaptionStrategy, factory_intersection, queueSize);
    }

    // public methods -----------------------------------------------------------
    public void startProduction() throws Error {

        Thread t = new Thread(new Runnable() {

            @Override
            public void run() {

                // stats
                cntSurfacesTotal = surfaces.getSurfaces().size();

                for (Surface surf : surfaces.getSurfaces()) {
                    // add work to queue
                    addWork(surf);
                }
            }
        });

        timer.start();
        logTimer.start();

        pool_intersection.prestartCoreWorkers();

        t.setName("IntersectionProducer");
        t.start();

        // wait and print status while production is running
        while (t.isAlive() || !pool_intersection.getWorkQueue().isEmpty()) {
            printStatus();
            try {
                Thread.sleep(Constants.DEFAULT_POOL_SLEEP_TIME_MS);
            } catch (InterruptedException e) {
                spl.log(LogLevel.ERROR, "InterruptedException", e);
            }
        }

        try {
            pool_intersection.shutdownAndWait();
        } catch (InterruptedException e) {
            spl.log(LogLevel.ERROR, "InterruptedException", e);
        }

        printStatus();
    }

    // private methods ----------------------------------------------------------
    private void printStatus() {
        if (logTimer
          .timeElapsed() >= Constants.DEFAULT_INTERSECTION_STATS_LOG_INTERVAL) {

            StringBuilder stb = new StringBuilder();

            stb.append("-- Intersection status ------------------------\n");

            if (pool_intersection != null) {
                int queueSize = pool_intersection.getWorkQueue().size();
                int poolSize = pool_intersection.getPoolSize();
                int surfacesCompleted = cntSurfaces - queueSize - poolSize;

                stb.append("QueueSize\t\t\t" + queueSize + System.lineSeparator())
                  .append("PoolSize\t\t\t" + poolSize + System.lineSeparator())
                  .append("Surfaces completed\t" + surfacesCompleted + " / "
                    + cntSurfacesTotal + System.lineSeparator())
                  .append(String.format("Progress\t\t\t%-6.3f %%\n",
                    (double) surfacesCompleted / cntSurfacesTotal * 100.))
                  .append("Memory usage\t\t" + MemoryLogUtil.usedMemoryString()).append("\n");
            }

            stb.append("Time elapsed\t\t" + timer.printTimeElapsed());

            spl.info(stb.toString());
            logTimer.start();
        }
    }

    private void addWork(Surface surface) {

        cntPointCurrentSurface = surface.getPoints().size();
        cntSurfaces++;
        pool_intersection.addWork(surface);

        spl.debug(String.format(
          "Added Surface [%4d / %-4d] with %4d points to worker pool.",
          cntSurfaces, cntSurfacesTotal, cntPointCurrentSurface));
    }
}
