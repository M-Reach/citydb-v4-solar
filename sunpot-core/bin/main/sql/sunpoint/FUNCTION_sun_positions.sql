CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.sun_positions(year_in int, month_in int, day_in int, hour_in real, latitude double precision, longitude double precision, timezone int, elevation double precision, x double precision, y double precision, z double precision, intervall double precision, radius double precision, srid int) RETURNS void AS $$
/* [x,y,z] MIDPOINT-COORDINATES OF THE CITYMODEL
* [azi, zen] ANGLES DEFINING THE HEMISPHERE'S-POINT DIRECTION
*/

DECLARE
------------------------------------------------------------------------------------------------------------------------------------
------------------------------------------------------------DECLARATIONS------------------------------------------------------------
------------------------------------------------------------------------------------------------------------------------------------
-- BASIC COMPUTATION PARAMETERS

time_ut double precision;
time_tt double precision;
year_comp double precision;
month_comp double precision;
day_comp double precision;
hour_comp double precision;
delta_tau double precision;
omega double precision;
dist real;
dist2 real;

------------------------------------------------------------------------------------------------------------------------------------
------------------------------------------------------------------------------------------------------------------------------------
-- ALGORITHM SPECIFIC CALUCLATION PARAMETERS
alpha numeric;
delta numeric;
h numeric;
product double precision;

------------------------------------------------------------------------------------------------------------------------------------
------------------------------------------------------------------------------------------------------------------------------------
-- FINAL STEPS CALCULATION PARAMETERS

delta_r_e double precision;
azimuth double precision;
zenith double precision;
pressure double precision;
temperature double precision;
e_zero double precision;
delta_p_e double precision;
e_p double precision;
val numeric;

------------------------------------------------------------------------------------------------------------------------------------
------------------------------------------------------------------------------------------------------------------------------------
-- SUNPOINT CREATION PARAMETERS
x_val double precision;
y_val double precision;
z_val double precision;

m double precision;
direct_rad double precision;
diffuse_rad double precision;
normal_rad double precision;
prod double precision;
transmissivity double precision;
diffuse_amount double precision;
direct_rad_hor double precision;

------------------------------------------------------------------------------------------------------------------------------------
----------------------------------------------------------END DECLARATIONS----------------------------------------------------------
------------------------------------------------------------------------------------------------------------------------------------


BEGIN

------------------------------------------------------------------------------------------------------------------------------------
------------------------------------------------------------COMPUTATIONS------------------------------------------------------------
------------------------------------------------------------------------------------------------------------------------------------
-- BASIC COMPUTATIONS

IF month_in <= 2 THEN
  month_comp := month_in+12;
  year_comp := year_in-1;
ELSE
  month_comp := month_in;
  year_comp := year_in;
END IF;

------------------------------------------------------------------------------------------------------------------------------------
omega := 0.017202786;
longitude := radians(longitude);
latitude := radians(latitude);
delta_tau := 96.4 + 0.00158*((2060-year_comp)*365.25 - 182); --[day]
day_comp := day_in;
hour_comp := hour_in;
dist := radius;

------------------------------------------------------------------------------------------------------------------------------------
-- CALCULATION OF UT-TIME (DEPENDENT ON EARTH ROTATION)
time_ut := ceil(365.25*(year_comp-2000))+ceil(30.6001*(month_comp+1))-ceil(0.01*year_comp)+day_comp+0.0416667*hour_comp-21958;
-- CALCULATION OF TT-TIME (NOT DEPENDENT ON EARTH ROTATION)
time_tt := time_ut + 0.000011574 * delta_tau;

