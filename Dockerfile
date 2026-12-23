# --- Stage 1: Build bundle Kotlin/JS/Wasm (AumoWasm / :composeApp) ---
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /workspace

COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties* ./
COPY gradle ./gradle
COPY composeApp/build.gradle.kts ./composeApp/build.gradle.kts

RUN chmod +x gradlew

COPY composeApp/src ./composeApp/src

# Pakai BuildKit cache; sesuaikan task jika target di composeApp adalah wasmJs
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :composeApp:jsBrowserProductionWebpack --no-daemon

# --- Stage 2: Serve static bundle dengan Nginx ---
FROM nginx:1.27-alpine AS runtime

ENV PORT=80
COPY nginx.conf /etc/nginx/templates/default.conf.template
COPY --from=builder /workspace/composeApp/build/dist/js/productionExecutable /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
