# --- Stage 1: Build bundle Kotlin/JS/Wasm (AumoWasm / :composeApp) ---
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /workspace

# Salin file Gradle milik proyek AumoWasm (bukan root AumoMobile)
COPY wepApp/gradlew wepApp/settings.gradle.kts wepApp/build.gradle.kts wepApp/gradle.properties* ./
COPY wepApp/gradle ./gradle
COPY wepApp/composeApp/build.gradle.kts ./composeApp/build.gradle.kts

RUN chmod +x gradlew

# Salin source composeApp (dan file konfigurasi modul jika ada)
COPY wepApp/composeApp/src ./composeApp/src

# Pakai BuildKit cache; sesuaikan task jika target di composeApp adalah wasmJs
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :composeApp:jsBrowserProductionWebpack --no-daemon

# --- Stage 2: Serve static bundle dengan Nginx ---
FROM nginx:1.27-alpine AS runtime

ENV PORT=80
COPY wepApp/nginx.conf /etc/nginx/templates/default.conf.template
COPY --from=builder /workspace/composeApp/build/dist/js/productionExecutable /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
