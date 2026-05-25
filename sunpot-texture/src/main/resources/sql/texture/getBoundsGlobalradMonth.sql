select
  floor(min(p.globalrad)) "globalrad-month-min",
  ceil(max(p.globalrad)) "globalrad-month-max"
from
  $$$SCHEMA$$$.results_points p;
