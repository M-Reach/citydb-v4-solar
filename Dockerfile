# =============================================================================
# SunPot — Unified Docker image for sunpot-core and sunpot-texture
# =============================================================================
# Build stage — build both modules in one pass
# =============================================================================
FROM eclipse-temurin:11-jdk-focal AS builder

# Install git (gradle is provided by the Gradle wrapper)
RUN apt-get update && apt-get install -y git && rm -rf /var/lib/apt/lists/*

ARG SUNPOT_VERSION=main
ENV SUNPOT_VERSION=${SUNPOT_VERSION}

WORKDIR /build-temp
COPY . .

RUN set -x && \
  git checkout ${SUNPOT_VERSION} && \
  chmod +x gradlew && \
  ./gradlew "sunpot-core:installDist" "sunpot-texture:installDist"

# =============================================================================
# Runtime stage — include both tools with dispatch entrypoint
# =============================================================================
FROM eclipse-temurin:11-jre-focal AS runtime

WORKDIR /sunpot

# Copy sunpot-core install
COPY --from=builder /build-temp/sunpot-core/build/install/sunpot-core/ ./core/

# Copy sunpot-texture install
COPY --from=builder /build-temp/sunpot-texture/build/install/sunpot-texture/ ./texture/

# Make both binaries executable
RUN set -x && \
  chmod -v u+x /sunpot/core/bin/sunpot-core && \
  chmod -v u+x /sunpot/texture/bin/sunpot-texture

# Copy and activate the dispatch entrypoint
COPY entrypoint.sh /sunpot/entrypoint.sh
RUN chmod +x /sunpot/entrypoint.sh

ENTRYPOINT ["/sunpot/entrypoint.sh"]
