# SunPot Distributed Processing Architecture

## Overview

SunPot uses a **master-worker distributed computing model** to process large 3D city models efficiently. A single master node coordinates work, while multiple worker nodes process tiles in parallel, communicating through a shared PostgreSQL database.

This architecture enables:
- **Horizontal scalability**: Add more worker nodes to process larger areas faster
- **Fault tolerance**: Failed tiles can be retried automatically
- **Efficient resource utilization**: Multi-threaded local processing on each worker
- **Zero-downtime updates**: Workers can join/leave dynamically

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────┐
│                  PostgreSQL + 3DCityDB                   │
│  (Central coordination database with tile status)         │
└─────────────────────────────────────────────────────────┘
        │                           │                    │
        │                           │                    │
        ▼                           ▼                    ▼
  ┌──────────────┐          ┌──────────────┐      ┌──────────────┐
  │ Master Node  │          │ Worker Node 1│      │ Worker Node N│
  │              │          │              │      │              │
  │ • Setup DB   │          │ • Get Tile   │      │ • Get Tile   │
  │ • Create     │          │ • Process    │      │ • Process    │
  │   tiles      │          │   surfaces   │      │   surfaces   │
  │ • Calibrate  │          │ • Write      │      │ • Write      │
  │   radiation  │          │   results    │      │   results    │
  │ • Set READY  │          │ • Mark DONE  │      │ • Mark DONE  │
  └──────────────┘          └──────────────┘      └──────────────┘
        │                           │                    │
        └───────────────┬───────────┴────────────────────┘
                        │
                        ▼
        ┌─────────────────────────────────┐
        │   Shared Task Queue (Database)   │
        │                                  │
        │  Tiles with status:              │
        │  • NEW (0)       - Not started   │
        │  • FAILED (1)    - Retry needed  │
        │  • PROCESSING(2) - In progress   │
        │  • DONE (3)      - Completed     │
        │  • EMPTY (4)     - No data       │
        └─────────────────────────────────┘
```

---

## Master Node Workflow

### 1. Initialization and Database Setup

When a master node starts, it performs comprehensive database preparation:

```
Master Node Start (NodeType = MASTER)
    │
    ├─ Initialize Logger
    │
    ├─ Read Configuration (XML)
    │
    ├─ Connect to 3DCityDB
    │
    ├─ Execute DB Setup Scripts
    │  ├─ Create sunpoints function (SQL)
    │  │  └─ Calculates sun positions for each day/hour
    │  ├─ Create hemisphere function (SQL)
    │  │  └─ Generates hemisphere rays for SVF calculation
    │  ├─ Create pointgrid function (SQL)
    │  │  └─ Generates sampling points on surfaces
    │  └─ Create DGM (terrain) processing functions
    │
    ├─ Initialize Solar Objects
    │  ├─ Sun object (with sun positions for configured year)
    │  ├─ Hemisphere object (with ray directions)
    │  └─ Point grids on building surfaces
    │
    ├─ Create Tiling Scheme
    │  ├─ Divide study area into tiles (e.g., 1km × 1km)
    │  ├─ Create larger DGM tiles for terrain shadows
    │  └─ Store tile metadata in database (all with status = NEW)
    │
    ├─ Perform Solar Calibration
    │  ├─ Load NASA radiation data from CSV
    │  ├─ Calculate transmissivity parameters per month
    │  └─ Optimize radiation formulas for location
    │
    └─ Signal Ready
       └─ Set master schema status = READY
          (Workers can now start)
```

### 2. Tiling Process

The master divides the geographic area into a grid:

```
Study Area (e.g., Munich city)
├─ Main Tiles (1km × 1km)
│  ├─ Tile (0,0): Bounding box [0, 0, 1000, 1000]
│  ├─ Tile (1,0): Bounding box [1000, 0, 2000, 1000]
│  ├─ Tile (0,1): Bounding box [0, 1000, 1000, 2000]
│  └─ ... (grid continues)
│
└─ DGM Tiles (10km × 10km) - for terrain shadowing
   ├─ DGM Tile (0,0): Bounding box [0, 0, 10000, 10000]
   └─ ... (larger tiles for efficiency)
