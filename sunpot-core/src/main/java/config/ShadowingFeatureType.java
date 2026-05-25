package config;

import java.util.EnumSet;


public enum ShadowingFeatureType {
    LoD2WallRoof,
    LoD2BldgMultiSurface,
    LoD2BuildingInstallation,
    LoD2SolitaryVegetationObject,
    LoD2GenericCityObjectBrep,
    LoD1BldgSolid,
    TIN,
    DGM,
    Bridge;

    // public fields ------------------------------------------------------------
    public static final EnumSet<ShadowingFeatureType> ALL_OPTS = EnumSet
      .allOf(ShadowingFeatureType.class);
}
