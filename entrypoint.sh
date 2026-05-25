#!/usr/bin/env bash
#
# SunPot unified entrypoint — dispatches to sunpot-core or sunpot-texture.
#
# Usage:
#   docker run sunpot:latest sunpot-core [options]
#   docker run sunpot:latest sunpot-texture [options]
#

set -e

TOOL="$1"
shift 2>/dev/null || true

case "$TOOL" in
  sunpot-core)
    exec /sunpot/core/bin/sunpot-core "$@"
    ;;
  sunpot-texture)
    exec /sunpot/texture/bin/sunpot-texture "$@"
    ;;
  "")
    echo "Error: No tool specified."
    echo ""
    echo "Usage:"
    echo "  docker run sunpot:latest sunpot-core [options]"
    echo "  docker run sunpot:latest sunpot-texture [options]"
    echo ""
    echo "Available tools:"
    echo "  sunpot-core      Solar irradiation and sky view factor calculator"
    echo "  sunpot-texture   Texture generation from radiation results"
    echo ""
    echo "Run 'docker run sunpot:latest sunpot-core -help' for core options."
    echo "Run 'docker run sunpot:latest sunpot-texture -help' for texture options."
    exit 1
    ;;
  *)
    echo "Error: Unknown tool '$TOOL'."
    echo ""
    echo "Available tools: sunpot-core, sunpot-texture"
    exit 1
    ;;
esac