```

**Database representation** (tiling table):
```
Tile ID │ BBox (x1,y1,x2,y2) │ Status │ Worker Info │ Timestamp
--------|---------------------|--------|-------------|----------
1       │ [0, 0, 1000, 1000] │ NEW    │ NULL       │ NULL
2       │ [1000, 0, 2000, 1000]│ NEW    │ NULL       │ NULL
3       │ [0, 1000, 1000, 2000]│ NEW    │ NULL       │ NULL
```

### 3. Calibration

The master calibrates solar radiation values against measured data:

```
NASA Calibration Data (CSV)
├─ Global Radiation per month (kWh/m²)
├─ Diffuse/Direct split
└─ Atmospheric transmissivity

SunPot Calibration Process:
├─ For each month:
│  ├─ Calculate sun positions and radiation with initial transmissivity
│  ├─ Compare to NASA measurements
│  ├─ Adjust transmissivity using optimization algorithm
│  └─ Store calibrated values
└─ Write calibration results to database
```

### 4. Ready Signal

After all setup, the master sets its schema status to `READY`:
- Workers continuously check for this status
- Workers only begin tile processing when they see `READY`
- This prevents workers from starting before calibration is complete

---

## Worker Node Workflow

### 1. Startup and Initialization

Each worker node begins independently:

```
Worker Node Start (NodeType = WORKER)
    │
    ├─ Connect to 3DCityDB
    │
    ├─ Check Master Schema Status
    │  └─ Wait until status = READY
    │     (Master has completed setup)
    │
    ├─ Initialize Worker Objects
    │  ├─ Read Sun object from DB (created by master)
    │  ├─ Read Hemisphere object from DB
    │  ├─ Initialize local spatial indexes
    │  └─ Initialize thread pool (4-8 threads)
    │
    └─ Enter Main Processing Loop
       └─ Continuously fetch and process tiles
```

### 2. Tile Acquisition (Critical Section)

Workers use **database-level locking** to safely acquire tiles:

```
Worker Tile Fetch Process:
    │
    ├─ START DATABASE TRANSACTION
    │  └─ AUTO-COMMIT = FALSE
    │     (Ensures atomic operation)
    │
    ├─ EXECUTE ATOMIC SQL:
    │  │
    │  ├─ SELECT next_available_tile
    │  │  WHERE status < PROCESSING (0 or 1)
    │  │  ORDER BY retry_count, timestamp ASC
    │  │  LIMIT 1
    │  │  FOR UPDATE  ← PESSIMISTIC LOCK
    │  │
    │  ├─ UPDATE tile
    │  │  SET status = PROCESSING (2)
    │  │  SET worker_info = 'worker-hostname-123'
    │  │  SET timestamp = NOW()
    │  │
    │  └─ COMMIT TRANSACTION
    │
    ├─ Receive TileContainer object
    │  ├─ Tile ID
    │  ├─ Bounding box
    │  └─ Building/surface list for this tile
    │
    └─ Begin Processing
       (Lock is now released for other workers)
```

**Why Pessimistic Locking?**
- Prevents two workers from claiming the same tile
- Guarantees only one worker processes a tile at a time
- Database handles atomicity (no race conditions)

### 3. Per-Tile Processing

Once a tile is acquired, the worker processes all surfaces:

```
Process Tile:
    │
    ├─ Load all building surfaces within tile boundary
    │  └─ Query 3DCityDB for buildings in bbox
    │
    ├─ Create Spatial Index (Octree)
    │  ├─ Index all triangles in surfaces
    │  ├─ Index all terrain polygons
    │  └─ Index vegetation objects
    │     (For fast ray-intersection queries)
    │
    ├─ FOR EACH SURFACE in tile:
    │  │
    │  ├─ Get surface geometry (walls/roofs)
    │  │
    │  ├─ Generate point grid on surface
    │  │  └─ Points spaced at configured interval (e.g., 200 cm = 2 m)
    │  │
    │  └─ FOR EACH POINT on surface:
    │     │
    │     ├─ RADIATION CALCULATION:
    │     │  ├─ FOR EACH SUN POSITION:
    │     │  │  ├─ Cast ray from point to sun
    │     │  │  ├─ Check intersection with obstacles
    │     │  │  ├─ If no obstruction:
    │     │  │  │  └─ Add direct + diffuse radiation
    │     │  │  └─ If obstruction:
    │     │  │     └─ Add diffuse radiation only
    │     │  │
    │     │  └─ Store monthly radiation totals
    │     │     (Direct, diffuse, and global)
    │     │
    │     └─ SKY VIEW FACTOR CALCULATION:
    │        ├─ FOR EACH HEMISPHERE RAY:
    │        │  ├─ Cast ray from point upward
    │        │  ├─ Check for obstruction
    │        │  └─ Count unobstructed rays
    │        │
    │        └─ SVF = unobstructed_rays / total_rays
    │           (Range: 0.0 = no sky, 1.0 = full sky)
    │
    └─ Aggregation:
       ├─ Aggregate points to surface level
       ├─ Aggregate surfaces to building level
       └─ Write all results to database
