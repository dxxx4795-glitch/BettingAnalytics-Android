# Szybki Start - Budowanie APK

## Opcja 1: GitHub Actions (Automatyczne - Rekomendowane) ⭐

### Kroki:

1. **Utwórz repozytorium GitHub**
   - Przejdź na https://github.com/new
   - Utwórz nowe repozytorium `BettingAnalytics`
   - Nie inicjalizuj README (będziesz pushować istniejący kod)

2. **Dodaj repozytorium i push**
   ```bash
   cd android-betting-app
   git init
   git add .
   git commit -m "Initial commit"
   git branch -M main
   git remote add origin https://github.com/YOUR_USERNAME/BettingAnalytics.git
   git push -u origin main
   ```

3. **GitHub Actions automatycznie zbuduje APK**
   - Przejdź do: `https://github.com/YOUR_USERNAME/BettingAnalytics/actions`
   - Czekaj na ukończenie workflow "Build APK"
   - Pobierz APK: Actions → Build APK → Artifacts → app-debug

4. **Instalacja na urządzeniu**
   ```bash
   adb install app-debug.apk
   ```

---

## Opcja 2: Android Studio (Lokalne Budowanie)

### Wymagania:
- Android Studio Hedgehog lub nowszy
- JDK 17
- Android SDK 34

### Kroki:

1. **Otwórz projekt**
   - Android Studio → File → Open
   - Wybierz folder `android-betting-app`
   - Czekaj na synchronizację Gradle

2. **Konfiguracja Firebase (opcjonalne)**
   - Pobierz `google-services.json` z Firebase Console
   - Umieść w `app/` katalogu

3. **Zmień API URL**
   - Otwórz `app/src/main/java/com/bettinganalytics/di/AppModule.kt`
   - Zmień `baseUrl` na URL twojego backendu:
     ```kotlin
     .baseUrl("https://YOUR_API_URL/")
     ```

4. **Build APK**
   - Build → Build Bundle(s) / APK(s) → Build APK(s)
   - Czekaj na ukończenie
   - APK znajduje się w: `app/build/outputs/apk/debug/app-debug.apk`

5. **Instalacja**
   - Podłącz Samsung S24 Ultra
   - Build → Build & Run
   - Lub ręcznie: `adb install app/build/outputs/apk/debug/app-debug.apk`

---

## Opcja 3: Wiersz Poleceń (Terminal)

### Wymagania:
- JDK 17
- Android SDK
- Gradle

### Kroki:

```bash
# Przejdź do projektu
cd android-betting-app

# Ustaw zmienne środowiskowe
export ANDROID_HOME=/path/to/android-sdk
export JAVA_HOME=/path/to/java17

# Zbuduj APK
./gradlew assembleDebug

# APK będzie w: app/build/outputs/apk/debug/app-debug.apk

# Instalacja na urządzeniu
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## Konfiguracja API URL

Aplikacja łączy się z backendem na adresie:
```
https://3000-ixydivot7fnto1t6k5tgq-cb8d4dce.us1.manus.computer/
```

Aby zmienić URL:

1. Otwórz `app/src/main/java/com/bettinganalytics/di/AppModule.kt`
2. Zmień linię:
   ```kotlin
   .baseUrl("https://YOUR_NEW_URL/")
   ```
3. Przebuduj aplikację

---

## Konfiguracja Firebase (Opcjonalne - dla Push Notifications)

1. Przejdź do https://console.firebase.google.com/
2. Utwórz nowy projekt
3. Dodaj aplikację Android
4. Pobierz `google-services.json`
5. Umieść w `app/` katalogu
6. Przebuduj aplikację

---

## Troubleshooting

### "Build failed: Cannot find symbol"
```bash
./gradlew clean build
```

### "Gradle sync failed"
- File → Sync Now
- Lub: `./gradlew --refresh-dependencies`

### "Cannot connect to API"
- Sprawdź URL w AppModule.kt
- Upewnij się, że backend jest dostępny
- Sprawdź ustawienia firewall/proxy

### "Gradle daemon is busy"
```bash
./gradlew --stop
./gradlew assembleDebug
```

---

## Instalacja na Samsung S24 Ultra

### Przez USB:
```bash
# Podłącz urządzenie
adb devices  # Sprawdź, czy urządzenie jest widoczne

# Instaluj APK
adb install app-debug.apk

# Uruchom aplikację
adb shell am start -n com.bettinganalytics/.MainActivity
```

### Przez plik:
1. Skopiuj `app-debug.apk` na urządzenie
2. Otwórz menedżer plików
3. Przejdź do pliku APK
4. Kliknij i zainstaluj

---

## Wersja Release (dla Google Play)

Aby zbudować wersję release:

```bash
# Utwórz keystore (jeśli nie istnieje)
keytool -genkey -v -keystore release.keystore -keyalg RSA -keysize 2048 -validity 10000

# Zbuduj release APK
./gradlew assembleRelease \
  -Pandroid.injected.signing.store.file=release.keystore \
  -Pandroid.injected.signing.store.password=PASSWORD \
  -Pandroid.injected.signing.key.alias=ALIAS \
  -Pandroid.injected.signing.key.password=PASSWORD
```

APK będzie w: `app/build/outputs/apk/release/app-release.apk`

---

## Wsparcie

Jeśli napotkasz problemy, sprawdź:
- `README.md` - Dokumentacja projektu
- Logi: `adb logcat | grep BettingAnalytics`
- Build output: `app/build/outputs/`

Powodzenia! 🚀
