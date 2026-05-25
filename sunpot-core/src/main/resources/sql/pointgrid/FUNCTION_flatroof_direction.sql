CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.flatroof_direction(id bigint, ge geometry) RETURNS void AS $$

DECLARE 
-------------------------------------------------------------
length double precision;
betrag double precision;

x1 double precision;
x2 double precision;

y1 double precision;
y2 double precision;

dir double precision;
-------------------------------------------------------------

BEGIN
-------------------------------------------------------------
betrag := 0.0;

FOR i IN 1..(SELECT max(v.pos) FROM (SELECT (gd).path[2] AS pos FROM (SELECT (st_dumppoints(ge)) AS gd) AS foo) AS v) - 1 LOOP

  x1 = (SELECT ST_X(v.geo) FROM (SELECT (gd).path[2] AS pos, (gd).geom AS geo FROM (SELECT (st_dumppoints(ge)) AS gd) AS foo) AS v WHERE pos = i);
  x2 = (SELECT ST_X(v.geo) FROM (SELECT (gd).path[2] AS pos, (gd).geom AS geo FROM (SELECT (st_dumppoints(ge)) AS gd) AS foo) AS v WHERE pos = i + 1);
  y1 = (SELECT ST_Y(v.geo) FROM (SELECT (gd).path[2] AS pos, (gd).geom AS geo FROM (SELECT (st_dumppoints(ge)) AS gd) AS foo) AS v WHERE pos = i);
  y2 = (SELECT ST_Y(v.geo) FROM (SELECT (gd).path[2] AS pos, (gd).geom AS geo FROM (SELECT (st_dumppoints(ge)) AS gd) AS foo) AS v WHERE pos = i + 1);

  length := sqrt((x1-x2)^2 + (y1-y2)^2);
  -------------------------------------------------------------
  IF length > betrag THEN
    betrag = length;
    dir = 2*pi() - atan2(y2-y1,x2-x1) + pi()/4;
  END IF;
  -------------------------------------------------------------
  UPDATE $$$SCHEMA$$$.roofsurface SET direction = dir WHERE surface_id = id;

END LOOP;
END;
$$
LANGUAGE plpgsql;