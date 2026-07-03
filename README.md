# Persian (Jalali) Calendar — IntelliJ Plugin

Shows dates throughout the IDE in the Persian/Jalali/Shamsi calendar. The conversion is a
pure, self-contained algorithm (no ICU4J, no `java.util.Calendar`, no OS locale calendar) —
it always computes the Persian date the same way regardless of the host machine's date/time
settings or locale, using the actual instant (`LocalDate.now()` / `LocalDateTime.now()`) as
the only input.

## What it does

- **Status bar widget** — live Persian date/time, updates every second, click to open the calendar tool window, hover for the full weekday name.
- **"Persian Calendar" tool window** (right side dock) — a navigable month grid (prev/next/Today), click any day to see its Gregorian equivalent.
- **Editor inline hints** — automatically detects Gregorian-looking dates in open files (`yyyy-MM-dd`, `yyyy/MM/dd`, `dd/MM/yyyy`, `dd-MM-yyyy`) and renders the Persian equivalent right after them as a subtle inline hint. Purely visual, never edits your file.
- **Settings page** (Settings → Tools → Persian Calendar) — toggle Persian vs. Latin digits, numeric/long/full date format, separator character, and turn the status bar widget / inlay hints on or off independently.

## Project layout

```
src/main/java/com/example/persiancalendar/
  PersianCalendarConverter.java   core Gregorian<->Jalali math (no IntelliJ deps at all)
  PersianDateFormatter.java       digit style / format strings
  settings/                       PersistentStateComponent + Configurable (Settings UI)
  statusbar/                      StatusBarWidget + its factory
  toolwindow/                     Swing calendar panel + ToolWindowFactory
  inlay/                          EditorFactoryListener that renders inline date hints
src/test/java/...                 JUnit 5 tests for the converter (known dates + 1600+ round-trips)
src/main/resources/META-INF/plugin.xml
```

## Build & run

Requires JDK 17+ and internet access (Gradle needs to download the IntelliJ Platform SDK the first time).

This project doesn't ship a Gradle wrapper jar (binary file), so first run `gradle wrapper`
once with any locally installed Gradle 8.x to generate `gradlew` / `gradlew.bat`, then use
`./gradlew` from then on — or just substitute `gradle` for `./gradlew` below throughout.

```bash
gradle wrapper              # one-time, generates ./gradlew
./gradlew buildPlugin      # produces build/distributions/persian-calendar-plugin-1.0.0.zip
./gradlew runIde           # launches a sandbox IDE with the plugin installed, for quick testing
./gradlew test             # runs the converter unit tests
```

To install the built zip into your real IDE: **Settings → Plugins → ⚙️ → Install Plugin from Disk…**
and pick the zip from `build/distributions/`.

By default `build.gradle.kts` targets IntelliJ IDEA Community `2023.3`. To build against a
different IntelliJ-based IDE (PyCharm, WebStorm, Rider, etc.) or a newer version, edit the
`create("IC", "2023.3")` line — e.g. `create("PY", "2024.1")`.

## Notes / limitations

- Built-in file-system timestamps (Project view "Date Modified" column, VCS log author dates,
  etc.) are rendered by IntelliJ's own internal renderers, which the public plugin API does
  not let a plugin override in-place. Rather than silently failing to do that, this plugin
  focuses on the surfaces that **are** genuinely extensible: the status bar, a dedicated tool
  window, and editor inlay hints — which together give you a Persian date almost everywhere
  you're actually looking while coding.
- The inlay-hint date detector is intentionally simple (regex-based) and only recognizes a
  few common numeric date shapes. Extend the patterns in `DateInEditorInlayCollector` if you
  want it to also catch dates in a specific format your codebase uses.
