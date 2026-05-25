select
  bbox.xmin,
  bbox.xmax,
  bbox.ymin,
  bbox.ymax,  
  bbox.xmin +(abs(bbox.xmax - bbox.xmin) / 2) xcenter,
  bbox.ymin +(abs(bbox.ymax - bbox.ymin) / 2) ycenter
from
  (select
    st_xmin(st_extent(sg.geometry)) xmin,
    st_xmax(st_extent(sg.geometry)) xmax,
    st_ymin(st_extent(sg.geometry)) ymin,
    st_ymax(st_extent(sg.geometry)) ymax
  from
    surface_geometry sg
  ) bbox;