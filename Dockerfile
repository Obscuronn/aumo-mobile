# --- Stage 1: Build bundle Kotlin/JS (:webApp) ---
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /workspace

COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
COPY shared/build.gradle.kts ./shared/build.gradle.kts
COPY webApp/build.gradle.kts ./webApp/build.gradle.kts

RUN chmod +x gradlew
# Download dependency dulu agar layer ter-cache
RUN ./gradlew :webApp:jsBrowserProductionWebpack --offline --dry-run || ./gradlew :webApp:tasks --offline > /dev/null

COPY shared/src ./shared/src
COPY webApp/src ./webApp/src

# Ganti ke jsBrowserDistribution jika memakai Compose/JS distribution
RUN ./gradlew :webApp:jsBrowserProductionWebpack --no-daemon

# --- Stage 2: Serve static bundle dengan Nginx ---
FROM nginx:1.27-alpine AS runtime

COPY nginx.conf /etc/nginx/conf.d/default.conf

# Sesuaikan path output dengan hasil build :webApp (js/packages/webApp/kotlin atau distributions)
COPY --from=builder /workspace/webApp/build/distributions /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]