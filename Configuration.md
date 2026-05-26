# CityDB v4 Solar Configuration Reference

## Overview

CityDB v4 Solar is configured via an XML file in the namespace `https://github.com/tum-gis/citydb-v4-solar/`. The root element is `<sunpot:SunPotConfig>`.

This document lists every recognized XML element, its data type, allowed values, default value (when omitted), and purpose.

---

## XML Structure

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<sunpot:SunPotConfig xmlns:sunpot="https://github.com/tum-gis/citydb-v4-solar/">
    <!-- All configuration elements go here -->
</sunpot:SunPotConfig>
```

---

## Database Connection

These elements configure the PostgreSQL / 3DCityDB connection. They can also be overridden via CLI flags (`-h`, `-p`, `-d`, `-u`, `-pw`).

| XML Element | Type | Default | Description |
|---|---|---|---|
| `DB-host` | String | `localhost` | Hostname or IP of the PostgreSQL server |
| `DB-port` | Integer | `5432` | Port of the PostgreSQL server |
| `DB-dbname` | String | `citydb` | Name of the 3DCityDB database |
| `DB-username` | String | `postgres` | Database user name |
| `DB-password` | String | `postgres` | Database user password |

---

## Location Settings

Defines the geographic position and coordinate reference system of the study area.

| XML Element | Type | Default | Description |
|---|---|---|---|
| `Location-SRID` | Integer | *No default* (required) | EPSG code of the coordinate reference system (e.g., `31468` for DHDN / 3-degree Gauss-Kruger zone 4) |
| `Location-LAT` | Double | `0` (auto-detected from DB if both LAT and LON are 0) | Latitude of the study area center in decimal degrees |
| `Location-LON` | Double | `0` (auto-detected from DB if both LAT and LON are 0) | Longitude of the study area center in decimal degrees |

---

## Sun Position Calculation

Controls how sun positions are computed for the radiation analysis.

| XML Element | Type | Default | Description |
|---|---|---|---|
| `SUN-pointDistance` | Double | `1.0E8` | Distance from surface point to sun in meters (used for ray direction) |
| `SUN-year` | Integer | *No default* (required) | Analysis year (e.g., `2021`) |
| `SUN-isLeapYear` | Boolean | `false` | Whether the analysis year is a leap year |
| `SUN-stepDays` | Integer | *No default* (required) | Number of days between sun position calculations (e.g., `1` = every day, `3` = every 3rd day) |
| `SUN-stepHours` | Float | *No default* (required) | Hours between sun position calculations (e.g., `1.0` = hourly, `0.5` = every 30 min) |
| `SUN-timezone` | Integer | *No default* (required) | UTC offset in hours (e.g., `2` for Central European Summer Time) |

---

## Hemisphere / Sky View Calculation

Controls the generation of hemisphere rays for Sky View Factor (SVF) computation.

| XML Element | Type | Default | Description |
|---|---|---|---|
| `HEMISPHERE-pointDistance` | Double | `1.0E8` | Distance from surface point to hemisphere boundary in meters |
| `HEMISPHERE-stepAzimut` | Float | *No default* (required) | Angular step size in azimuth direction (radians). Smaller = more rays = higher accuracy |
| `HEMISPHERE-stepZenit` | Double | *No default* (required) | Angular step size in zenith direction (radians). Smaller = more rays = higher accuracy |
| `HEMISPHERE-stepAngleOffset` | Double | *No default* (required) | Angular offset applied between azimuth rings (radians), staggers ray directions |

---

## Point Grid (Surface Sampling)

Controls the density and placement of sampling points on building surfaces.

| XML Element | Type | Default | Description |
|---|---|---|---|
| `POINTGRID-gridPointDistance` | Integer | `100` | Spacing between sampling points in **centimeters**. E.g., `200` = 2 m spacing |
| `POINTGRID-gridPointOffset` | Double | `0.15` | Vertical offset of each sampling point above its surface in **meters**. E.g., `0.15` = 15 cm above surface. Prevents numerical issues with ray casting from exactly on the geometry |

---

## Spatial Index (Octree) Configuration

### INDEX-Configs

Defines octree index parameters. Multiple configs can be defined, each with a unique `id`.

| XML Element | Type | Default | Description |
|---|---|---|---|
| `INDEX-Config/id` | Integer | *No default* (required) | Unique identifier for this index config |
| `INDEX-Config/maxlevels` | Integer | `9` | Maximum depth of the octree |
| `INDEX-Config/maxElements` | Integer | `10` | Maximum number of triangles per octree leaf node before splitting |

### INDEX-Mappings

Maps shadowing feature types to octree index configs. The `key` references an `INDEX-Config/id`.

| XML Element | Type | Default | Description |
|---|---|---|---|
| `INDEX-Mappings/entry/key` | Integer | *No default* (required) | References the `id` of an `INDEX-Config` |
| `INDEX-Mappings/entry/value/ShadowingFeatureType` | String | *No default* (required) | One of the shadowing feature types (see table below) |

### INDEX-ReshapeBBox

| XML Element | Type | Default | Description |
|---|---|---|---|
| `INDEX-ReshapeBBox` | Boolean | `false` | Whether to reshape bounding boxes during index construction |

---

## Solar Calibration

Controls calibration of radiation values against reference data.

| XML Element | Type | Default | Description |
|---|---|---|---|
| `CALIBRATION-initialTransmissivity` | Double | *No default* (required) | Initial atmospheric transmissivity value for calibration (e.g., `0.3`) |
| `CALIBRATION-tolerance` | Double | *No default* (required) | Tolerance for calibration convergence (e.g., `0.1`) |
| `CALIBRATION-dataSource` | Enum | *No default* (required) | Source of calibration data. Allowed values: `CSV`, `CSVNASA` |
| `CALIBRATION-csvPath` | String | *No default* (required if dataSource = CSV) | Path to CSV file with calibration data |

### CALIBRATION-dataSource Allowed Values

| Value | Description |
|---|---|
| `CSV` | Use a custom CSV file (specify path with `CALIBRATION-csvPath`) |
| `CSVNASA` | Use built-in NASA climate data (no custom path needed) |

---

## Tiling Configuration

Controls how the study area is divided into tiles for distributed processing.

| XML Element | Type | Default | Description |
|---|---|---|---|
| `TILING-tileLength` | Double | *No default* (required) | Size of each surface tile in **meters** (e.g., `100.0` = 100 m tiles) |
| `TILING-dgmLength` | Double | *No default* (required) | Size of the DGM (generalized terrain) loading area in **meters**. Must be ≥ tileLength |

---

## Processing Options

Controls which surfaces to process and thread pool settings.

| XML Element | Type | Default | Description |
|---|---|---|---|
| `CONFIG-readWalls` | Boolean | `true` | Whether to process wall surfaces |
| `CONFIG-readRoofs` | Boolean | `true` | Whether to process roof surfaces |
| `CONFIG-writeSurfaces` | Boolean | `false` | Whether to export surface geometries to the database |
| `CONFIG-corePoolSize` | Integer | `maxPoolSize / 2` | Minimum number of threads in the worker thread pool |
| `CONFIG-maxPoolSize` | Integer | `Runtime.getRuntime().availableProcessors()` | Maximum number of threads in the worker thread pool |
| `CONFIG-PoolSizeAdaptionStrategy` | Enum | `AGGRESSIVE` | Strategy for adapting thread pool size. Allowed values: `AGGRESSIVE`, `STEPWISE`, `NONE` |
| `CONFIG-queueSize` | Integer | `10` | Size of the task queue for pending work items |
| `CONFIG-testrun` | Integer | `0` | If > 0, limits processing to this many buildings per tile (test mode) |

### CONFIG-PoolSizeAdaptionStrategy Allowed Values

| Value | Description |
|---|---|
| `AGGRESSIVE` | Threads are added/removed quickly based on queue depth |
| `STEPWISE` | Threads are added/removed gradually |
| `NONE` | Thread pool size is fixed at corePoolSize |

---

## Debugging & Logging

| XML Element | Type | Default | Description |
|---|---|---|---|
| `DEBUG-writeTriangles` | Boolean | `false` | Whether to write triangle data to the database (debugging) |
| `DEBUG-writeTriangleStats` | Boolean | `false` | Whether to write triangle statistics (debugging) |
| `LOG-timeStampLog` | Boolean | `true` | Whether log files should include timestamps in their filenames |
| `LOG-LogLevel` | Enum | `INFO` | Minimum log level. Allowed values: `DEBUG`, `INFO`, `WARN`, `ERROR` |

### LOG-LogLevel Allowed Values

| Value | Description |
|---|---|
| `DEBUG` | Most verbose — all messages including debug details |
| `INFO` | General information about progress and status |
| `WARN` | Warnings only |
| `ERROR` | Errors only |

---

## Shadowing Features

Defines which city objects cast shadows during ray-casting calculations.

### INTERSECTION-ShadowingFeatures

A list of shadowing features. Each feature has a `type` attribute and optionally a list of GMLIDs.

### Shadowing Feature Types

| Type | Description |
|---|---|
| `LoD2WallRoof` | Level of Detail 2 wall and roof surfaces |
| `LoD2BldgMultiSurface` | Level of Detail 2 building multi-surfaces |
| `LoD2BuildingInstallation` | Level of Detail 2 building installations (e.g., solar panels, antennas) |
| `LoD2SolitaryVegetationObject` | Level of Detail 2 solitary vegetation objects (individual trees) |
| `LoD2GenericCityObjectBrep` | Level of Detail 2 generic city object boundary representations |
| `LoD1BldgSolid` | Level of Detail 1 building solids (simplified block models) |
| `TIN` | Triangulated Irregular Network — high-resolution terrain |
| `DGM` | Digital Ground Model — generalized low-resolution terrain (requires SFCGAL) |
| `Bridge` | Bridge objects |

### GMLIDs (Optional)

For `TIN`, `DGM`, `LoD2GenericCityObjectBrep` features, you can optionally restrict to specific GMLIDs:

```xml
<sunpot:INTERSECTION-ShadowingFeature type="TIN">
    <sunpot:GMLIDs>
        <sunpot:GMLID>relief_01</sunpot:GMLID>
        <sunpot:GMLID>relief_02</sunpot:GMLID>
    </sunpot:GMLIDs>
