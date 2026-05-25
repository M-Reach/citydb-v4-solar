package util;

public enum FilePath {
    // sunpoint -----------------------------------------------------------------
    SQLFKT_SUNPOINTS("sql/sunpoint/FUNCTION_sunpoints.sql"),
    SQLFKT_SUNPOSITIONS("sql/sunpoint/FUNCTION_sun_positions.sql"),
    CREATE_TABLE_POSITION_OF_SUN("sql/sunpoint/CREATE_TABLE_position_of_sun.sql"),
    CALL_MAKE_SUNPOINTS("sql/sunpoint/AUFRUF_Sonnenstaende.sql"),
    CREATE_INDEX_position_of_sun("sql/sunpoint/CREATE_INDEX_position_of_sun.sql"),

    // hemisphere ---------------------------------------------------------------
    CREATE_TABLE_HEMISPHERE("sql/hemisphere/CREATE_TABLE_hemisphere.sql"),
    SQLFKT_SKYHALFDOME("sql/hemisphere/FUNCTION_SKY_HALFDOME.sql"),
    CALL_MAKE_HEMISPHERE("sql/hemisphere/AUFRUF_FUNCTION_SKY_HEMISPHERE.sql"),
    CREATE_INDEX_hemisphere("sql/hemisphere/CREATE_INDEX_hemisphere.sql"),
    SQLFKT_MidPointZMin("sql/util/SQLFKT_midPointZMin.sql"),

    // pointgrid ----------------------------------------------------------------
    SQLFKT_create_triangles("sql/pointgrid/FUNCTION_create_triangles.sql"),
    SQLFKT_flatroof_direction("sql/pointgrid/FUNCTION_flatroof_direction.sql"),
    SQLFKT_normalvector("sql/pointgrid/FUNCTION_normalvector.sql"),
    SQLFKT_roof_points("sql/pointgrid/FUNCTION_roof_points.sql"),
    SQLFKT_roof_points2("sql/pointgrid/FUNCTION_roof_points2.sql"),
    SQLFKT_wall_points("sql/pointgrid/FUNCTION_wall_points.sql"),
    SQLFKT_wall_points2("sql/pointgrid/FUNCTION_wall_points2.sql"),
    CREATE_INDEX_wallsurface("sql/pointgrid/CREATE_INDEX_wallsurface.sql"),
    CREATE_INDEX_roofsurface("sql/pointgrid/CREATE_INDEX_roofsurface.sql"),
    CREATE_INDEX_wallpoint("sql/pointgrid/CREATE_INDEX_wallpoint.sql"),
    CREATE_INDEX_roofpoint("sql/pointgrid/CREATE_INDEX_roofpoint.sql"),
    CREATE_SEQUENCE_wallpoint_wp_id(
      "sql/pointgrid/CREATE_SEQUENCE_wallpoint_wp_id.sql"),
    CREATE_SEQUENCE_roofpoint_rp_id(
      "sql/pointgrid/CREATE_SEQUENCE_roofpoint_rp_id.sql"),

    // citygml ------------------------------------------------------------------
    GET_LOD2_BuildingInstallations("sql/tiling/getLOD2_BuildingInstallation.sql"),
    GET_LOD2_SolitaryVegetationObjects(
      "sql/tiling/getLOD2_SolitaryVegetationObjects.sql"),
    GET_LOD2_BLDG_MultiSurface("sql/tiling/getLOD2_BldgMultiSurface.sql"),

    // util ---------------------------------------------------------------------
    GET_MID_POINT_OF_BUILDINGS("sql/util/buildings_center.sql"),
    CREATE_TABLE_surfaces("sql/util/CREATE_TABLE_surfaces.sql"),
    CREATE_INDEX_surfaces("sql/util/CREATE_INDEX_surfaces.sql"),

    // nasa calibration ---------------------------------------------------------
    CREATE_TABLE_calibration_values("sql/calibration/TABLE_calibration.sql"),
    CHECK_calibration_values("sql/calibration/eval_check_radvals.sql"),
    GET_CSV_CALIBRATION_GLOBAL("csv/global_radiation.txt"),
    GET_CSV_CALIBRATION_DIFFUSE("csv/diffuse_radiation.txt"),

    // cleanup-------------------------------------------------------------------
    SQLFKT_drop_function("sql/util/SQLFKT_drop_function.sql"),
    CLEANUP_tables("sql/util/CLEANUP_tables.sql"),
    CLEANUP_functions("sql/util/CLEANUP_functions.sql"),
    CLEANUP_all("sql/util/CLEANUP_all.sql"),
    SQLFKT_dropSchema("sql/util/SQLFKT_dropSchema.sql"),

