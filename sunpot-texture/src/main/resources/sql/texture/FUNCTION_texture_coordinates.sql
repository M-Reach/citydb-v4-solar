-- Function returns the polygon with texture coordinates
CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.texture_coordinates(geome geometry, gridconst integer, x_min double precision, x_max double precision, y_min double precision, y_max double precision) RETURNS geometry AS $texturepolygon$
DECLARE
dx double precision;
dy double precision;
texturepolygon geometry;
exteriorline geometry;
interiorline geometry;
point geometry;
numinteriorrings int;
interiorrings geometry ARRAY DEFAULT '{}';
BEGIN
numinteriorrings := st_numinteriorrings(geome);
dx := x_max - x_min;
dy := y_max - y_min;
exteriorline := ST_makeline(ST_GeomFromText('LINESTRING EMPTY'));
FOR
point in SELECT dp.geom FROM ST_DumpPoints(st_force2D(st_exteriorring(geome))) AS dp
LOOP
	exteriorline := st_addpoint(exteriorline,ST_MakePoint(
		(st_x(point) - x_min)/dx,
		(st_y(point) - y_min)/dy
	));
	
END LOOP;
IF numinteriorrings>0 THEN
	FOR i IN 1..numinteriorrings LOOP 
		interiorline := ST_makeline(ST_GeomFromText('LINESTRING EMPTY'));
		FOR point in SELECT dp.geom FROM ST_DumpPoints(st_force2D(st_interiorringn(geome, i))) AS dp LOOP
			interiorline := st_addpoint(interiorline,ST_MakePoint(
				(st_x(point) - x_min)/dx,
				(st_y(point) - y_min)/dy
			));
		END LOOP;	
		interiorrings := interiorrings || interiorline;
	END LOOP;
END IF;
texturepolygon := ST_MakePolygon(exteriorline, interiorrings);
RETURN texturepolygon;
END;
$texturepolygon$ LANGUAGE plpgsql;
