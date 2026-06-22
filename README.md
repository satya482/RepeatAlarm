# RepeatAlarm

A no-ads, no-fluff Android repeat alarm app built for sedentary software developers. Set an alarm to fire every N minutes or hours — not just once a day — with health-nudge presets, a scheduling window, and per-alarm stats.

---

## Why This Exists

Standard Android alarms fire at a fixed time of day. This app fires on a **repeating interval** — every 20 minutes, every hour, whatever you set. Designed around the real problem: sitting at a desk for 2+ hours without moving, drinking water, or resting your eyes.

---

## Features

### Core
| Feature | Detail |
|---|---|
| Repeat interval | Every 1 min – 24 hr (stored in minutes) |
| Reliable delivery | `AlarmManager.setExactAndAllowWhileIdle()` — survives Doze mode |
| Wake screen | Full-screen intent wakes lock screen on alarm |
| Custom alarm sound | System ringtone picker |
| Vibration | Configurable per alarm |
| Snooze | +1 / +2 / +5 min from ring screen |
| Toggle without deleting | Enable/disable per alarm |
| Boot recovery | `BootReceiver` reschedules all enabled alarms after reboot |

### Scheduling Window
Each alarm can be restricted to fire **only on certain days and hours**:

- **Days of week** — pick any combination of Sun–Sat, or use quick presets: **Weekdays / Weekends / Every day**
- **Time window** — alarm only rings within a configured window (e.g. 9am–5pm); outside the window it skips silently and reschedules to the next valid slot
- **Window presets** — Working hours (9am–5pm), Extended work (9am–6pm), Waking hours (8am–8pm), Core hours (10am–4pm)

### Health Presets
One-tap setup for common sedentary-developer reminders:

| Preset | Interval | Notes |
|---|---|---|
| 👁️ Eye Rest | 20 min | 20-20-20 rule |
| 💧 Hydration | 45 min | Drink water |
| 🪑 Posture Check | 30 min | Straighten up |
| 🧘 Stretch | 60 min | Full-body |
| 🔙 Lower Back | 45 min | 8 targeted exercises shown on ring screen |
| 🍅 Pomodoro | 25 min | Focus session |

### Lower Back Stretch Suggestions
When a **Lower Back** or **Stretch** alarm fires, the ring screen shows a randomly selected exercise:

1. Cat-Cow
2. Knee-to-Chest
3. Seated Spinal Twist
4. Hip Flexor Lunge
5. Child's Pose
6. Pelvic Tilt
7. Standing Back Extension
8. Figure-4 Stretch

Each shows: exercise name · technique cue · hold duration. No images — keeps APK small.

### Stats & Logs
Tap **📊 Stats** on any alarm card to see:

- 🔥 **Current streak** — consecutive days with at least one dismiss
- **Today / This week / All time**: Fires · Dismissed · Snoozed
- **Dismiss rate %** — all-time accountability score
- **Recent activity log** — last 200 entries with timestamp + action

Every ring event is logged:
- ✓ **Dismissed** — you got up and did the thing
- 💤 **Snoozed** — +N min, logged with snooze duration
- ⏭ **Skipped** — outside active window, rescheduled silently

---

## Architecture

```
MVVM + Room + AlarmManager (single-shot chained)
```

**Why single-shot chained instead of `setRepeating()`?**  
`AlarmManager.setRepeating()` is inexact from API 19+. Each alarm fires exactly once via `setExactAndAllowWhileIdle()`, and the `BroadcastReceiver` schedules the next one after each ring — giving precise, Doze-resistant delivery.

### Project Structure

