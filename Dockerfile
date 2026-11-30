# Sensible Studio in a container: an author instance with the Weekender demo site.
#
#   docker compose up            (compose.yml beside this file), then http://localhost:4502, admin / admin
#
# The image is built from this repository, as a release is (bin/studio dist), for the processor of the
# machine that builds it: the media service is compiled there too. The first build takes about fifteen
# minutes; the instance's data is kept in a volume, so a new image starts from the same content.

# ---------------------------------------------------------------- the build: Java, Node.js and Rust
FROM maven:3.9-eclipse-temurin-21 AS build
RUN apt-get update \
 && apt-get install -y --no-install-recommends zip unzip curl ca-certificates build-essential pkg-config \
 && rm -rf /var/lib/apt/lists/*
COPY --from=node:20-bookworm-slim /usr/local/bin/node /usr/local/bin/node
COPY --from=node:20-bookworm-slim /usr/local/lib/node_modules /usr/local/lib/node_modules
RUN ln -s ../lib/node_modules/npm/bin/npm-cli.js /usr/local/bin/npm \
 && ln -s ../lib/node_modules/npm/bin/npx-cli.js /usr/local/bin/npx
ENV RUSTUP_HOME=/usr/local/rustup CARGO_HOME=/usr/local/cargo PATH=/usr/local/cargo/bin:$PATH
RUN curl -sSf https://sh.rustup.rs | sh -s -- -y --profile minimal --default-toolchain stable --no-modify-path

WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 \
    --mount=type=cache,target=/root/.npm \
    --mount=type=cache,target=/usr/local/cargo/registry \
    bin/studio dist container \
 && mkdir -p /out \
 && tar -xzf dist/sensible-studio-container-linux-*.tar.gz -C /out \
 && mv /out/sensible-studio-container-linux-* /out/sensible-studio

# ---------------------------------------------------------------- what runs: Java 21 and the release
FROM eclipse-temurin:21-jre
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl unzip ca-certificates \
 && rm -rf /var/lib/apt/lists/* \
 && useradd --system --home-dir /var/lib/sensible-studio --create-home --shell /usr/sbin/nologin studio
COPY --from=build /out/sensible-studio /opt/sensible-studio
COPY docker/entrypoint.sh /usr/local/bin/studio-entrypoint
RUN chmod 755 /usr/local/bin/studio-entrypoint

# Everything the instance writes is under /var/lib/sensible-studio (its repository, the media service's
# files, what the first start downloads from Maven Central): one volume keeps it.
ENV HOME=/var/lib/sensible-studio \
    AUTHOR_HOME=/var/lib/sensible-studio/author \
    STUDIO_DEMO=true \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
USER studio
WORKDIR /opt/sensible-studio
VOLUME /var/lib/sensible-studio
EXPOSE 4502
HEALTHCHECK --interval=30s --timeout=10s --start-period=5m --retries=5 \
  CMD curl -fsS -o /dev/null -u admin:admin http://localhost:4502/system/health.json || exit 1
ENTRYPOINT ["studio-entrypoint"]
