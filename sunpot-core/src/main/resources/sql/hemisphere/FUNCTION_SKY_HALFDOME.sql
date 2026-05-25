CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.sky_halfdome(step_a float, step_z double precision, ang_offset double precision, radius double precision, srid int) RETURNS void AS $$
DECLARE
start_a double precision;         -- AZIMUTH START ANGLE
start_z double precision;         -- ZENITH START ANGLE
dist double precision;            -- RADIUS OF THE HEMISPHERE
height_n double precision;        -- HIGHT OF THE LOWER SKY SECTOR BOUDNARY
height_p double precision;        -- HIGHT OF THE UPPER SKY SECTOR BOUDNARY
zen_n double precision;           -- LOWER ZENITH ANGLE OF THE SKY SECTOR
zen_p double precision;           -- UPPER ZENITH ANGLE OF THE SKY SECTOR
weight_diff double precision;     -- AMOUNT OF DIFFUSE RADIATION SCATTERED FROM THE SKY SECTOR IN RELATION TO THE WHOLE HEMISPHERE
area double precision;            -- SKY SECTOR AREA
area2 double precision;           -- BELT AREA ROUND THE HEMISPHERE (BETWEEN zen_n AND zen_p)
area_halfdome double precision;   -- HEMISPHERE AREA
zen_calc double precision;        -- ZENITH ANGLE FOR CALCULATIONS
azi_calc double precision;        -- AZIMUTH ANGLE FOR CALCULATIONS
zen_add double precision;         -- HALF STEP RANGE IN ZENITH
diff double precision;            -- HEIGHT DIFFERENCE BETWEEN SKY SECTOR BOUNDARIES
count_a double precision;         -- COUNTER
count_z double precision;         -- COUNTER
count_a2 int;                     -- COUNTER
count_z2 int;                     -- COUNTER
x_val double precision;           -- X-COORDINATE
y_val double precision;           -- X-COORDINATE
z_val double precision;           -- Z-COORDINATE
circumference double precision;   -- PERIMETER OF HEMISPHERE
dist2 double precision;           -- DISTANCE FOR COORDINATE CALCULATIONS
azi_point_dist double precision;  -- DISTANCE BETWEEN TWO HORIZONTAL NEIGHBOURED SKY POINTS; REQUIREMENT:

x double precision;               --MIDPOINT COORDINATES OF THE CITY MODEL
y double precision;
z double precision;
midPointZmin geometry;

BEGIN

midPointZmin := (SELECT $$$SCHEMA$$$.midPointZMin());

x := (SELECT ST_X(midPointZMin));
y := (SELECT ST_Y(midPointZMin));
z := (SELECT ST_Z(midPointZMin));
---------------------------------------------------------
start_a := 0.0;       -- START AZIMUTH ANGLE
start_z := 0.0;       -- START ZENITH ANGLE
dist := radius;       -- HEMISPHERE RADIUS


count_z := round(1.5707963267949/step_z);
count_z2 := count_z;
step_z := 1.5707963267949/count_z;
count_a := round(6.28318530717959/step_a);
step_a := 6.28318530717959/count_a;
count_a2 := count_a;

zen_add := step_z/2;
zen_calc := start_z + zen_add;
azi_calc := start_a;
---------------------------------------------------------

dist2 := cos(zen_calc) * dist;
circumference := 2*dist2*pi();
azi_point_dist := circumference/count_a;
area_halfdome := 2*(dist^2)*3.14159265359;
---------------------------------------------------------

FOR i IN 1..count_z2 LOOP
  FOR j IN 1..count_a2 LOOP
  
    ---------------------------------------------------------
    IF zen_calc - zen_add < 0
      THEN
      zen_n := 0.0;
      ELSE
      zen_n := zen_calc - zen_add;
    END IF;
    ---------------------------------
    IF zen_calc + zen_add > 1.5707963267949
      THEN
      zen_p := 1.5707963267949;
      ELSE
      zen_p := zen_calc + zen_add;
    END IF;
    ---------------------------------------------------------

    height_n := dist-(sin(zen_n)*dist);
    height_p := dist-(sin(zen_p)*dist);
    diff := height_n - height_p;
    area2 := 2*dist*diff*pi(); 
    area := area2/(area_halfdome*count_a);
    weight_diff := (2*cos(zen_n)+cos(2*(zen_n))-2*cos((zen_p))-cos(2*(zen_p)))/(4*count_a);

    ---------------------------------------------------------
    x_val := x+dist2*sin(azi_calc);
    y_val := y+dist2*cos(azi_calc);
    z_val := z+dist*sin(zen_calc);
    ---------------------------------------------------------

    INSERT INTO $$$SCHEMA$$$.hemisphere (x, y, z, azimut, zenit, area, weight_diff, geom) VALUES
    (x_val, y_val, z_val, azi_calc, zen_calc, area, weight_diff, ST_SetSRID((ST_MakePoint(x_val, y_val, z_val)), srid));

    ---------------------------------------------------------

    azi_calc := azi_calc + step_a;
    
  END LOOP;
  azi_calc := 6.28318530717959 - azi_calc + ang_offset*i;
  zen_calc := zen_calc + step_z;
  dist2 := cos(zen_calc) * dist;
  circumference := 2*dist2*pi();
  count_a := round(circumference/azi_point_dist);
  count_a2 := count_a;
  step_a := 6.28318530717959/count_a;
END LOOP;

END;
$$ LANGUAGE plpgsql;