```
app/src/main/
├── java/com/satya/repeatalarm/
│   ├── App.kt                          # Application — notification channels
│   ├── data/
│   │   ├── db/
│   │   │   ├── AlarmEntity.kt          # Room entity (alarms table)
│   │   │   ├── AlarmDao.kt             # CRUD + Flow queries
│   │   │   ├── AlarmDatabase.kt        # Room DB v2, migration 1→2
│   │   │   ├── AlarmLog.kt             # Log entity (alarm_logs table)
│   │   │   └── AlarmLogDao.kt          # Log queries (counts, streak data)
│   │   └── AlarmRepository.kt          # Single source of truth
│   ├── scheduler/
│   │   ├── AlarmScheduler.kt           # setExactAndAllowWhileIdle wrapper
│   │   └── WindowScheduler.kt          # Next-fire-time respecting day + window
│   ├── receiver/
│   │   ├── AlarmReceiver.kt            # Fires alarm; checks window; reschedules
│   │   └── BootReceiver.kt             # Reschedules all enabled alarms on boot
│   ├── service/
│   │   └── AlarmService.kt             # Foreground service — sound + vibration
│   └── ui/
│       ├── main/
│       │   ├── MainActivity.kt
│       │   ├── MainViewModel.kt
│       │   └── AlarmAdapter.kt
│       ├── create/
│       │   ├── CreateEditAlarmActivity.kt
│       │   └── CreateEditAlarmViewModel.kt
│       ├── ring/
│       │   ├── AlarmRingActivity.kt    # Full-screen: Dismiss / Snooze / Stretch tip
│       │   └── StretchTips.kt          # 8 hardcoded lower-back exercises
│       └── stats/
│           ├── AlarmStatsActivity.kt
│           ├── AlarmStatsViewModel.kt  # Streak + period counts
│           └── LogAdapter.kt
```

### Key Data Model

```kotlin
@Entity(tableName = "alarms")
data class AlarmEntity(
    val label: String,
    val intervalMinutes: Int,
    val soundUri: String?,
    val vibrate: Boolean,
    val isEnabled: Boolean,
    val nextFireEpochMs: Long,
    val template: AlarmTemplate?,
    val dismissCountToday: Int,
    val dismissCountDate: String,     // "YYYY-MM-DD" IST
    // Scheduling window (v2)
    val activeDaysBitmask: Int,       // 0 = every day; bit0=Sun…bit6=Sat
    val windowEnabled: Boolean,
    val windowStartMinute: Int,       // minutes from midnight
    val windowEndMinute: Int,
)
```

### Scheduling Window Logic (`WindowScheduler`)

1. Compute candidate: `now + intervalMinutes`
2. Check: is candidate on an active day AND within window?
3. If yes → schedule it
4. If no → snap to window-start of the next valid day and try again
5. Repeat up to 8 days forward; fallback to raw candidate

---

## Tech Stack

| Component | Library / API |
|---|---|
| Language | Kotlin 2.0.21 |
| Build | Gradle 8.9, AGP 8.7.3, KSP |
| Database | Room 2.7.1 |
| Async | Kotlin Coroutines 1.10.2 + Flow |
| ViewModel | Lifecycle 2.9.1 |
| UI | Material 3 (Material Design Components 1.12.0) |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 35 (Android 15) |

---

## Permissions

| Permission | Why |
|---|---|
| `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` | Precise alarm delivery |
| `RECEIVE_BOOT_COMPLETED` | Reschedule after reboot |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` | Keep alarm service alive |
| `USE_FULL_SCREEN_INTENT` | Wake lock screen on alarm |
| `POST_NOTIFICATIONS` | Android 13+ notification |
| `VIBRATE` / `WAKE_LOCK` | Vibration + screen wake |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Survive aggressive battery saver |

On first launch the app requests exact alarm permission, battery optimization exemption, and notification permission automatically.

---

## Build & Run

**Requirements:** Android Studio Hedgehog or later, JDK 17, Android SDK 35.

```bash
# Clone
git clone https://github.com/satya482/RepeatAlarm.git
cd RepeatAlarm

# Build debug APK
./gradlew assembleDebug

# Install on connected device / emulator
./gradlew installDebug
```

**Emulator notes:**
- Use API 35 (Pixel 8 profile) for full compatibility
- Enable **Windows Hypervisor Platform** in Windows Features for HAXM acceleration
- Grant exact alarm permission manually: Settings → Apps → RepeatAlarm → Alarms & Reminders → Allow

---

## Testing Checklist

- [ ] Create alarm with 1-min interval → fires within 1 min → second ring fires automatically
- [ ] Toggle off → alarm does not fire
- [ ] Force-reboot → alarm reschedules and fires on time
- [ ] Set weekdays-only + 9am–5pm window → alarm skips evenings and weekends (logged as ⏭ Skipped)
- [ ] Snooze +2 min → fires 2 min later → then resumes original interval
- [ ] Dismiss → Stats screen shows count; streak increments if dismissed today
- [ ] Lower Back preset → ring screen shows stretch exercise
- [ ] Lower Back ring on consecutive days → streak counter increases

---

## Contributing

Issues and PRs welcome. Keep it no-ads, no-tracking, no-network.
