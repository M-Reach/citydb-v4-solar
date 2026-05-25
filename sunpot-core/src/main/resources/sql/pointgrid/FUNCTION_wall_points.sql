CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.wall_points(ge geometry, orig geometry, id bigint, x_min double precision, y_min double precision, x_max double precision, y_max double precision, gridconstant integer, z double precision, offse double precision, srid int) RETURNS void AS $$

-------------------------------------------------------------------------------------
DECLARE 

anz_x int;
anz_y int;

length_x double precision;
length_y double precision;

off_x double precision;
off_y double precision;

-- texture bbox
p_min geometry;
p_max geometry;

-- max and min values of texture bbox
px_min double precision;
px_max double precision;
py_min double precision;
py_max double precision;

-- iterator for pointgrid
x int;
y int;
-------------------------------------------------------------------------------------

BEGIN
length_x := abs(x_max - x_min);
length_y := abs(y_max - y_min);

anz_x := ceil((100.0*length_x)/gridconstant)*1.0;
anz_y := ceil((100.0*length_y)/gridconstant)*1.0;

off_x := (gridconstant/100.0)/2.0;
off_y := (gridconstant/100.0)/2.0;

p_min := ST_SetSRID(ST_MAKEPOINT((x_min + off_x + 0), (y_min + off_y + 0)), srid);
p_max := ST_SetSRID(ST_MAKEPOINT((x_min + off_x + ((anz_x*gridconstant)/100.0)), (y_min + off_y + ((anz_y*gridconstant)/100.0))), srid);

px_min := st_x(p_min)-off_x;
px_max := st_x(p_max)+off_x;
py_min := st_y(p_min)-off_y;
py_max := st_y(p_max)+off_y;

FOR
x in SELECT * FROM generate_series(0, (anz_x*gridconstant), gridconstant)
LOOP
  FOR 
  y in SELECT * FROM generate_series (0, (anz_y*gridconstant), gridconstant)
  LOOP   
    INSERT INTO $$$SCHEMA$$$.point_grid_wall (surface_id, geometry, i, j, imax, jmax, geom_texture)
    SELECT
      id,
      ST_SetSRID(ST_MAKEPOINT((x_min + off_x + x/100.0), (y_min + off_y + y/100.0), z + offse), srid),
      x/gridconstant,
      y/gridconstant,
      anz_x,
      anz_y,
      $$$SCHEMA$$$.texture_coordinates(orig, gridconstant, px_min, px_max, py_min, py_max)
      WHERE ST_INTERSECTS(orig, ST_SetSRID(ST_MAKEPOINT((x_min + off_x + x/100.0), (y_min + off_y + y/100.0), z + offse), srid));
  END LOOP;
END LOOP;
RETURN;
END;
$$ LANGUAGE plpgsql;
