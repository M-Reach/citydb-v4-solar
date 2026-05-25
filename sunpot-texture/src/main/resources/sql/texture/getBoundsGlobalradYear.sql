select floor(min(globalrad)) "globalrad-year-min",
  ceil(max(globalrad)) "globalrad-year-max"
from (
  select p.id,
    p.thematic_id,
    sum(p.globalrad) globalrad
  from $$$SCHEMA$$$.results_points p
  group by p.id, 
    p.thematic_id
) sub;
