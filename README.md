# Betting Analytics - Android App

Profesjonalna aplikacja Android do analizy i typowania zakładów bukmacherskich z zaawansowanym systemem predykcji.

## Funkcjonalności

- **Dashboard** - Wyświetlanie dzisiejszych top 10 tipów z szczegółami meczów, kursami, wartością oczekiwaną i rekomendacjami Kelly Criterion
- **Typy Wysokiej Pewności** - Filtrowanie tipów z prawdopodobieństwem wygranej >80% (max 15 tipów)
- **Statystyki Wydajności** - ROI, procent wygranych, śledzenie zysków/strat
- **Historia Tipów** - Przeglądanie poprzednich tipów z filtrowaniem
- **Powiadomienia Push** - Firebase Cloud Messaging dla alertów o nowych tipach
- **Offline Mode** - Lokalna baza danych (Room) z synchronizacją
- **Interfejs w Języku Polskim** - Pełna lokalizacja UI

## Technologia

- **Kotlin** - Język programowania
- **Jetpack Compose** - Nowoczesny UI framework
- **Room Database** - Lokalna baza danych
- **Retrofit** - HTTP client
- **Firebase** - Push notifications
- **Koin** - Dependency injection
- **Material Design 3** - Design system

## Wymagania

- Android 8.0+ (API 26)
- Android Studio Hedgehog lub nowszy
- JDK 17

## Setup

### 1. Klonowanie projektu

```bash
git clone <repository-url>
cd BettingAnalytics
```

### 2. Konfiguracja Firebase

1. Przejdź do [Firebase Console](https://console.firebase.google.com/)
2. Utwórz nowy projekt lub wybierz istniejący
3. Dodaj aplikację Android
4. Pobierz plik `google-services.json`
5. Umieść plik w `app/` katalogu

### 3. Konfiguracja API URL

Edytuj plik `app/src/main/java/com/bettinganalytics/di/AppModule.kt`:

```kotlin
fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
    return Retrofit.Builder()
        .baseUrl("https://YOUR_API_URL/")  // Zmień na URL twojego backendu
        .addConverterFactory(GsonConverterFactory.create())
        .client(okHttpClient)
        .build()
}
```

### 4. Build i Run

```bash
# Build aplikacji
./gradlew build

# Uruchomienie na emulatorze
./gradlew installDebug

# Uruchomienie na urządzeniu
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Struktura Projektu

```
app/src/main/java/com/bettinganalytics/
├── MainActivity.kt                 # Entry point
├── BettingAnalyticsApplication.kt  # App initialization
├── data/
│   ├── api/                       # Retrofit API service
│   ├── db/                        # Room database
│   ├── models/                    # Data models
│   └── repository/                # Data repository
├── di/                            # Koin modules
├── services/                      # Firebase notification service
└── ui/
    ├── screens/                   # Compose screens
    ├── theme/                     # Theme configuration
    └── viewmodel/                 # ViewModels
```

## API Integration

Aplikacja łączy się z backendem tRPC na następujących endpointach:

- `GET /api/trpc/analytics.getTodaysTips` - Dzisiejsze typy
- `GET /api/trpc/analytics.getHighConfidenceTips` - Typy >80% pewności
- `GET /api/trpc/analytics.getPreviousTips` - Historia tipów
- `GET /api/trpc/analytics.getPerformanceStats` - Statystyki

## Baza Danych

Aplikacja używa Room database do lokalnego cachowania tipów:

```
tips (table)
├── id (PK)
├── matchId
├── tipType
├── predictedProb
├── bookmakersOdd
├── expectedValue
├── kellyCriterion
├── confidence
├── status
└── ... (inne pola)
```

## Push Notifications

Firebase Cloud Messaging jest skonfigurowany do wysyłania powiadomień o:
- Nowych tipach
- Zmianach statusu tipów (wygrana/przegrana)
- Alertach o wysokim EV

## Testowanie

```bash
# Uruchomienie unit testów
./gradlew test

# Uruchomienie instrumented testów
./gradlew connectedAndroidTest
```

## Build APK dla Google Play

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (wymagane keystore)
./gradlew assembleRelease -Pandroid.injected.signing.store.file=path/to/keystore.jks \
    -Pandroid.injected.signing.store.password=password \
    -Pandroid.injected.signing.key.alias=alias \
    -Pandroid.injected.signing.key.password=password
```

## Optymalizacja

- Lazy loading tipów
- Caching danych w Room DB
- Offline mode z synchronizacją
- Optymalizacja baterii (background sync)
- Kompresja obrazów i zasobów

## Troubleshooting

### Błąd: "Cannot find symbol: class R"
```bash
./gradlew clean build
```

### Błąd: "Failed to connect to API"
- Sprawdź URL backendu w AppModule.kt
- Upewnij się, że backend jest dostępny
- Sprawdź ustawienia firewall/proxy

### Błąd: Firebase initialization failed
- Upewnij się, że plik google-services.json jest w app/ katalogu
- Zsynchronizuj projekt z Gradle

## Licencja

MIT License

## Kontakt

Dla pytań i wsparcia, skontaktuj się z zespołem.
