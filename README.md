# F1 Calendar – Android

Nativní klon mého webového F1 dashboardu (`tomsix-web`) pro Android.
Stejný vzhled – grafitový tmavý motiv, červený akcent, Material 3 Expressive –
ale napsaný v Kotlinu s Jetpack Compose.

- Kalendář sezony 2026: hero se šampiony, odpočet, přehled závodů a tréninků
- Výsledky: závody (Race / Grid / Sprint / Quali), jezdci, týmy
- Profil jezdce: statistiky a výsledky závod od závodu
- Nastavení: světlý/tmavý režim, akcent, písmo (Sans / Serif / Mono),
  časová zóna a oblíbený jezdec/tým
- Data i fotky jezdců jsou zabudované v APK (snapshot sezony 2026),
  aplikace tedy funguje offline

Rozhraní je stejně jako web pouze v angličtině.

## Sestavení

Potřebuješ JDK 17 a Android SDK (platformu 35). Gradle si stáhne wrapper sám.

```bash
./gradlew assembleDebug
```

APK vznikne v `app/build/outputs/apk/debug/app-debug.apk`.

## Instalace do telefonu

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Struktura

```
f1-app/
├─ app/src/main/
│  ├─ java/xyz/tomsix/f1/
│  │  ├─ data/          – modely, načítání dat, formátování, barvy týmů
│  │  ├─ ui/            – obrazovky (Schedule, Results, Settings) a komponenty
│  │  └─ MainActivity.kt
│  ├─ assets/           – data.json, details.json, fotky jezdců
│  └─ res/              – ikona, téma, texty
├─ build.gradle.kts
└─ settings.gradle.kts
```

Data pocházejí z webového dashboardu, který je plněný z
[Jolpica F1 API](https://api.jolpi.ca/ergast/f1/).
