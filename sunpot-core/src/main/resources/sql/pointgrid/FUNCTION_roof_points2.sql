CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.roof_points2(orig geometry, id bigint, z double precision, offse double precision, gridconstant integer) RETURNS void AS
$$

DECLARE 

point geometry;

-- max and min values of texture bbox
px_min double precision;
px_max double precision;
py_min double precision;
py_max double precision;

BEGIN

  point := st_translate(st_force3d(st_pointonsurface(orig)),0,0,z + offse);
  
  px_min := st_xmin(st_envelope(orig));
  px_max := st_xmax(st_envelope(orig));
  py_min := st_ymin(st_envelope(orig));
  py_max := st_ymax(st_envelope(orig));

  INSERT INTO $$$SCHEMA$$$.point_grid_roof (surface_id, geometry, i, j, imax, jmax, geom_texture)
  SELECT 
	id, 
	point,
	0,
	0,
	0,
	0,
	$$$SCHEMA$$$.texture_coordinates(orig, gridconstant, px_min, px_max, py_min, py_max);
		
  EXCEPTION
  WHEN SQLSTATE 'XX000' then
    CREATE TABLE IF NOT EXISTS sunpot.geom_errors (
      id bigint NOT NULL,
      objectclass_id int,
      geom geometry,
      sqlerrorcode varchar(50),
      sqlerrormsg varchar(1000)
   );
   
   INSERT INTO sunpot.geom_errors VALUES (id, 34, orig, SQLSTATE, SQLERRM);
END;
$$ LANGUAGE plpgsql;
