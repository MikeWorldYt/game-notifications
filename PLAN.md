# GameNotif — Development Plan

Android reminder app (Kotlin) for game resets, claim cooldowns, deadlines and resource recharge. Exact alarms run offline on the phone; a custom backend handles backup and sync.

## Decisions

| Area | Decision |
| --- | --- |
| App | Kotlin + Jetpack Compose |
| Alarms | AlarmManager exact (`setExactAndAllowWhileIdle`) |
| Local DB | Room (SQLite), the app works offline |
| Backend | Ktor (Kotlin), pending: confirm against Rust |
| Server DB | PostgreSQL |
| Sync | WorkManager |
| Deploy | Docker on a small VPS |

Out of v1: iOS, desktop, server-side push (FCM).

## Task types

All four types resolve to one result: the next fire instant (`next_fire_at`).

| Type | Example | Next fire |
| --- | --- | --- |
| Daily reset | Blue Archive, 1:00 PM | Next occurrence of the time in its time zone (America/Mexico_City) |
| Cooldown | Claim every 3 h | On "claimed": now + 3 h. If not marked, notify once and wait |
| Deadline | Drop until December 17 | Alerts 3 days, 1 day and 3 h before; cancelled on complete |
| Recharge | Wplace, 1 px / 30 s, cap 12,000 | Time to target from the formula below |

A plain countdown timer is a cooldown started by hand.

```
t = (target - current) * seconds_per_unit
```

Recharge stores the current value with its timestamp and computes on demand, with no running counter. A percentage target converts to an amount: 80% of 12,000 = 9,600. From 3,700 px: 6,000 px in 19 h 10 min, 9,600 px in 49 h 10 min.

## Data model

One tasks table with common fields and a per-type params block, same shape in Room and PostgreSQL.

| Field | Purpose |
| --- | --- |
| `id` (UUID) | Same id in app and server |
| `name`, `game` | Task name and its game |
| `type` | reset, cooldown, deadline or recharge |
| `params` (JSON) | Time and zone, duration, date and alerts, or cap, rate, current value and target |
| `state` | active, waiting or completed |
| `next_fire_at` | Next alert in UTC |
| `last_completed_at` | Last time marked done |
| `updated_at`, `deleted` | For sync; latest change wins |

Plus a per-game templates table with default params (e.g. Wplace: 30 s and 12,000).

## Phases

| Phase | Deliverable | Done when |
| --- | --- | --- |
| 1. Logic core | Pure Kotlin module with the 4 types and unit tests | The Blue Archive and Wplace examples give the expected results |
| 2. Local app | Room, list and create screens, exact alarms, reschedule on reboot, permissions | An alarm rings with the app closed and the phone locked |
| 3. Useful notifications | "Claimed" and "Snooze" buttons inside the notification | Claiming from the notification restarts the cooldown |
| 4. Templates | Blue Archive and Wplace ready to use | One task of each created in under 30 seconds |
| 5. Backend | Ktor, PostgreSQL, access token, sync API, Docker | The API answers on the VPS and passes its tests |
| 6. Sync | WorkManager, conflict resolution by `updated_at` | Two devices show the same tasks |
| 7. Release | Signed APK, 48 h test | No missed alerts in 48 h of real use |

## Risks and testing

- **Android kills background apps.** Some brands (Xiaomi, Samsung, Huawei) are aggressive. Ask to exclude the app from battery optimization and test on a real phone.
- **Exact alarm permission.** Android 12+ requires `SCHEDULE_EXACT_ALARM`; the app must guide the user when it is missing.
- **Time zones and DST.** Resets are stored with their zone and recomputed; test clock changes.
- **Device clock changed.** Recompute alarms when a change is detected.
- **Game rules change.** Template params are editable, not hard-coded.

Testing: unit tests for the phase 1 logic, emulator with advanced time for alarms, and 48 h on a real phone before closing v1.

## Open decisions

- [ ] Backend in Ktor (current assumption) or Rust
- [ ] Minimum Android version
- [ ] Loud alarm or regular notification, per task type
- [ ] Single user or multiple
- [ ] App name
