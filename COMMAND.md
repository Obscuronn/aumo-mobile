# 1. Cek konfigurasi & sinkronisasi semua modul dulu

./gradlew tasks --dry-run

# 2. Tes compile modul :shared (Android + JS)

./gradlew :shared:compileDebugKotlinAndroid :shared:compileKotlinJs

# 3. Tes compile :app Android (tanpa paket APK penuh dulu)

./gradlew :app:compileDebugKotlin

# 4. Tes compile :webApp (sesuaikan task JS/Wasm-nya)

./gradlew :webApp:compileProductionExecutableKotlinJs

# atau kalau dev:

./gradlew :webApp:compileDevelopmentExecutableKotlinJs
