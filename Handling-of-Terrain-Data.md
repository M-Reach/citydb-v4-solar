# Handling of Terrain Data

## Overview

CityDB v4 Solar supports two terrain representations for shadow casting during solar radiation calculations: **TIN** (Triangulated Irregular Network) and **DGM** (Digitales Geländemodell / Digital Ground Model). Both are derived from the same CityGML relief data stored in 3DCityDB, but serve different purposes in the ray-casting pipeline.

## TIN — High-Resolution Terrain

### What It Is

TIN is the original, full-resolution terrain mesh stored in 3DCityDB. It comes directly from the CityGML `tin_relief` and `relief_component` tables as triangular geometry.

### Characteristics

| Property | Description |
|---|---|
| **Source** | Raw survey data (laser scanning, photogrammetry) stored as triangles in `citydb.surface_geometry` |
| **Resolution** | Full original resolution — can contain millions of triangles per tile |
| **Memory** | Very high |
| **Accuracy** | Precise shadow boundaries |
| **Scope** | Near-field (immediate surroundings of the calculation tile) |

### How It's Loaded

TIN triangles are fetched per **intersection tile** (a `3×3` neighborhood around the current surface tile) using the SQL query in [`getTin_Relief_Tile.sql`](sunpot-core/src/main/resources/sql/tiling/getTin_Relief_Tile.sql):

```sql
SELECT sg.geometry, sg.id surface_geometry_id, BOX2D(sg.geometry)
FROM citydb.tin_relief tr, citydb.surface_geometry sg, ...
WHERE cityob.gmlid IN (SELECT unnest(?))
  AND sg.geometry && ?;
```

The query filters by GMLIDs (specified in the config) and by the intersection tile's bounding box.

### When to Use

Always use TIN for accurate near-field shadow casting. It is essential for correct radiation values on building surfaces close to terrain features.

---

## DGM — Generalized Low-Resolution Terrain

### What It Is

DGM is a **downsampled, generalized** version of the terrain. SunPot creates it automatically during the master node's setup phase by extracting unique vertex points from the TIN triangles and storing them in a dedicated `sunpot_master.dgm` table.

### Characteristics

| Property | Description |
|---|---|
| **Source** | Derived from TIN data — unique vertices extracted via `ST_DumpPoints()` |
| **Resolution** | Significantly coarser — only distinct vertices, not every triangle |
| **Memory** | Much lower than TIN |
| **Accuracy** | Good enough for distant horizon |
| **Scope** | Far-field (distant terrain beyond the intersection tile) |

### How It's Created

During master setup, [`insertIntoDGM.sql`](sunpot-core/src/main/resources/sql/tiling/insertIntoDGM.sql) extracts unique points from the TIN:

```sql
INSERT INTO sunpot_master.dgm(surface_geometry_id, geom)
SELECT DISTINCT ON (ST_AsBinary(geom))
  sub.id, geom
FROM (
  SELECT sg.id, (ST_DumpPoints(sg.geometry)).*
  FROM citydb.tin_relief tr, citydb.surface_geometry sg, ...
  WHERE cityob.gmlid IN (SELECT unnest(?))
) AS sub
WHERE path > ARRAY[1,1];
```

### How It's Used at Runtime

At runtime, [`getDGMTile.sql`](sunpot-core/src/main/resources/sql/tiling/getDGMTile.sql) dynamically re-triangulates the DGM points using `ST_ConstrainedDelaunayTriangles()`:

```sql
WITH triangles AS (
  SELECT ST_MakePolygon(ST_ExteriorRing(
    (ST_DUMP(ST_ConstrainedDelaunayTriangles(ST_Collect(geom)))).geom
  )) AS geom
  FROM sunpot_master.dgm d
  WHERE d.geom && ? AND NOT d.geom && ?
  UNION ALL
  -- Boundary planes at z-1000
  SELECT ST_Translate(ST_SetSRID(ST_Force3d(?), ?), 0,0,-1000)
  ...
)
SELECT t.geom, 0 id FROM triangles t;
```

### Requirements

DGM support requires the **SFCGAL** PostGIS extension (for `ST_ConstrainedDelaunayTriangles`). The master node checks for this and exits with an error if SFCGAL is unavailable.

---

## Why Two Resolutions?

The dual-resolution approach solves a **performance vs. accuracy** trade-off:

- **Nearby terrain** needs high detail for accurate shadow casting (TIN)
- **Distant terrain** only needs a coarse approximation since its angular contribution to shadowing is small (DGM)

Without this separation, loading full-resolution TIN for the entire study area would exhaust memory, especially for city-scale models.

