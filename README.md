# Jawla (جولة) — Android inspection checklist app

Source of build 772: the Java sources, the Android resources, the checklist content, the JVM test
harness, the build scripts and the Arabic delivery reports. There is no Gradle project here; the build
is plain shell scripts driving the Android SDK tools.

## Layout

| Path | What it is |
| --- | --- |
| `src-jawla/` | Java sources (`com.hassan.jawla`) |
| `res-jawla/` | Android resources: layouts, drawables, launcher icons, themes |
| `assets-jawla/` | Checklist content: `areas/*.json` (one file per area, items with ids, Arabic text, severity, clause reference) and `translations/` |
| `test-jawla/` | JVM harness, Android stubs, `run-tests.sh` and the last run log |
| `docs-jawla/` | Delivery and test reports (Arabic) for the builds up to 772 |
| `tools/` | Build gates and helper scripts: screen inventory, strings gate, icon and catalogue scripts |
| `AndroidManifest-jawla.xml` | The manifest |
| `build-jawla.sh` | The build script |
| `validate-content.py` | Content gate: the checklist files must be whole before anything is built |
| `vc-jawla.txt` | Current versionCode |

## Requirements

Bash, Python 3, JDK 17, Android SDK Platform 34, Build Tools 34.0.0 and `zip`.
Set `JAVA_HOME` and `ANDROID_HOME` before building.

## Test

```bash
bash test-jawla/run-tests.sh
```

## Build

```bash
bash build-jawla.sh
```

The script runs the gates first: the JVM harness, the screen inventory check, the hardcoded-Arabic
strings gate and the content gate. A failing gate stops the build before an APK is packaged.

## Signing

The release keystore is **not** in this repository. To sign, pass the keystore and its passwords
through the environment, as `docs-jawla/DELIVERY-772.md` describes:

```bash
export JAWLA_KEYSTORE=/path/to/release.jks   # defaults to ./keystore.jks when unset
export JAWLA_KS_PASS=...                     # keystore password
export JAWLA_KEY_PASS=...                    # key password
```

`build-jawla.sh` reads all three and stops with a clear message when the two passwords are unset.
The original keystore is required to install a new build as an update over an installed copy.

## Version code

`vc-jawla.txt` holds the current versionCode. Each build increments it and writes the new value back,
so a rebuild always ships a higher versionCode than the one before it.

## Publishing a new build

A new build goes up as one commit on `main` of this repository, pushed with a fine-grained token
scoped to this repository only with Contents: read and write. That keeps the history to one commit per
build instead of a trail of upload scaffolding.
