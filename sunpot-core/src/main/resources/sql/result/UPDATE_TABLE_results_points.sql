UPDATE $$$SCHEMA$$$.results_points
SET geom = ST_MAKEPOINT(x,y,z),
    geom_Texture = ST_GeomFromText(tex_coords_wkt);
