# --- Stage 1: Build bundle Kotlin/JS (:webApp) ---
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /workspace

COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties* ./
COPY gradle ./gradle
COPY app/build.gradle.kts ./app/build.gradle.kts
COPY shared/build.gradle.kts ./shared/build.gradle.kts
COPY webApp/build.gradle.kts ./webApp/build.gradle.kts

RUN chmod +x gradlew

COPY shared/src ./shared/src
COPY webApp/composeApp/src ./webApp/composeApp/src

# Tanpa --offline; pakai BuildKit cache agar build berikutnya tetap cepat
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :composeApp:jsBrowserProductionWebpack --no-daemon

# --- Stage 2: Serve static bundle dengan Nginx ---
FROM nginx:1.27-alpine AS runtime

ENV PORT=80
COPY nginx.conf /etc/nginx/templates/default.conf.template
COPY --from=builder /workspace/webApp/build/dist/js/productionExecutable /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