```

### 4. Parallel Processing Within a Worker

Each worker uses a **local thread pool** for maximum CPU utilization:

```
Worker Node (on machine with 8 CPU cores)
│
├─ Main Thread: Loads surfaces and manages queue
│
└─ IntersectionPool (Thread Pool)
   │
   ├─ Core Workers: 4 threads (always running)
   │
   ├─ Max Workers: 8 threads (when queue grows)
   │
   ├─ Work Queue: 10 pending tasks
   │
   └─ Processing:
      │
      ├─ Thread 1: Surface A (walls) → Ray-casting
      ├─ Thread 2: Surface B (roofs) → Ray-casting
      ├─ Thread 3: Surface C (walls) → Ray-casting
      ├─ Thread 4: Surface D (roofs) → Ray-casting
      ├─ Thread 5: Surface E (walls) → Ray-casting
      ├─ Thread 6: Surface F (roofs) → Ray-casting
      ├─ Thread 7: Surface G (walls) → Ray-casting
      └─ Thread 8: Surface H (roofs) → Ray-casting
      
      All 8 surfaces computed simultaneously!
      
      Status updates every 5 seconds (configurable):
      "-- Intersection status ----------------
       Processed: 425/1000 surfaces
       Queue: 15 pending tasks
       Threads active: 7/8
       Elapsed: 12min 35sec"
```

### 5. Tile Completion

After all surfaces in a tile are processed:

```
Complete Tile:
    │
    ├─ Write all results to database
    │  ├─ Point-level radiation data
    │  ├─ Surface-level aggregations
    │  └─ Building-level aggregations
    │
    ├─ UPDATE tile status in database:
    │  │
    │  ├─ UPDATE tiles
    │  │  SET status = DONE (3)
    │  │  SET completed_timestamp = NOW()
    │  │
    │  └─ COMMIT
    │
    └─ Return to Tile Acquisition
       └─ Fetch next available tile
```

### 6. Loop Until Complete

```
Main Worker Loop:
    │
    ├─ WHILE NOT COMPLETE:
    │  │
    │  ├─ Try to acquire tile
    │  │  ├─ If tile acquired:
    │  │  │  └─ Process it (go to step 3)
    │  │  │
    │  │  └─ If NO tiles available:
    │  │     └─ Check if all tiles DONE
    │  │
    │  ├─ If all tiles DONE:
    │  │  ├─ Print completion report
    │  │  └─ EXIT with code 0 (success)
    │  │
    │  └─ If some tiles FAILED (not retried):
    │     ├─ Print error report
    │     └─ EXIT with code 2 (partial failure)
    │
    └─ Monitor Loop:
       ├─ Sleep 100ms between attempts
       ├─ Avoid database hammering
       └─ Allow other workers to grab tiles
```

---

## Coordination via Database

### Processing Status Lifecycle

```
┌──────┐
│ NEW  │  (0) Created by master node
│(0)   │
└──┬───┘
   │  Worker acquires tile
   │  and updates status atomically
   ▼
┌──────────┐
│PROCESSING│  (2) Worker is currently working
│  (2)     │     (Lock held by worker)
└──┬───────┘
   │
   ├─ If successful:        ├─ If error:
   │                        │
   ▼                        ▼
┌──────┐              ┌────────┐
│ DONE │ (3)          │ FAILED │ (1)
└──────┘              └───┬────┘
                          │
                    If retries < MAX:
                          │
                          ▼
                    Reset to NEW (0)
                    and retry
                    
                    If retries >= MAX:
                          │
                          ▼
                    Manual intervention
                    required
