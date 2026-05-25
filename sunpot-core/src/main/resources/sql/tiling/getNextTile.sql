-- Sql for querying next unprocessed tile from DB for Processing
UPDATE $$$SCHEMA$$$.tilingbboxes tb1
SET workerinfo = ?,
    status = 2,
    retries_left = retries_left - 1,
    start_time = ?
WHERE tb1.id = (
    SELECT tb2.id
    FROM $$$SCHEMA$$$.tilingbboxes tb2
    WHERE tb2.status < 2
    AND tb2.retries_left > 0
    ORDER BY tb2.id
    FOR UPDATE SKIP LOCKED
    LIMIT 1
)
RETURNING tb1.id,
    tb1.i,
    tb1.j,
    Box2d(tb1.surfacegeom),
    Box2d(tb1.intergeom),
    Box2d(tb1.dgmgeom),
    tb1.workerinfo,
    tb1.status,
    tb1.retries_left,
    tb1.start_time,
    tb1.end_time;
