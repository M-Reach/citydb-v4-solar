-- Inserts bboxes of surface and intersection BBOX to table tilingbboxes

-- Columns:
  -- id
  -- i row
  -- j col
  -- surfacegeom
  -- intergeom
  -- dgmgeom
  -- workerinfo
  -- status
  -- retires_left
  -- start_time
  -- end_time

INSERT INTO $$$SCHEMA$$$.tilingbboxes VALUES(?,?,?,?,?,?,?,?,?,?,?);
