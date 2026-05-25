package config;

import calibration.source.DataSource;
import octree.IndexMapping;
import octree.OctreeConfig;
import org.citydb.api.concurrent.PoolSizeAdaptationStrategy;
import org.citydb.api.log.LogLevel;
import org.junit.Test;
import util.FilePath;

import javax.xml.bind.JAXB;
import java.util.ArrayList;
import java.util.Arrays;

public class SunPotConfigTest {
    // private members ----------------------------------------------------------
    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    @Test
    public void SunPotConfigMarshalTest() {

        ArrayList<ShadowingFeature> sf = new ArrayList<>();

        Arrays.stream(ShadowingFeatureType.values()).forEach(
          sft -> sf.add(new ShadowingFeature(sft))
        );


        ArrayList<String> gmlids_calc = new ArrayList<>();
        gmlids_calc.add("calc_id1");
        gmlids_calc.add("calc_id");
        gmlids_calc.add("calc_id3");

        ArrayList<String> gmlids_dgm = new ArrayList<>();
        gmlids_dgm.add("dgm_id");
        gmlids_dgm.add("dgm_id1");
        gmlids_dgm.add("dgm_id3");

        ArrayList<String> gmlids_tin = new ArrayList<>();
        gmlids_tin.add("id1");
        gmlids_tin.add("id");
        gmlids_tin.add("id3");

        sf.stream().filter(a -> a.getType() == ShadowingFeatureType.DGM)
          .findFirst()
          .ifPresent(a -> a.setGmlids(gmlids_dgm));

        sf.stream().filter(a -> a.getType() == ShadowingFeatureType.TIN)
          .findFirst()
          .ifPresent(a -> a.setGmlids(gmlids_tin));

        // Index config list
        OctreeConfig smallOct = new OctreeConfig();
        smallOct.setId(0);
        smallOct.setMaxlevels(9);
        smallOct.setMaxElements(100);

        OctreeConfig bigOct = new OctreeConfig();
        bigOct.setId(1);
        bigOct.setMaxlevels(6);
        bigOct.setMaxElements(200);

        ArrayList<OctreeConfig> indexConfigList = new ArrayList<>();
        indexConfigList.add(bigOct);
        indexConfigList.add(smallOct);

        ShadowingFeatureTypeListWrapper sftForBigIndex = new ShadowingFeatureTypeListWrapper();
        sftForBigIndex.getList().add(ShadowingFeatureType.DGM);

        ShadowingFeatureTypeListWrapper sftForSmallIndex = new ShadowingFeatureTypeListWrapper();
        sftForSmallIndex.getList().add(ShadowingFeatureType.LoD2WallRoof);
        sftForSmallIndex.getList().add(ShadowingFeatureType.TIN);
        sftForSmallIndex.getList().add(ShadowingFeatureType.LoD2SolitaryVegetationObject);
        sftForSmallIndex.getList().add(ShadowingFeatureType.LoD1BldgSolid);

        // Index mapping
        IndexMapping indexMappings = new IndexMapping();
        indexMappings.getIndexMap().put(0, sftForSmallIndex);
        indexMappings.getIndexMap().put(1, sftForBigIndex);

        SunpotConfig spc = new SunpotConfig(
          "1.2.3.4", 5432, "citydb", "postgres", "postgres",
          false, LogLevel.INFO,
          31468, 1.1, 1.2, 1E8, 2021, false, 1, 1f, 2,
          1E8, 0.21f, 0.157f, 0.05,
          200, 0.1, indexConfigList, indexMappings, false, 0.3, 0.1,
          DataSource.CSVNASA, "pathToCSV", true, true, false, false, false, 1,
          8, 4, PoolSizeAdaptationStrategy.STEPWISE, 10,
          1000, 10000, sf, gmlids_calc);

        System.out.println(spc.toString());
        spc.marshal(System.out);
    }

    @Test
    public void unmarshalTest() {

        SunpotConfig spc = JAXB.unmarshal(this.getClass().getResourceAsStream(
          FilePath.CONFIG_DEFAULT_FULL.getPath()), SunpotConfig.class);
        System.out.println(spc);
        spc.marshal(System.out);

    }
    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
}
