# MobTime project

MobTime is a desktop mob-programming timer written in JavaFX. It rotates through named users and nags when a turn ends. See `README.md` for user-facing features.

## Stack
- Java 25, JavaFX 25 (base, controls, graphics, fxml, media), Ikonli icons.
- Gradle wrapper with the `org.beryx.jlink` plugin for native installers.
- Module `com.greatwebguy.application`; main class `com.greatwebguy.application.MobTime`.
- Source lives in `src/main/java/com/greatwebguy`, FXML and other resources in `src/main/resources/com/greatwebguy`, and installer packaging files in `src/main/deploy/package`.

## Common commands
- Run locally: `./gradlew run`
- Format the code and commit it as a refactoring: `mise run tidy`
- Build an installer: `mise run jpackage -- -PinstallerType=pkg` (macOS), `msi` (Windows), `deb` (Linux)

## CI and releases
- Pull requests into `master` run the BuildAndTest workflow (`.github/workflows/build-and-test.yaml`) on Windows, macOS, and Linux.
- Releases come only from pushed `v*` tags (`release-mobtime.yaml`). Merging to `master` never publishes.
- The tag sets the version. Don't hand-edit version numbers; update `release.md` notes before tagging.
- Dependabot groups updates weekly. JavaFX stays on the Java 25 compatible line.
