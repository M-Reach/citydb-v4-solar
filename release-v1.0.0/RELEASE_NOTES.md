# CityDB v4 Solar v1.0.0 — First Public Release

## Overview

We are pleased to announce the first public, open-source release of **CityDB v4 Solar**, a distributed computing tool for calculating solar radiation and sky view factors on 3D city models.

This tool has been under development since **2015** at the [Chair of Geoinformatics](https://www.asg.ed.tum.de/en/gis/home/), Technical University of Munich (TUM), and has been used in numerous research projects and student theses. It is now released under the **Apache License 2.0**.

## What It Does

CityDB v4 Solar analyzes 3D city models (CityGML/3DCityDB) to compute:

- **Solar Radiation** — Direct, diffuse, and global irradiation (kWh/m²) for building walls and roofs, broken down by month and annually
- **Sky View Factor (SVF)** — The portion of sky visible from each surface point, essential for urban climate modeling

It accounts for shadowing from buildings, vegetation, and terrain — even in mountainous regions — using configurable distributed processing for city-wide and region-wide assessments.

## What's Included

This release contains two tools packaged as ready-to-run distributions:

| Tool | Description |
|------|-------------|
| **sunpot-core** | Main solar radiation calculation engine |
| **sunpot-texture** | Companion tool for generating color-coded visualization textures |

Each distribution includes launcher scripts for both Unix and Windows, along with all required dependencies.

## Requirements

- **Java 11+** (OpenJDK recommended)
- **PostgreSQL 10+** with PostGIS and SFCGAL extension
- **3DCityDB v4.0–v4.4**

## Getting Started

See the [README](https://github.com/tum-gis/citydb-v4-solar/blob/v1.0.0/README.md) for installation, configuration, and usage instructions. Docker support is included.

## Citation

If you use this tool in your research, please cite:

> B. Willenborg, M. Sindram, T.H. Kolbe (2017): Applications of 3D City Models for a better understanding of the Built Environment. In: M. Behnisch, G. Meinel (eds): Trends in Spatial Analysis and Modelling, Geotechnologies and the Environment Series, Springer, Heidelberg.

## License

Apache License 2.0. See [LICENSE](https://github.com/tum-gis/citydb-v4-solar/blob/v1.0.0/LICENSE) for details.

## Authors

- Bruno Willenborg (former research associate, Chair of Geoinformatics, TUM)
- Maximilian Sindram (former research associate, Chair of Geoinformatics, TUM)
- Thomas H. Kolbe (thomas.kolbe@tum.de)
