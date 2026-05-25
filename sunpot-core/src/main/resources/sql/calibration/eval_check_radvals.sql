select
  rad.month,
  (rad.directrad_horiz / days.days) - r.direct_radiation_soll directrad_horiz_per_day,
  (rad.diffuserad_horiz / days.days) - r.diff_radiation_soll  diffuserad_horiz_per_day
from
  (select
    s.month,
    sum(direct_rad_horiz) directrad_horiz,
    sum(diff_rad_horiz) diffuserad_horiz
  from 
    $$$SCHEMA$$$.position_of_sun s
  group by
    s.month
  order by
    s.month
  ) rad,
  (select
     s.month,
     count(distinct day) days
   from
      $$$SCHEMA$$$.position_of_sun s
   group by 
     s.month
  ) days,
  $$$SCHEMA$$$.radiation_values r
where 
  rad.month = days.month and
  r.month = rad.month;

--
--select
--  rad.month,
--  days.days,
--  abs((rad.directrad_horiz / days.days) - r.direct_radiation_soll) < 0.1 directrad_horiz_per_day,
--  abs((rad.diffuserad_horiz / days.days) - r.diff_radiation_soll) < 0.1 diffuserad_horiz_per_day
--from
--  (select
--    s.month,
--    sum(direct_rad_horiz) directrad_horiz,
--    sum(diff_rad_horiz) diffuserad_horiz
--  from 
--    position_of_sun s
--  group by
--    s.month
--  order by
--    s.month
--  ) rad,
--  (select
--     s.month,
--     count(distinct day) days
--   from
--      position_of_sun s
--   group by 
--     s.month
--  ) days,
--  radiation_values r
--where 
--  rad.month = days.month and
--  r.month = rad.month;
--