</sunpot:INTERSECTION-ShadowingFeature>
```

If no GMLIDs are specified, all features of that type in the database are used.

---

## Target Features (Buildings to Calculate)

### CALC-Features

Optional list of building GMLIDs to compute radiation for. If omitted or empty, **all buildings** in the study area are processed.

```xml
<sunpot:CALC-Features>
    <sunpot:CALC-Feature>bldg_uuid_1</sunpot:CALC-Feature>
    <sunpot:CALC-Feature>bldg_uuid_2</sunpot:CALC-Feature>
</sunpot:CALC-Features>
```

---

## Node Type (CLI Override)

The node type can be set via the `-t` CLI flag, overriding any config file setting.

| Value | Description |
|---|---|
| `MASTER` | Master node — sets up database, creates tiles, calibrates, signals ready (default) |
| `WORKER` | Worker node — processes tiles in parallel |

---

## Summary of Defaults

| Parameter | Default Value |
|---|---|
| `DB-host` | `localhost` |
| `DB-port` | `5432` |
| `DB-dbname` | `citydb` |
| `DB-username` | `postgres` |
| `DB-password` | `postgres` |
| `SUN-pointDistance` | `1.0E8` |
| `SUN-isLeapYear` | `false` |
| `HEMISPHERE-pointDistance` | `1.0E8` |
| `POINTGRID-gridPointDistance` | `100` (cm) |
| `POINTGRID-gridPointOffset` | `0.15` (m) |
| `INDEX-Config/maxlevels` | `9` |
| `INDEX-Config/maxElements` | `10` |
| `INDEX-ReshapeBBox` | `false` |
| `CONFIG-readWalls` | `true` |
| `CONFIG-readRoofs` | `true` |
| `CONFIG-writeSurfaces` | `false` |
| `CONFIG-corePoolSize` | `maxPoolSize / 2` |
| `CONFIG-maxPoolSize` | `available processors` |
| `CONFIG-PoolSizeAdaptionStrategy` | `AGGRESSIVE` |
| `CONFIG-queueSize` | `10` |
| `CONFIG-testrun` | `0` |
| `DEBUG-writeTriangles` | `false` |
| `DEBUG-writeTriangleStats` | `false` |
| `LOG-timeStampLog` | `true` |
| `LOG-LogLevel` | `INFO` |

---

## Complete Example

See [`default_config_full.xml`](sunpot-core/src/main/resources/xml/default_config_full.xml) for a complete working example with all elements.