```

### Status Codes Reference

| Code | Status      | Meaning |
|------|-------------|---------|
| 0    | NEW         | Tile created by master, waiting for processing |
| 1    | FAILED      | Tile processing failed; can be retried (up to 10 times) |
| 2    | PROCESSING  | Worker is currently processing this tile |
| 3    | DONE        | Tile completed successfully |
| 4    | EMPTY       | Tile has no buildings/surfaces to process |

### Tile Metadata Tracked

For each tile in the database:

```
tile_id          INTEGER  PRIMARY KEY
tile_bbox        GEOMETRY (PostGIS)      -- Bounding box
status           INTEGER  (0-4)          -- Processing status
worker_info      TEXT                    -- Hostname of current worker
locked_timestamp TIMESTAMP               -- When lock acquired
retry_count      INTEGER                 -- Number of retry attempts
created_at       TIMESTAMP               -- Created by master
started_at       TIMESTAMP               -- Worker started processing
completed_at     TIMESTAMP               -- Processing finished
error_message    TEXT                    -- Failure details (if any)
```

---

## Failure Handling & Resilience

### Automatic Retry Mechanism

```
Worker encounters error while processing Tile #5
    │
    ├─ Log error message
    │  └─ "IntersectionWorker: NullPointerException at line 234"
    │
    ├─ UPDATE database:
    │  │
    │  ├─ SET status = FAILED (1)
    │  ├─ SET error_message = "..."
    │  ├─ SET retry_count = retry_count + 1
    │  │
    │  └─ COMMIT
    │
    └─ Check retry_count:
       │
       ├─ If retry_count < 10:
       │  ├─ Status stays FAILED (1)
       │  └─ Next worker or restart will retry it
       │     (Other tiles continue processing)
       │
       └─ If retry_count >= 10:
          ├─ Mark as permanently failed
          └─ Manual review required
             (System continues with other tiles)
```

**Why 10 retries?**
- Transient database issues are retried automatically
- Persistent bugs are caught after a few attempts
- Prevents infinite loops on fundamentally broken data

### Worker Crash Detection

```
Scenario: Worker crashes while processing Tile #42

Tile #42 Status: PROCESSING
Worker Lock: Held by crashed worker (hostname: worker-node-3)
Time since lock: 45 minutes

Detection (Manual):
    │
    ├─ DBA notices stale lock
    │
    ├─ Manually reset tile:
    │  │
    │  ├─ SET status = FAILED (1)
    │  ├─ SET retry_count = retry_count + 1
    │  │
    │  └─ COMMIT
    │
    └─ Worker(s) will pick it up on next attempt

Alternative: Automatic timeout (if configured):
    │
    ├─ If locked > X hours (e.g., 2 hours)
    │  └─ Automatically reset status = FAILED
    │
    └─ Self-healing cluster behavior
```

---

## Example: Multi-Worker Scenario

### Setup

```
Configuration:
├─ Study area: Munich city (10km × 10km)
├─ Tile size: 1km × 1km → 100 tiles total
├─ Masters: 1 node
├─ Workers: 3 nodes available
└─ Threads per worker: 4-8 threads
```

### Timeline

```
T=0min: Master starts
├─ Setup DB (sun, hemisphere, pointgrid): 2 min
├─ Create 100 tiles: 1 min
├─ Calibrate radiation: 3 min
└─ Set READY: 1 min
   Total master prep: ~7 minutes

T=7min: Workers ready
├─ Worker-1 connects, sees READY
├─ Worker-2 connects, sees READY
└─ Worker-3 connects, sees READY

T=7.5min: Processing begins
├─ Worker-1: Acquires Tile #1
├─ Worker-2: Acquires Tile #2
└─ Worker-3: Acquires Tile #3
   (Each with 4-8 local threads)

T=7.5-45min: Parallel processing
├─ Worker-1 completes Tile #1 (11 min)
│  └─ Marks DONE, acquires Tile #4
├─ Worker-2 completes Tile #2 (12 min)
│  └─ Marks DONE, acquires Tile #5
├─ Worker-3 completes Tile #3 (10 min)
│  └─ Marks DONE, acquires Tile #6
│
├─ ... pattern continues ...
│
└─ All 100 tiles processed in parallel

T=45min: Completion
├─ All 100 tiles: DONE
├─ Worker-1: Exits (no more tiles)
├─ Worker-2: Exits (no more tiles)
├─ Worker-3: Exits (no more tiles)
└─ Results stored in 3DCityDB
   (Can be exported to CSV or analyzed)