---

## Three-Tile Hierarchy

Each tile in SunPot has **three bounding boxes** of increasing size:

```
┌─────────────────────────────────────────────────────────┐
│ DGM Tile (N×N)                                          │
│  ┌─────────────────────────────────────────────────┐    │
│  │ Intersection Tile (3×3)                         │    │
│  │  ┌─────────────────────────────────────────┐    │    │
│  │  │ Surface Tile (1×1)                      │    │    │
│  │  │  ← Irradiation calculated here          │    │    │
│  │  └─────────────────────────────────────────┘    │    │
│  │  ← TIN + buildings loaded here                  │    │
│  └─────────────────────────────────────────────────┘    │
│  ← DGM terrain loaded here                              │
└─────────────────────────────────────────────────────────┘
```

| Tile Type | Size | Purpose |
|---|---|---|
| **Surface Tile** | `1×1` (in `tilelength` units) | Where radiation is calculated |
| **Intersection Tile** | `3×3` | Loads TIN + buildings for ray intersection |
| **DGM Tile** | `(2×N+1) × (2×N+1)` | Loads generalized terrain for far-field |

The DGM tile size is determined by:

```
N = ceil(dgmLength / tileLength)
```

With default values (`tileLength=100`, `dgmLength=20000`):
- `N = ceil(20000/100) = 200`
- DGM Tile = `401×401 tiles` = **40.1 km × 40.1 km**

---

## Configuration

### Tile Sizes

Control the tile hierarchy with two XML parameters:

```xml
<!-- Size of each surface tile in meters -->
<sunpot:TILING-tileLength>100.0</sunpot:TILING-tileLength>

<!-- Size of the DGM loading area in meters -->
<sunpot:TILING-dgmLength>20000.0</sunpot:TILING-dgmLength>
```

### Shadowing Features

Specify which terrain representation(s) to use:

```xml
<sunpot:INTERSECTION-ShadowingFeatures>
    <!-- High-res TIN (specify GMLIDs of relief features) -->
    <sunpot:INTERSECTION-ShadowingFeature type="TIN">
        <sunpot:GMLIDs>
            <sunpot:GMLID>relief_01</sunpot:GMLID>
        </sunpot:GMLIDs>
    </sunpot:INTERSECTION-ShadowingFeature>

    <!-- Low-res DGM (specify GMLIDs to generate DGM from) -->
    <sunpot:INTERSECTION-ShadowingFeature type="DGM">
        <sunpot:GMLIDs>
            <sunpot:GMLID>relief_01</sunpot:GMLID>
        </sunpot:GMLIDs>
    </sunpot:INTERSECTION-ShadowingFeature>
</sunpot:INTERSECTION-ShadowingFeatures>
```

### Octree Index Mapping

Control which terrain type goes into which spatial index:

```xml
<sunpot:INDEX-Mappings>
    <entry>
        <key>0</key>  <!-- Primary octree: high-res features -->
        <value>
            <sunpot:ShadowingFeatureTypes>
                <sunpot:ShadowingFeatureType>LoD2WallRoof</sunpot:ShadowingFeatureType>
                <sunpot:ShadowingFeatureType>TIN</sunpot:ShadowingFeatureType>
                <sunpot:ShadowingFeatureType>LoD1BldgSolid</sunpot:ShadowingFeatureType>
            </sunpot:ShadowingFeatureTypes>
        </value>
    </entry>
    <entry>
        <key>1</key>  <!-- Secondary octree: DGM -->
        <value>
            <sunpot:ShadowingFeatureTypes>
                <sunpot:ShadowingFeatureType>DGM</sunpot:ShadowingFeatureType>
            </sunpot:ShadowingFeatureTypes>
        </value>
    </entry>
</sunpot:INDEX-Mappings>
```

---

## Runtime Processing

During worker processing, the terrain is loaded in this order:

1. **TIN** (if configured) → Load triangles for the intersection tile's bounding box
2. **DGM** (if configured) → Load points for the DGM tile's bounding box, re-triangulate on the fly
3. **Both can be active simultaneously** — TIN handles near-field, DGM handles far-field
4. **Point cleanup** → `PointBelowTINCleaner` removes any calculation points that fall below the terrain surface

---

## Recommendations

| Scenario | Recommendation |
|---|---|
| Small area (< 10 km²) | TIN only is sufficient |
| Medium area (10-100 km²) | Use both TIN and DGM |
| Large area (> 100 km²) | DGM is essential, reduce `dgmLength` if memory is tight |
| Flat terrain | DGM-only may be acceptable |
| Mountainous terrain | Always include TIN for accuracy |
