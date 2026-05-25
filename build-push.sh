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

# Unified sunpot image (sunpot-core + sunpot-texture) ------
image="bsvr.gis.lrg.tum.de/sunpot:$tag"

echo "$image"

DOCKER_BUILDKIT=1 \
docker build . \
  -t "$image" \
  --build-arg SUNPOT_VERSION=$version

docker push "$image"
