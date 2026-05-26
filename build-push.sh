#!/usr/bin/env bash

if [ -z ${1+x} ]; then
  tag="$(git rev-parse --abbrev-ref HEAD)"

  # If on master branch, set tag = latest
  if [[ "$tag" == "master" ]]; then
    tag="latest"
    version=master
  fi

else
  tag="$1"
  version="v$1"
fi

echo Tag = "$tag", Version = "$version"

# Unified citydb-v4-solar image (sunpot-core + sunpot-texture) ------
image="bsvr.gis.lrg.tum.de/citydb-v4-solar:$tag"

echo "$image"

DOCKER_BUILDKIT=1 \
docker build . \
  -t "$image" \
  --build-arg CITYDB_V4_SOLAR_VERSION=$version

docker push "$image"
