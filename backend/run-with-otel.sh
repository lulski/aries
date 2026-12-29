#!/bin/sh
set -eu

cd "$(dirname "$0")"
if [ -f .env ]; then
  set -a
  . ./.env
  set +a
fi

: "${TRACEWAY_BACKEND_TOKEN:?TRACEWAY_BACKEND_TOKEN is missing}"
TRACEWAY_URL=${TRACEWAY_URL:-http://localhost:80}
export OTEL_SERVICE_NAME=${OTEL_SERVICE_NAME:-aries-api}
export OTEL_RESOURCE_ATTRIBUTES="service.version=${APP_VERSION:-1.0.0}"
export OTEL_EXPORTER_OTLP_ENDPOINT="${TRACEWAY_URL%/}/api/otel"
export OTEL_EXPORTER_OTLP_PROTOCOL=http/protobuf
export OTEL_EXPORTER_OTLP_HEADERS="Authorization=Bearer ${TRACEWAY_BACKEND_TOKEN}"
export OTEL_TRACES_EXPORTER=otlp
export OTEL_METRICS_EXPORTER=otlp
export OTEL_EXPORTER_OTLP_METRICS_TEMPORALITY_PREFERENCE=delta
export OTEL_LOGS_EXPORTER=otlp
export OTEL_JAVAAGENT_DEBUG=${OTEL_JAVAAGENT_DEBUG:-false}

AGENT=build/opentelemetry-javaagent.jar
mkdir -p build
if [ ! -f "$AGENT" ]; then
  curl -fsSL -o "$AGENT" https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/latest/download/opentelemetry-javaagent.jar
fi

./gradlew bootJar
exec java -javaagent:"$AGENT" -jar build/libs/aries-backend.jar \
  --spring.profiles.active=local
