-- function normal vector -----------------------------------------------------
--    Compute the normal vector to the given geometry.
--    The geometry is first simplified using Visvalingam-Whyatt algorithm.
--    Tolerance is set to 9.000.000.000m.
-------------------------------------------------------------------------------
--  IN
--    id     integer     id of the geometry     
--    ge     geometry    the geometry
--  RETURN
--    point  geometry    the normal vector of the geometry represented as point
--
--  WARNING
--    This function wirtes its result to the table normalen (id, hx, hy,hz);
--    UNOPTIMIZED VERSION WITH DEBUG MESSAGES
-------------------------------------------------------------------------------
DROP FUNCTION IF EXISTS $$$SCHEMA$$$.normalvector(bigint, geometry);
CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.normalvector(
  id bigint, 
  ge geometry, 
  OUT nx double precision, 
  OUT ny double precision, 
  OUT nz double precision) AS 
$$
DECLARE

ux double precision;
uy double precision;
uz double precision;

vx double precision;
vy double precision;
vz double precision;

tolerance double precision;

npoints integer;
points geometry[];

BEGIN
-- init vars
tolerance := 9000000000;    -- 9.000.000.000 m

-- simplify geom to triangle and dump points of exterior ring of to point array
points := (
  SELECT
     array_agg((gd).geom) geomarray
  FROM 
    (SELECT ST_DumpPoints(ST_ExteriorRing(ST_SimplifyVW(ge, tolerance)))gd) gd
);

npoints := array_length(points,1);

-- compute vectors: u = 1 -> 3, v = 1 -> 2
ux = (SELECT ST_X(points[npoints-1])) - (SELECT ST_X(points[1]));
uy = (SELECT ST_Y(points[npoints-1])) - (SELECT ST_Y(points[1]));
uz = (SELECT ST_Z(points[npoints-1])) - (SELECT ST_Z(points[1]));

vx = (SELECT ST_X(points[2])) - (SELECT ST_X(points[1]));
vy = (SELECT ST_Y(points[2])) - (SELECT ST_Y(points[1]));
vz = (SELECT ST_Z(points[2])) - (SELECT ST_Z(points[1]));

-- compute normal vector with cross product: u x v = n
nx := uy*vz - uz*vy;
ny := uz*vx - ux*vz;
nz := ux*vy - uy*vx;

INSERT INTO $$$SCHEMA$$$.normalen SELECT id,nx,ny,nz;
END;
$$
LANGUAGE plpgsql;

-- function normal vector -----------------------------------------------------
--    Compute the normal vector to the given geometry.
--    The geometry is first simplified using Visvalingam-Whyatt algorithm.
--    Tolerance is set to 9.000.000.000m.
-------------------------------------------------------------------------------
--  IN
--    ge     geometry    the geometry
--  RETURN
--    point  geometry    the normal vector of the geometry represented as point
-------------------------------------------------------------------------------
DROP FUNCTION IF EXISTS $$$SCHEMA$$$.normalvector(geometry);
CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.normalvector(ge geometry) RETURNS geometry AS
$$
DECLARE

ux double precision;
uy double precision;
uz double precision;

vx double precision;
vy double precision;
vz double precision;

nx double precision;
ny double precision;
nz double precision;

tolerance double precision;

npoints integer;
points geometry[];

BEGIN
-- init vars
tolerance := 9000000000;    -- 9.000.000.000 m

-- simplify geom to triangle and dump points of exterior ring of to point array
points := (
  SELECT
    array_agg((gd).geom) geomarray
  FROM
    (SELECT ST_DumpPoints(ST_ExteriorRing(ST_SimplifyVW(ge, tolerance)))gd) gd
);

npoints := array_length(points,1);

-- compute vectors: u = 1 -> 3, v = 1 -> 2
ux = (SELECT ST_X(points[npoints-1])) - (SELECT ST_X(points[1]));
uy = (SELECT ST_Y(points[npoints-1])) - (SELECT ST_Y(points[1]));
uz = (SELECT ST_Z(points[npoints-1])) - (SELECT ST_Z(points[1]));

vx = (SELECT ST_X(points[2])) - (SELECT ST_X(points[1]));
vy = (SELECT ST_Y(points[2])) - (SELECT ST_Y(points[1]));
vz = (SELECT ST_Z(points[2])) - (SELECT ST_Z(points[1]));

-- compute normal vector with cross product: u x v = n
nx := uy*vz - uz*vy;
ny := uz*vx - ux*vz;
nz := ux*vy - uy*vx;

RETURN ST_MakePoint(nx,ny,nz);
END;
$$
LANGUAGE plpgsql;

-- function normal vector -----------------------------------------------------
--    Compute the normalized normal vector to the given geometry.
--    The geometry is first simplified using Visvalingam-Whyatt algorithm.
--    Tolerance is set to 9.000.000.000m.
-------------------------------------------------------------------------------
--  IN
--    ge     geometry    the geometry
--  RETURN
--    point  geometry    the normalized normal vector of the geometry represented
--    as point
-------------------------------------------------------------------------------
DROP FUNCTION IF EXISTS $$$SCHEMA$$$.normalvector_norm(geometry);
CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.normalvector_norm(ge geometry) RETURNS geometry AS
$$
DECLARE

ux double precision;
uy double precision;
uz double precision;

vx double precision;
vy double precision;
vz double precision;

nx double precision;
ny double precision;
nz double precision;

tolerance double precision;
len double precision;

npoints integer;
points geometry[];

BEGIN
-- init vars
tolerance := 9000000000;    -- 9.000.000.000 m

-- simplify geom to triangle and dump points of exterior ring of to point array
points := (
  SELECT
    array_agg((gd).geom) geomarray
  FROM
    (SELECT ST_DumpPoints(ST_ExteriorRing(ST_SimplifyVW(ge, tolerance)))gd) gd
);

npoints := array_length(points,1);

-- compute vectors: u = 1 -> 3, v = 1 -> 2
ux = (SELECT ST_X(points[npoints-1])) - (SELECT ST_X(points[1]));
uy = (SELECT ST_Y(points[npoints-1])) - (SELECT ST_Y(points[1]));
uz = (SELECT ST_Z(points[npoints-1])) - (SELECT ST_Z(points[1]));

vx = (SELECT ST_X(points[2])) - (SELECT ST_X(points[1]));
vy = (SELECT ST_Y(points[2])) - (SELECT ST_Y(points[1]));
vz = (SELECT ST_Z(points[2])) - (SELECT ST_Z(points[1]));

-- compute normal vector with cross product: u x v = n
nx := uy*vz - uz*vy;
ny := uz*vx - ux*vz;
nz := ux*vy - uy*vx;

-- Normalize vector
len := sqrt(nx^2 + ny^2 + nz^2);
RETURN ST_MakePoint(nx/len,ny/len,nz/len);

END;
$$
LANGUAGE plpgsql;