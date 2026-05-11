# Direnv Pro Clone

Direnv Pro Clone is an IntelliJ Platform plugin that loads environment variables from a project's root `.envrc`, reloads them after saves, and syncs them into existing run configurations.

This project is a public clone of the visible core behavior of Direnv Pro, implemented without access to the original source code.

## Features

- Detects a root-level `.envrc` when a project opens
- Shows a notification when `.envrc` is available to load
- Adds a `Load Direnv` action to the Project View context menu for `.envrc`
- Reloads automatically when the root `.envrc` file is saved
- Runs `direnv export json` and parses the result into environment variables
- Merges imported variables into IntelliJ run configurations that support environment variables
- Shows success, warning, and error notifications for load results

## Current scope

This repository is intentionally an MVP. Current behavior is limited to:

- Project root `.envrc` only
- No settings page yet
- No custom `direnv` executable path
- No automatic `direnv allow`
- No nested-directory `.envrc` resolution model
- No runtime-only injection via `RunConfigurationExtension`

## Requirements

- IntelliJ IDEA or another JetBrains IDE based on the IntelliJ Platform
- Compatible with builds `241+`
- `direnv` installed and available on `PATH`
- A project that contains a root `.envrc`

## How it works

1. Open a project that contains a root `.envrc`.
2. Right-click the `.envrc` file in the Project View.
3. Click `Load Direnv`.
4. The plugin executes:

   ```bash
   direnv export json
   ```

5. Returned variables are merged into existing run configurations.
6. Saving the root `.envrc` triggers an automatic reload.

If `direnv` blocks the file because it has not been trusted yet, the plugin surfaces that state through a warning notification.

## Build

Use the Gradle wrapper from the project root:

```bash
./gradlew build
./gradlew test
```

Useful tasks:

```bash
./gradlew runIde
./gradlew buildPlugin
```

The packaged plugin zip is generated at:

```text
build/distributions/direnv-pro-clone-0.1.0.zip
```

## Development details

- Kotlin JVM `1.9.25`
- IntelliJ Platform `2024.1.7` (`IC`)
- Java toolchain `17`
- Kotlin Serialization JSON `1.6.3`

## Project layout

```text
src/main/kotlin/com/example/direnvproclone/
  actions/
  listeners/
  model/
  notifications/
  services/
  util/
src/main/resources/META-INF/plugin.xml
src/test/kotlin/com/example/direnvproclone/util/
```

## Testing status

Current automated tests cover utility logic only:

- `DirenvJsonParserTest`
- `EnvMergeUtilTest`

There are no IntelliJ integration tests yet.

## Known limitations

- Environment variables are currently written into existing run configurations instead of being injected only at runtime.
- Manual IDE verification may be more reliable than sandbox verification if `runIde` becomes unstable in the local environment.

## Roadmap

Possible next improvements:

1. Runtime-only environment injection with `RunConfigurationExtension`
2. Integration tests around the project service behavior
3. A settings page for `direnv` path and feature toggles
4. More compatibility testing across newer IDEA versions
5. Support for nested `.envrc` resolution
