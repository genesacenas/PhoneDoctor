# PhoneDoctor
Phone diagnostic in one place

![Phone Doctor poster](docs/phone-doctor-poster.png)

*Phone Doctor, on the phone it examines.*

![Phone Doctor running](docs/phone-doctor.jpg)

*At work on the phone that built it — HEALTHY, no issues found: battery, storage, memory, CPU, network and device, all on one face.*

---

All the phone's vital signs on one face — health verdict, battery, storage,
memory, CPU, network, and the running apps — written in **plain Java**, built
**without Gradle**, and small enough to read all of it (four Java files,
846 lines), so you can understand every statement.

Most diagnostic tools are scattered one per screen, buried in settings, or
wrapped in ads. Phone Doctor was built because the readings a phone already
keeps about itself should stand in one place, in the open, refreshing as
you watch.

## What it does

- **Health verdict first** — the face opens with the doctor's summary and
  its detail line, before any numbers.
- **The vital signs, each with its bar**: battery, storage, memory, CPU —
  plus network and device lines in text.
- **Running apps listed**, each with a **CLOSE** button, and **Optimize Now**
  to act on the whole list at once.
- **Auto-refresh every 3 seconds** — the readings are live, not a snapshot.
- **A session log** (`DoctorLog`) with its own viewer screen, so what the
  doctor saw and did can be read back.
- **One permission only**: `KILL_BACKGROUND_PROCESSES` — the permission
  behind CLOSE and Optimize. No INTERNET permission exists in the app.

## The honest limits — read this before trusting it

- The readings are **the system's own numbers**, read through the public
  Android APIs. The doctor reports; it does not calibrate the instruments.
- CLOSE and Optimize stop **background processes** — that is all Android
  lets any app do. A stopped app may restart itself; that is the system
  working as designed, not the button failing.
- A verdict is a summary of thresholds, not a prophecy. It tells you what
  is under pressure now, not what will fail next month.

## How it works, block by block

| # | File | Job |
|---|------|-----|
| 1 | `DoctorActivity.java` | the face: verdict, the vital-sign bars, the apps list, Optimize, the 3-second refresh loop |
| 2 | `PhoneStats.java` | the measurements: battery, storage, memory, CPU, network, device — read from the system, nothing invented |
| 3 | `DoctorLog.java` | the session log: what was seen and done, kept in order |
| 4 | `LogViewActivity.java` | the log's viewer screen |

## Build it

You need JDK 17+ and the Android SDK (platform android-34, build-tools).
No Gradle, no Android Studio.

```bash
bash build.sh
```

The APK lands in `build/PhoneDoctor.apk`, signed with your debug key —
fine for study and testing. In Termux the same script works if you point
`ANDROID_HOME` (or the individual tool variables) at your SDK.

For a **release** signed with your own key:

```bash
KEYSTORE_FILE=my.keystore KEYSTORE_PASS=... KEY_ALIAS=... KEY_PASS=... \
  bash build.sh
```

The version lives in `AndroidManifest.xml` (`versionCode` / `versionName`).
Android grades updates by `versionCode`: same package, same key, higher
code — or the update will not install over the old one.

### GitHub Actions (optional)

- **Build APK** runs on every push and offers the APK as an artifact.
- **Release APK** runs when you push a tag like `v1.0` and publishes a
  release whose asset carries its tag: `PhoneDoctor-v1.0.apk`.
- Add a `KEYSTORE_B64` secret (base64 of your keystore) plus `KEYSTORE_PASS`,
  `KEY_ALIAS`, `KEY_PASS` and releases sign with your key. Without them,
  a temporary debug key is used — fine for study, but it cannot update an
  earlier install.

## Study it

Read in this order: the manifest first (one permission, two screens —
that is the app's whole promise), then `PhoneStats` (where every number
comes from), then the face that presents them. Then try, one at a time:

1. Follow one reading end to end: where `PhoneStats` measures the battery,
   and where `DoctorActivity` turns it into a bar and a line of text.
2. Find the verdict: which readings feed it, and at what thresholds it
   changes its mind.
3. Find the 3-second loop: what starts it, what stops it, and why a
   diagnostics face must not refresh faster than the system settles.
4. Press CLOSE on a running app, then find in the source the exact call
   you just made — and the permission that allows it.
5. Read the log after an Optimize: what the doctor wrote down, and what
   it chose not to claim.

Every statement must be understood. That is the exercise.

## License

GNU GPL v2 — see `LICENSE`.

Developed by Bain Amigo. Built on a phone, with Termux and the Android
SDK command-line tools — no desktop, no IDE.