```

### Performance Breakdown

```
Processing Time Estimate:
├─ Master setup: 7 min (once)
├─ Tile processing with 3 workers:
│  ├─ Single worker on 100 tiles: 1000+ min (16+ hours)
│  ├─ 3 workers in parallel: ~350 min (6 hours)
│  └─ Speedup: ~3x (near-linear scaling)
│
├─ Per-worker utilization:
│  ├─ 8 threads per worker
│  └─ On 8-core CPU: ~100% efficient
│
└─ Total for 10km² study area: ~6-7 hours
```

---

## Configuration Parameters

### Master Node Settings

```xml
<!-- Database connection -->
<sunpot:DB-host>postgres.example.com</sunpot:DB-host>
<sunpot:DB-port>5432</sunpot:DB-port>

<!-- Study area definition -->
<sunpot:Location-SRID>31468</sunpot:Location-SRID>
<sunpot:Location-LAT>48.15</sunpot:Location-LAT>
<sunpot:Location-LON>11.58</sunpot:Location-LON>

<!-- Tiling scheme -->
<sunpot:TILING-tileLength>100.0</sunpot:TILING-tileLength>       <!-- 100m tiles -->
<sunpot:TILING-dgmLength>20000.0</sunpot:TILING-dgmLength>       <!-- 20km DGM -->
```

### Worker Node Settings

```xml
<!-- Thread pool configuration -->
<sunpot:CONFIG-corePoolSize>4</sunpot:CONFIG-corePoolSize>       <!-- Min threads -->
<sunpot:CONFIG-maxPoolSize>8</sunpot:CONFIG-maxPoolSize>         <!-- Max threads -->
<sunpot:CONFIG-queueSize>10</sunpot:CONFIG-queueSize>            <!-- Pending tasks -->
<sunpot:CONFIG-PoolSizeAdaptionStrategy>STEPWISE</sunpot:CONFIG-PoolSizeAdaptionStrategy>

<!-- Point grid configuration -->
<sunpot:POINTGRID-gridPointDistance>200</sunpot:POINTGRID-gridPointDistance>  <!-- 200cm spacing -->

<!-- Radiation parameters -->
<sunpot:SUN-year>2021</sunpot:SUN-year>
<sunpot:SUN-stepDays>1</sunpot:SUN-stepDays>
<sunpot:SUN-stepHours>1.0</sunpot:SUN-stepHours>
```

---

## CLI Flags for Distributed Mode

### Master Node Launch

```bash
# Single master setup
sunpot-core -t MASTER -h localhost -d citydb config.xml

# Or use node-type in config
sunpot-core config.xml
# (NodeType set in XML automatically)
```

### Worker Node Launch

```bash
# Worker node (repeated on each worker machine)
sunpot-core -t WORKER -h database.example.com -d citydb config.xml

# Multiple workers (run on different servers)
# Server 1:
ssh worker1.example.com 'sunpot-core -t WORKER config.xml'

# Server 2:
ssh worker2.example.com 'sunpot-core -t WORKER config.xml'

# Server 3:
ssh worker3.example.com 'sunpot-core -t WORKER config.xml'
```

---

## Monitoring & Troubleshooting

### View Processing Progress

```sql
-- Check tile status distribution
SELECT status, COUNT(*) as count
FROM tiling_tiles
GROUP BY status;

-- Result example:
-- status │ count
-- ───────┼───────
-- 0      │  15   (NEW - not started)
-- 1      │   2   (FAILED - to be retried)
-- 2      │   8   (PROCESSING - in progress)
-- 3      │  75   (DONE - completed)
```

### Monitor Active Workers

```sql
-- Which workers are currently working?
SELECT 
  tile_id, 
  worker_info, 
  status,
  EXTRACT(EPOCH FROM (NOW() - locked_timestamp)) as seconds_locked
FROM tiling_tiles
WHERE status = 2;
```

### Diagnose Failures

```sql
-- View failed tiles with error details
SELECT 
  tile_id,
  error_message,
  retry_count,
  worker_info
FROM tiling_tiles
WHERE status = 1
ORDER BY retry_count DESC;
```

### Retry Failed Tiles

```sql
-- Reset failed tiles to NEW status (max 3 total retries)
UPDATE tiling_tiles
SET status = 0,  -- NEW
    worker_info = NULL,
    retry_count = retry_count + 1
