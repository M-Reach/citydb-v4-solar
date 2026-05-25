-- SQL query for setting the ProcessingStatus of a Tile, without reducing retries
UPDATE $$$SCHEMA$$$.tilingbboxes tb1
SET workerinfo = ?,
    status = ?,
    start_time = ?,
    end_time = ?
WHERE tb1.id = (
    SELECT tb2.id
    FROM $$$SCHEMA$$$.tilingbboxes tb2
    WHERE tb2.id = ?
    FOR UPDATE SKIP LOCKED
    LIMIT 1
)
RETURNING tb1.id,
    Box2d(tb1.surfacegeom),
    Box2d(tb1.intergeom),
    Box2d(tb1.dgmgeom),
    tb1.workerinfo,
    tb1.status,
    tb1.retries_left,
    tb1.start_time,
    tb1.end_time;