------------------------------------------------------------------------------------------------------------------------------------
-- [GRENA, 2012], ALGORITHM SPECIFIC CALCULATIONS;
product := omega*time_tt;
alpha := -1.38880 + 0.0172027920*time_tt + 0.03199*sin(product) - 0.00265*cos(product) + 0.0405*sin(2*product) + 0.01525*cos(2*product) + 0.00133*sin(3*product) + 0.00038*cos(3*product) + 0.00073*sin(4*product) + 0.00062*cos(4*product); --RIGHT ASCENSION
delta := 0.00657 + 0.07347*sin(product) - 0.39919*cos(product) + 0.00073*sin(2*product) - 0.0066*cos(2*product) + 0.0015*sin(3*product) - 0.00258*cos(3*product) + 0.00006*sin(4*product) - 0.00013* cos(4*product); --DECLINATION
h := 1.75283 + 6.3003881*time_ut + longitude - alpha; --hour angle
val := h + 3.14159265358979;
alpha := mod(alpha, 6.28318530717959);
h := mod(val,6.28318530717959) - 3.14159265358979;


------------------------------------------------------------------------------------------------------------------------------------
--FINAL STEPS: CALCULATE ZENITH AND AZIMUTH ANGLE OF THE SUN AT THE GIVEN POINT IN TIME

temperature:= 20;
pressure := 1.0135701949173452;
e_zero := asin(sin(latitude)*sin(delta) + cos(latitude)*cos(delta)*cos(h)); --ELEVATION, UNCORRECTED FOR REFRACTION AND PARALLAX
delta_p_e := -0.0000426*cos(e_zero);
e_p := e_zero - delta_p_e;
azimuth :=  atan2(sin(h),cos(h)*sin(latitude)-tan(delta)*cos(latitude)) + 3.14159265358979;

delta_r_e := ((0.08422*pressure)/(273+temperature))*(1/(tan(e_p+(0.003138/(e_p+0.08919)))));

zenith := 1.5707963267949 - e_p - delta_r_e;


------------------------------------------------------------------------------------------------------------------------------------
-- CALCULATION OF DIFFUSE AND DIRECT RADIATION
IF zenith < pi()/2 THEN
  m := exp(-0.000118*elevation - 0.000000001638*elevation^2)/cos(zenith); -- REFRACTION CORRECTION NEEDED FOR ZENITH ANGLES GREATER THAN 80°!
  transmissivity := (SELECT transm FROM $$$SCHEMA$$$.radiation_values WHERE month = month_in);
  diffuse_amount := (SELECT diff_amount FROM $$$SCHEMA$$$.radiation_values WHERE month = month_in);
  IF m < 25 THEN
    prod := transmissivity^m;
  ELSE prod := 0;
  END IF;
  direct_rad := 1.3670 * prod * intervall;
  -- original: direct_rad := 13.670 * prod / intervall;
  direct_rad_hor := cos(zenith) * direct_rad;
  normal_rad := direct_rad_hor / ( 1 - diffuse_amount );    -- direct_rad_hor -> korrektur evtl. -> direct_rad
  diffuse_rad := normal_rad * diffuse_amount;
ELSE m := 0;
END IF;

direct_rad_hor := cos(zenith) * direct_rad;  -- kann auskommentiert werden, da in zeile 134
------------------------------------------------------------------------------------------------------------------------------------
----------------------------------------------------------END COMPUTATIONS----------------------------------------------------------
------------------------------------------------------------------------------------------------------------------------------------
-- CREATE SUNPOINTS
dist2 := cos(zenith)*dist;
x_val := x+dist*sin(azimuth);
y_val := y+dist*cos(azimuth);
z_val := z+dist*cos(zenith);

--INSERT NEW SUNPOINT
INSERT INTO $$$SCHEMA$$$.position_of_sun (year, month, day, hour, x, y, z, azimuth, zenith, point, m, direct_rad, diffuse_rad, direct_rad_horiz)
VALUES (year_in, month_in, day_in, hour_in, x_val, y_val, z_val, azimuth, zenith, ST_SetSRID(ST_MakePoint(x_val, y_val, z_val),srid), m, direct_rad, diffuse_rad, direct_rad_hor);

------------------------------------------------------------------------------------------------------------------------------------
--------------------------------------------------------PARAMETER DEFINITION--------------------------------------------------------
------------------------------------------------------------------------------------------------------------------------------------

END;
$$ LANGUAGE plpgsql;
