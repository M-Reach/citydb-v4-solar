package worker;

import geometry.point.SurfacePoint;
import geometry.ray.Ray;
import geometry.sky.hemisphere.Hemisphere;
import geometry.sky.hemisphere.HemispherePoint;
import geometry.sky.sun.Sun;
import geometry.sky.sun.SunPoint;
import geometry.surface.Surface;
import intersection.IntersectionGeometries;
import intersection.IntersectionRayTriangle;
import intersection.Triangle;
import octree.Octree;
import org.citydb.api.concurrent.DefaultWorkerImpl;
import util.log.SunPotLogger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class IntersectionWorker extends DefaultWorkerImpl<Surface> {
    // TODO calculate incidenceAngle of ray only once
    // TODO maybe give SurfacePoint ref to its surface for calculating angle

    // private fields -----------------------------------------------------------
    private final IntersectionGeometries inters_geom;
    private final Sun sun;
    private final Hemisphere hemisphere;
    private List<Ray> notIntersectedSunRays = new ArrayList<>();
    private List<Ray> notIntersectedHemisphereRays = new ArrayList<>();
    private SunPotLogger spl = SunPotLogger.getInstance();

    // members for stats
    private String name = "";
    private Long cntAllRays = 0l;
    private Long cntRaysCreated = 0l;
    private Long cntRaysNotIntersected = 0l;
    private Long cntTestsPerformed = 0l;
    private Long cntIndexHits = 0l;

    // constructor --------------------------------------------------------------
    public IntersectionWorker(String name, Sun sun, Hemisphere hemisphere,
                              IntersectionGeometries inters_geom) {
        super();
        this.name = name;
        this.sun = sun;
        this.hemisphere = hemisphere;
        this.inters_geom = inters_geom;
    }

    // public methods -----------------------------------------------------------
    @Override
    public void doWork(Surface work) throws Error {

        // TODO remove in final version
        if (work.getPoints().size() > 500) {
            workWithStatusMsg(work);
        } else {
            work(work);
        }
    }

    @Override
    public void shutdown() {
        spl.debug(name + ":\tShutting down...\n" + "\t\tRays not intersected\t["
          + cntRaysNotIntersected + "/" + cntAllRays + "] "
          + String.format("%4.2f %%",
          (double) cntRaysNotIntersected / cntAllRays * 100)
          + "\n\t\tTests performed\t\t\t"
          + String.format("%-12.3e", cntTestsPerformed.doubleValue())
          + "\n\t\tIndex hits\t\t\t\t" + String.format("%d", cntIndexHits)

        );
    }

    // private methods ----------------------------------------------------------
    private void work(Surface work) throws Error {
        for (SurfacePoint surfacePoint : work.getPoints()) {

            cleanupForNewPoint();

            // Create SunRays and test for intersection -----------------------------
            // create rays -> sun
            for (SunPoint sunPoint : sun.getPoints()) {

                cntAllRays++;

                // Check if incidence angle of ray > 0
                if (Ray.incidenceAngle(work.getAzimut(), work.getZenit(),
                  sunPoint.getAzimut(), sunPoint.getZenit()) > 0) {

                    cntRaysCreated++;
                    Ray sunRay = new Ray(surfacePoint, sunPoint);

                    // Test ray for intersection
                    if (!doIntersection(sunRay))
                        notIntersectedSunRays.add(sunRay);
                }
            }

            // Create HemisphereRays and test for intersection ----------------------
            // create rays -> hemisphere
            for (HemispherePoint hemispherePoint : hemisphere.getPoints()) {

                cntAllRays++;

                // Check if incidence angle of ray > 0
                if (Ray.incidenceAngle(work.getAzimut(), work.getZenit(),
                  hemispherePoint.getAzimut(), hemispherePoint.getZenit()) > 0) {

                    cntRaysCreated++;
                    Ray hemisphereRay = new Ray(surfacePoint, hemispherePoint);

                    // Test ray for intersection
                    if (!doIntersection(hemisphereRay))
                        notIntersectedHemisphereRays.add(hemisphereRay);
                }
            }

            // do aggregation for current surface point -----------------------------
            aggregateDirectRad(work, surfacePoint);
            aggregateDiffuseRad(work, surfacePoint);
            aggregateSkyViewFactor(work, surfacePoint);
        }
    }

    private void workWithStatusMsg(Surface work) throws Error {
        int cntPointsAll = work.getPoints().size();
        int cntPointsProcessed = 0;
        int surfaceId = work.getId();

        for (SurfacePoint surfacePoint : work.getPoints()) {

            cleanupForNewPoint();

            // Create SunRays and test for intersection -----------------------------
            // create rays -> sun
            for (SunPoint sunPoint : sun.getPoints()) {

                cntAllRays++;

                // Check if incidence angle of ray > 0
                if (Ray.incidenceAngle(work.getAzimut(), work.getZenit(),
                  sunPoint.getAzimut(), sunPoint.getZenit()) > 0) {

                    cntRaysCreated++;
                    Ray sunRay = new Ray(surfacePoint, sunPoint);

                    // Test ray for intersection
                    if (!doIntersection(sunRay))
                        notIntersectedSunRays.add(sunRay);
                }
            }

            // Create HemisphereRays and test for intersection ----------------------
            // create rays -> hemisphere
            for (HemispherePoint hemispherePoint : hemisphere.getPoints()) {

                cntAllRays++;

                // Check if incidence angle of ray > 0
                if (Ray.incidenceAngle(work.getAzimut(), work.getZenit(),
                  hemispherePoint.getAzimut(), hemispherePoint.getZenit()) > 0) {

                    cntRaysCreated++;
                    Ray hemisphereRay = new Ray(surfacePoint, hemispherePoint);

                    // Test ray for intersection
                    if (!doIntersection(hemisphereRay))
                        notIntersectedHemisphereRays.add(hemisphereRay);
                }
            }

            // do aggregation for current surface point -----------------------------
            aggregateDirectRad(work, surfacePoint);
            aggregateDiffuseRad(work, surfacePoint);
            aggregateSkyViewFactor(work, surfacePoint);

            // Print status info
            cntPointsProcessed++;

            if (cntPointsProcessed % 100 == 0) {
                spl.debug(String.format(
                  "Point %4d/%-4d of surface %4d processed. (%4.2f %%)",
                  cntPointsProcessed, cntPointsAll, surfaceId,
                  ((double) cntPointsProcessed) / cntPointsAll * 100));
            }
        }
    }

    private void aggregateDirectRad(Surface surface,
                                    SurfacePoint surfacePoint) throws Error {

        // @formatter:off
        // aggregate results for each surface point
        Map<Integer, Double> directRad = notIntersectedSunRays
          .parallelStream()
          .map(e -> (SunPoint) e.getSkyPoint())
          .collect(
            Collectors.groupingByConcurrent(
              SunPoint::getMonth,
              Collectors.summingDouble(s -> {
                  return
                    s.getDirectRad() *
                      Ray.incidenceAngle(
                        surface.getAzimut(),
                        surface.getZenit(),
                        s.getAzimut(),
                        s.getZenit());
              })));
        // @formatter:on

        // write results to surface point
        Double temp = null;
        if (directRad != null) {
            for (int i = 1; i <= 12; i++) {
                if ((temp = directRad.get(i)) != null)
                    surfacePoint.getResultSet().setDirectRad(i, temp);
            }
        }
    }

    private void aggregateDiffuseRad(Surface surface,
                                     SurfacePoint surfacePoint) throws Error {

        // @formatter:off
        Map<Integer, Double> diffRadMonths = sun.diffuseRadMonths();
        // for all months
        for (int i = 1; i <= 12; i++) {

            final int month = i;
            final double rad = diffRadMonths.get(i);
            double res = notIntersectedHemisphereRays
              .parallelStream()
              .map(r -> (HemispherePoint) r.getSkyPoint())
              .mapToDouble(hp -> {
                  return
                    hp.getWeightdiff() *
                      Ray.incidenceAngle(
                        surface.getAzimut(),
                        surface.getZenit(),
                        hp.getAzimut(),
                        hp.getZenit()) *
                      rad;
              })
              .sum();

            surfacePoint.getResultSet().setDiffuseRad(month, res);
        }
        // @formatter:on
    }

    private void aggregateSkyViewFactor(Surface surface,
                                        SurfacePoint surfacePoint) throws Error {

        // @formatter:off
        double svf = notIntersectedHemisphereRays
          .parallelStream()
          .map(r -> (HemispherePoint) r.getSkyPoint())
          .mapToDouble(HemispherePoint::getArea)
          .sum();

        // @formatter:on

        surfacePoint.getResultSet().setSkyViewFactor(svf);
    }

    private boolean doIntersection(Ray ray) throws Error {
        // For all indices
        for (Octree oc : inters_geom.getIndices().getIndices()) {
            // retrieve triangles from index
            List<Triangle> triangles = new ArrayList<>();
            oc.retrieve(triangles, ray);
            cntIndexHits++;

            // Ray  - triangle intersection
            for (Triangle triangle : triangles) {
                cntTestsPerformed++;
                if (IntersectionRayTriangle.intersect(ray, triangle))
                    return true;
            }
        }
        cntRaysNotIntersected++;
        return false;
    }

    private void cleanupForNewPoint() {
        notIntersectedSunRays.clear();
        notIntersectedHemisphereRays.clear();
    }

    // getter -------------------------------------------------------------------
    public String getName() {
        return name;
    }

    public IntersectionGeometries getInters_geom() {
        return inters_geom;
    }

    // setter -------------------------------------------------------------------
    public void setName(String name) {
        this.name = name;
    }
}
