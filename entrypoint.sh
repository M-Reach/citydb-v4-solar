#!/usr/bin/env bash
#
# CityDB v4 Solar unified entrypoint — dispatches to sunpot-core or sunpot-texture.
#
# Usage:
#   docker run citydb-v4-solar:latest sunpot-core [options]
#   docker run citydb-v4-solar:latest sunpot-texture [options]
#

set -e

TOOL="$1"
shift 2>/dev/null || true

case "$TOOL" in
  sunpot-core)
    exec /citydb-v4-solar/core/bin/sunpot-core "$@"
    ;;
  sunpot-texture)
    exec /citydb-v4-solar/texture/bin/sunpot-texture "$@"
    ;;
  "")
    echo "Error: No tool specified."
    echo ""
    echo "Usage:"
    echo "  docker run citydb-v4-solar:latest sunpot-core [options]"
    echo "  docker run citydb-v4-solar:latest sunpot-texture [options]"
    echo ""
    echo "Available tools:"
    echo "  sunpot-core      Solar irradiation and sky view factor calculator"
    echo "  sunpot-texture   Texture generation from radiation results"
    echo ""
    echo "Run 'docker run citydb-v4-solar:latest sunpot-core -help' for core options."
    echo "Run 'docker run citydb-v4-solar:latest sunpot-texture -help' for texture options."
    exit 1
    ;;
  *)
    echo "Error: Unknown tool '$TOOL'."
    echo ""
    echo "Available tools: sunpot-core, sunpot-texture"
    exit 1
    ;;
esac
