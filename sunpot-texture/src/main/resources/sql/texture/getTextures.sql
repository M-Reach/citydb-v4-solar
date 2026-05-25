-- Reads the texture information to create appearance model
SELECT
  surface_id,
  i,
  j,
  imax,
  jmax,
  geom_texture,
  globalrad
FROM
  $$$SCHEMA$$$.results_points
WHERE 
  month=?
ORDER BY
  surface_id,
  i,
  j
