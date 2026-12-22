<div align="center">

# GameNotif

**Android reminder app for games**: daily resets, claim cooldowns, deadlines and resource recharge. Alarms are exact and run offline on the phone; an optional self-hosted backend handles backup and sync between devices.

[![Release](https://img.shields.io/github/v/release/MikeWorldYt/game-notifications?label=release)](https://github.com/MikeWorldYt/game-notifications/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/MikeWorldYt/game-notifications/build.yml?branch=master&label=build)](https://github.com/MikeWorldYt/game-notifications/actions/workflows/build.yml)
![Android](https://img.shields.io/badge/android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/kotlin-Compose%20%2B%20Ktor-7F52FF?logo=kotlin&logoColor=white)

[Install](#install-the-app) · [Use](#use-the-app) · [Sync server](#sync-server-optional) · [Build](#build-from-source) · [Releases](https://github.com/MikeWorldYt/game-notifications/releases)

</div>

---

## Features

- **Four task types**: daily reset, cooldown, deadline and recharge. Each resolves to one next alert time.
- **Exact alarms** that survive app kills and reboots.
- **Actionable notifications** with "Claimed" and "Snooze" buttons.
- **Offline first**: everything is stored locally (Room); the server is optional.
- **Optional sync** between devices through your own server.
- **Account links** to import timers from HoYoLAB and SKPORT.
- **In-app updates** from GitHub releases.

## Install the app

Requires Android 8.0 (API 26) or newer.

1. Open the [latest release](https://github.com/MikeWorldYt/game-notifications/releases/latest) on your phone.
2. Download `game-notifications-<version>.apk`.
3. Open the file and allow installing from your browser or file manager when Android asks.
4. On first launch, grant:
   - **Notifications**, so alerts can be shown.
   - **Alarms & reminders** (exact alarms), so alerts fire on time.
   - **Unrestricted battery usage** for the app. Xiaomi, Samsung and Huawei phones may kill background apps otherwise.

After the first install the app checks for new releases and can update itself from Settings.

## Use the app

1. Tap add and pick a task type (reset, cooldown, deadline or recharge).
2. Fill in the game, name and parameters, or start from a game template.
3. When an alert fires, use **Claimed** to restart a cooldown or **Snooze** to be reminded later.

| Type | Example | Next alert |
| --- | --- | --- |
| Daily reset | Reset at 1:00 PM | Next occurrence of that time in its time zone |
| Cooldown | Claim every 3 h | Now + 3 h after you mark it claimed |
| Deadline | Event ends December 17 | Alerts before the date, cancelled on complete |
| Recharge | 1 px / 30 s, cap 12,000 | Time to reach your target amount |

## Sync server (optional)

The server is a Ktor + PostgreSQL service packaged with Docker. Skip this section if you only use one phone.

Requirements: Docker with Compose.

```bash
git clone https://github.com/MikeWorldYt/game-notifications.git
cd game-notifications
cp .env.example .env
```

Edit `.env` and set `DB_USER`, `DB_PASSWORD` and `ACCESS_TOKEN` (a random value of at least 32 characters, for example `openssl rand -hex 32`). Then start it:

```bash
docker compose up -d --build
```

The API listens on `127.0.0.1:${PORT:-8080}` only. Put a reverse proxy with HTTPS (Caddy, nginx) in front of it before exposing it to the internet. Check it with:

```bash
curl http://127.0.0.1:8080/health
```

Then, in the app, open Settings → Server sync and enter the server URL and the same `ACCESS_TOKEN`.

## Build from source

Requirements: JDK 17 and the Android SDK.

```bash
./gradlew :core:test :server:test    # unit tests
./gradlew :app:assembleDebug         # debug APK
./gradlew :server:buildFatJar        # server jar
```

Release builds are signed in CI when a `v*` tag is pushed; they read the keystore from the `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` environment variables.

## Project layout

| Module | Purpose |
| --- | --- |
| `core/` | Pure Kotlin task logic, shared by app and server |
| `app/` | Android app (Jetpack Compose, Room, AlarmManager, WorkManager) |
| `server/` | Ktor + PostgreSQL sync API |

The development plan lives in [PLAN.md](PLAN.md).