WHERE status = 1  -- FAILED
  AND retry_count < 3;
```

---

## Best Practices

### 1. Network Configuration

- **All workers must access the same PostgreSQL database**
  ```
  ✓ Good:  Workers on same LAN, fast connection to DB
  ✗ Bad:   Workers on slow/unreliable WAN link
  ```

- **Keep DB on same network as workers**
  - Network latency directly impacts throughput
  - Each surface requires ~100-1000 DB queries
  - Use connection pooling to reduce overhead

### 2. Resource Allocation

- **CPU cores vs. thread pool size**
  ```
  Recommendation: maxPoolSize = number of CPU cores
  ├─ 4-core server: maxPoolSize = 4
  ├─ 8-core server: maxPoolSize = 8
  └─ 16-core server: maxPoolSize = 16
  ```

- **RAM requirements**
  ```
  Per worker:
  ├─ Base JVM: 512 MB
  ├─ Spatial indexes: 200 MB per tile
  ├─ Intermediate results: 100 MB
  └─ Total per worker: ~1-2 GB minimum
  ```

### 3. Tile Size Optimization

```
Tile Size Trade-offs:

Large tiles (e.g., 2km × 2km):
├─ Pro:  Less overhead, better index utilization
├─ Pro:  Fewer retries on failure
└─ Con:  If one tile fails, more work is lost
         Longer processing time per tile

Small tiles (e.g., 500m × 500m):
├─ Pro:  Finer-grained failure recovery
├─ Pro:  Better load balancing across workers
├─ Pro:  Can add workers mid-processing
└─ Con:  More database overhead
         More coordination complexity

Recommended: 1km × 1km
└─ Sweet spot for most scenarios
```

### 4. Monitoring in Production

```
Key metrics to track:
├─ Tiles processed per hour
├─ Average tile processing time
├─ Worker utilization (% time active)
├─ Failure rate (% tiles requiring retry)
├─ Database query latency
└─ Memory/CPU per worker
```

---

## Comparison: Single vs. Distributed Mode

### Single Node (All processes on one machine)

```
Master + Worker on same node:
├─ Simplest setup
├─ No network overhead
├─ Limited by single machine resources
└─ Good for: Testing, small areas (<1 km²)
```

### Distributed Mode (Master + Multiple Workers)

```
Master on dedicated node:
├─ More complex setup
├─ Network overhead (justified by parallelism)
├─ Scales to multiple machines
├─ Can process very large areas efficiently
└─ Good for: Production, large cities
```

---

## Advanced Topics

### Custom Retry Logic

Workers can override retry behavior by modifying SQL:

```java
// In TileManager.java
public TileContainer getNextTile(Connection con) {
    // Current: Retries any tile with status=FAILED(1)
    // Custom: Could add priority weights, skip stale tasks, etc.
    String sql = "SELECT ... WHERE status < 2 ORDER BY ... ";
    // Modify ORDER BY clause for different retry strategies
}
```

### Load Balancing Strategies

```
Current (FIFO):
├─ Tiles acquired in order (oldest first)
└─ Fair but not optimal

Alternative (Priority-based):
├─ Quick tiles first (better throughput)
├─ Large tiles last (avoid end-of-job bottleneck)
└─ Requires modified SQL query

Alternative (Least-loaded worker):
├─ Workers report queue depth to coordinator
├─ Master assigns tiles to least-busy worker
└─ Requires additional coordination logic
```

### Heterogeneous Clusters

```
If workers have different CPU counts:
├─ Server A (4 cores): maxPoolSize = 4
├─ Server B (16 cores): maxPoolSize = 16
├─ Server C (8 cores): maxPoolSize = 8

Database handles fairness automatically:
└─ FIFO tile acquisition prevents starvation
```

---

## Summary

SunPot's distributed processing architecture enables efficient processing of large 3D city models through:

1. **Database-driven coordination**: Tiles serve as work items, status tracked in shared DB
2. **Atomic operations**: Pessimistic locking prevents race conditions
3. **Automatic retry**: Failed tiles are retried up to 10 times
4. **Local parallelism**: Each worker uses multi-threaded pools (4-8 threads)
5. **Horizontal scaling**: Add more workers to process larger areas faster
6. **Fault tolerance**: Loss of one worker doesn't break the system

The result: A flexible, scalable system that can adapt to different problem sizes and available hardware.
