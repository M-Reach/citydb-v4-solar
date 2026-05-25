CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.midPointZMin() RETURNS geometry AS
$$
DECLARE
  srid int;
  xmin double precision;
  ymin double precision;
  zmin double precision;
  xmax double precision;
  ymax double precision;
  bbox box3d;
BEGIN
  bbox := (SELECT ST_3DExtent(sg.geometry) from surface_geometry sg);
  xmin := (SELECT ST_Xmin(bbox));
  ymin := (SELECT ST_Ymin(bbox));
  zmin := (SELECT ST_Zmin(bbox));
  xmax := (SELECT ST_Xmax(bbox));
  ymax := (SELECT ST_Ymax(bbox));
  srid := (SELECT ST_SRID(sg.geometry) from surface_geometry sg where sg.geometry is not null limit 1);
  RETURN ST_GeomFromText('PointZ('|| xmin+abs(xmax-xmin)/2 ||
  ' ' || ymin+abs(ymax-ymin)/2 || ' ' || zmin || ')',srid);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.midPointZMin(bbox box3d) RETURNS geometry AS
$$
DECLARE
  srid int;
  xmin double precision;
  ymin double precision;
  zmin double precision;
  xmax double precision;
  ymax double precision;
BEGIN
  
  xmin := (SELECT ST_Xmin(bbox));
  ymin := (SELECT ST_Ymin(bbox));
  zmin := (SELECT ST_Zmin(bbox));
  xmax := (SELECT ST_Xmax(bbox));
  ymax := (SELECT ST_Ymax(bbox));
  srid := (SELECT ST_SRID(sg.geometry) from surface_geometry sg where sg.geometry is not null limit 1);
  RETURN ST_GeomFromText('PointZ('|| xmin+abs(xmax-xmin)/2 || 
  ' ' || ymin+abs(ymax-ymin)/2 || ' ' || zmin || ')',srid);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.midPointZMin(bbox box3d, srid int) RETURNS geometry AS
$$
DECLARE
  xmin double precision;
  ymin double precision;
  zmin double precision;
  xmax double precision;
  ymax double precision;
BEGIN
  xmin := (SELECT ST_Xmin(bbox));
  ymin := (SELECT ST_Ymin(bbox));
  zmin := (SELECT ST_Zmin(bbox));
  xmax := (SELECT ST_Xmax(bbox));
  ymax := (SELECT ST_Ymax(bbox));
  RETURN ST_GeomFromText('PointZ('|| xmin+abs(xmax-xmin)/2 ||
   ' ' || ymin+abs(ymax-ymin)/2 || ' ' || zmin || ')',srid);
END;
$$ LANGUAGE plpgsql;