    // results ------------------------------------------------------------------
    CLEANUP_GENATTRIB("sql/genattrib/CLEANUP_GENATTRIB.sql"),
    CREATE_TABLE_intersection("sql/result/CREATE_TABLE_intersection.sql"),
    INSERT_intersection("sql/result/INSERT_intersection.sql"),
    CREATE_INDEX_intersection("sql/result/CREATE_INDEX_intersection.sql"),
    SQLFKT_incidence_angle("sql/result/incidence_angle.sql"),
    SQLFKT_incidence_angle2("sql/result/incidence_angle2.sql"),
    CREATE_TABLE_results_points("sql/result/CREATE_TABLE_results_points.sql"),
    CREATE_INDEX_results_points("sql/result/CREATE_INDEX_results_points.sql"),
    UPDATE_TABLE_results_points("sql/result/UPDATE_TABLE_results_points.sql"),
    CREATE_VIEW_results_points_gmlid(
      "sql/result/CREATE_VIEW_results_points_gmlid.sql"),
    ADD_GEOM_results_points("sql/result/ADD_GEOM_results_points.sql"),
    CREATE_VIEW_results_points_gmlid_year(
      "sql/result/CREATE_VIEW_results_points_gmlid_year.sql"),
    UPDATE_COLUMN_SRID("sql/result/UPDATE_SRID.sql"),

    // tiling -------------------------------------------------------------------
    CLEANUP_tables_tiling("sql/tiling/CLEANUP_tables_tiling.sql"),
    EXTENT_total_area("sql/tiling/EXTENT_total_area.sql"),
    EXTENT_calc_gmlids("sql/tiling/EXTENT_calc_gmlids.sql"),
    GET_LOD1_SOLID_TILE("sql/tiling/getBldg_LoD1Solid_tile.sql"),
    GET_LOD2_WALLSROOFS_TILE("sql/tiling/getLOD2_WallsRoofs_tile.sql"),
    GET_LOD2_SURFACES_WALL_TILE("sql/tiling/getLOD2_Surfaces_wall_tile.sql"),
    GET_LOD2_SURFACES_ROOF_TILE("sql/tiling/getLOD2_Surfaces_roof_tile.sql"),
    GET_Tin_Relief_Tile("sql/tiling/getTin_Relief_Tile.sql"),
    GET_LOD2_GenericCityObjectBrep(
      "sql/tiling/getLOD2_GenericCityObjectBrep.sql"),
    GET_DGM_Tile("sql/tiling/getDGMTile.sql"),
    INSERT_INTO_DGM("sql/tiling/insertIntoDGM.sql"),
    GET_LOD2_BRIDGE_TILE("sql/tiling/getLOD2_BridgeMultiSurface.sql"),
    CREATE_TABLE_tilingbboxes("sql/tiling/CREATE_TABLE_tilingbboxes.sql"),
    INSERT_INTO_tilingbboxes("sql/tiling/INSERT_INTO_tilingbboxes.sql"),
    SQLFKT_roofsurface_pointgrid_tiling(
      "sql/tiling/FUNCTION_roofsurface_pointgrid_tiling.sql"),
    SQLFKT_wallsurface_pointgrid_tiling(
      "sql/tiling/FUNCTION_wallsurface_pointgrid_tiling.sql"),
    isBldgInTile("sql/tiling/isBldgInTile.sql"),
    isBldgGMLIDinTile("sql/tiling/isBldgGMLIDinTile.sql"),
    getNextTile("sql/tiling/getNextTile.sql"),
    setTileProcessingStatus("sql/tiling/setTileProcessingStatus.sql"),
    setTileProcessingStatusReduceRetries("sql/tiling/setTileProcessingStatusReduceRetries.sql"),
    CREATE_TABLE_TILE_BLDB("sql/tiling/TILE_BLDG.sql"),
    CREATE_TABLE_TILE_BLDB_TESTRUN("sql/tiling/TILE_BLDG_testrun.sql"),

    // texture ------------------------------------------------------------------
    SQLFKT_texture_coordinates("sql/texture/FUNCTION_texture_coordinates.sql"),
    GET_TEXTURES_global_month("sql/texture/GET_TEXTURE_global_month.sql"),
    GET_TEXTURES_global_year("sql/texture/GET_TEXTURE_global_year.sql"),
    GET_TEXTURES_svf_max("sql/texture/GET_TEXTURE_svf_max.sql"),
    TRUNCATE_APPEARANCE("sql/texture/TRUNCATE_appearance.sql"),
    GET_BOUNDS_GLOBALRAD_MONTH("sql/texture/getBoundsGlobalradMonth.sql"),
    GET_BOUNDS_GLOBALRAD_YEAR("sql/texture/getBoundsGlobalradYear.sql"),
    SQLFKT_update_texture_coordinates("sql/texture/FUNCTION_update_texture_coordinates.sql"),
    SQLFKT_UPDATE_poingrid_roof("sql/texture/FUNCTION_UPDATE_pointgrid_roof.sql"),
    SQLFKT_UPDATE_poingrid_wall("sql/texture/FUNCTION_UPDATE_pointgrid_wall.sql"),
    GET_APPEARANCE_THEMES("sql/texture/getApperanceThemes.sql"),

    // export -------------------------------------------------------------------
    COPYOUT_year("sql/copyOut/copyPointResultsYear.sql"),
    COPYOUT_monthly("sql/copyOut/copyPointResultsMonthly.sql"),
    COPYOUT_full_gmlid("sql/copyOut/copyPointResultsTableGMLID.sql"),

    // default config files -----------------------------------------------------
    CONFIG_DEFAULT_FULL("/xml/default_config_full.xml"),
    CONFIG_DEFAULT_NODB("/xml/default_config_noDB.xml");

    private final String path;

    FilePath(final String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
