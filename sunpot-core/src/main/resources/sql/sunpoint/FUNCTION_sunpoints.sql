CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.sunpoints(year_in int, leapyear boolean, step_d int, step_h real, latitude double precision, longitude double precision, timezone int, radius double precision, srid int) RETURNS void AS $$
-- HIGHEST TIME RESOLUTION FOR CREATING A SERIES OF SUNPOSITIONS: 3600 sec / 100000 = 0.036 sec;
DECLARE

day_in integer;
day_max integer;
day_val integer;
hour_in real;
month_in integer;
hour_count real;

x double precision;               --MIDPOINT COORDINATES OF THE CITY MODEL
y double precision;
z double precision;
midPointZmin geometry;

BEGIN

IF NOT leapyear THEN
  day_max := 365;
  ELSE 
  day_max := 366;
END IF;
step_h = (1/step_h);
hour_count := (24/step_h);
step_h := round(100000*(hour_count/24));
day_val := 1;
hour_in := 0.0;

-- Calc MidPoint
midPointZmin := (SELECT $$$SCHEMA$$$.midPointZMin());

x := (SELECT ST_X(midPointZMin));
y := (SELECT ST_Y(midPointZMin));
z := (SELECT ST_Z(midPointZMin));
---------------------------------------------------------

FOR i IN 1..day_max BY step_d LOOP
  FOR j IN 1..2400000 BY step_h LOOP

  IF NOT leapyear THEN
      IF day_val >= 1 AND day_val <= 31
      THEN
      month_in := 1;
      day_in := day_val;
      -----------------------------------------
      ELSIF day_val >= 32 AND day_val <= 59
      THEN
      month_in := 2;
      day_in := day_val-31;
      -----------------------------------------
      ELSIF day_val >= 60 AND day_val <= 90
      THEN
      month_in := 3;
      day_in := day_val-59;
      -----------------------------------------
      ELSIF day_val >= 91 AND day_val <= 120
      THEN
      month_in := 4;
      day_in := day_val-90;
      -----------------------------------------
      ELSIF day_val >= 121 AND day_val <= 151
      THEN
      month_in := 5;
      day_in := day_val-120;
      -----------------------------------------
      ELSIF day_val >= 152 AND day_val <= 181
      THEN
      month_in := 6;
      day_in := day_val-151;
      -----------------------------------------
      ELSIF day_val >= 182 AND day_val <= 212
      THEN
      month_in := 7;
      day_in := day_val-181;
      -----------------------------------------
      ELSIF day_val >= 213 AND day_val <= 243
      THEN
      month_in := 8;
      day_in := day_val-212;
      -----------------------------------------
      ELSIF day_val >= 244 AND day_val <= 273
      THEN
      month_in := 9;
      day_in := day_val-243;
      -----------------------------------------
      ELSIF day_val >= 274 AND day_val <= 304
      THEN
      month_in := 10;
      day_in := day_val-273;
      -----------------------------------------
      ELSIF day_val >= 305 AND day_val <= 334
      THEN
      month_in := 11;
      day_in := day_val-304;
      -----------------------------------------
      ELSIF day_val >= 335 AND day_val <= 365
      THEN
      month_in := 12;
      day_in := day_val-334;
      ELSE
      RAISE NOTICE 'ERROR';
      END IF;
      
    ELSE  IF day_val >= 1 AND day_val <= 31
      THEN
      month_in := 1;
      day_in := day_val;
      -----------------------------------------
      ELSIF day_val >= 32 AND day_val <= 60
      THEN
      month_in := 2;
      day_in := day_val-31;
      -----------------------------------------
      ELSIF day_val >= 61 AND day_val <= 91
      THEN
      month_in := 3;
      day_in := day_val-60;
      -----------------------------------------
      ELSIF day_val >= 92 AND day_val <= 121
      THEN
      month_in := 4;
      day_in := day_val-91;
      -----------------------------------------
      ELSIF day_val >= 122 AND day_val <= 152
      THEN
      month_in := 5;
      day_in := day_val-121;
      -----------------------------------------
      ELSIF day_val >= 153 AND day_val <= 182
      THEN
      month_in := 6;
      day_in := day_val-152;
      -----------------------------------------
      ELSIF day_val >= 183 AND day_val <= 213
      THEN
      month_in := 7;
      day_in := day_val-182;
      -----------------------------------------
      ELSIF day_val >= 214 AND day_val <= 244
      THEN
      month_in := 8;
      day_in := day_val-213;
      -----------------------------------------
      ELSIF day_val >= 245 AND day_val <= 274
      THEN
      month_in := 9;
      day_in := day_val-244;
      -----------------------------------------
      ELSIF day_val >= 275 AND day_val <= 305
      THEN
      month_in := 10;
      day_in := day_val-274;
      -----------------------------------------
      ELSIF day_val >= 306 AND day_val <= 335
      THEN
      month_in := 11;
      day_in := day_val-305;
      -----------------------------------------
      ELSIF day_val >= 336 AND day_val <= 366
      THEN
      month_in := 12;
      day_in := day_val-335;
      ELSE
      RAISE NOTICE 'ERROR';
      END IF;
    END IF;
    
  PERFORM $$$SCHEMA$$$.sun_positions(year_in, month_in, day_in, hour_in, latitude, longitude, timezone, z, x, y, z, step_d*(100000/step_h), radius, srid);

  hour_in = hour_in + (step_h)/100000.0;
  END LOOP;
  hour_in := 0.0;
  day_val := day_val + step_d;
  
END LOOP;

-- DELETE NON VISIBLE SUN POINTS
DELETE FROM $$$SCHEMA$$$.position_of_sun WHERE zenith > pi()/2;
-- DELETE FROM position_of_sun WHERE m <= 0;

END;
$$ LANGUAGE plpgsql;
