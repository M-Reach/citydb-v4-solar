-- SQL query for setting the ProcessingStatus of a Tile and reducing retries
update $$$SCHEMA$$$.tilingbboxes tb1
set workerinfo = ?,
    status = ?,
    start_time = ?,
    end_time = ?,
    retries_left = retries_left - 1
where tb1.id = (
    select tb2.id
    from $$$SCHEMA$$$.tilingbboxes tb2
    where tb2.id = ?
    for update skip locked limit 1
) returning tb1.id,
    Box2d(tb1.surfacegeom),
    Box2d(tb1.intergeom),
    Box2d(tb1.dgmgeom),
    tb1.workerinfo,
    tb1.status,
    tb1.retries_left,
    tb1.start_time,
    tb1.end_time;
