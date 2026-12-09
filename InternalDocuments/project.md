# MobTime project

MobTime is a desktop mob-programming timer written in JavaFX. It rotates through named users and nags when a turn ends. See `README.md` for user-facing features.

## Stack
- Java 25, JavaFX 25 (base, controls, graphics, fxml, media), Ikonli icons.
- Gradle wrapper. Releases are packaged by jDeploy (`package.json`, `icon.png`), which also makes installed copies update themselves. The `org.beryx.jlink` plugin can still build local jpackage installers.
- Module `com.greatwebguy.application`; main class `com.greatwebguy.application.MobTime`.
- Source lives in `src/main/java/com/greatwebguy`, FXML and other resources in `src/main/resources/com/greatwebguy`, and installer packaging files in `src/main/deploy/package`.

## Common commands
- Run locally: `./gradlew run`
- Build, test and format the code: `./build_and_test.sh` (locally it runs Spotless apply first; on CI it only checks)
- Build an installer: `mise run jpackage -- -PinstallerType=pkg` (macOS), `msi` (Windows), `deb` (Linux)

## CI and releases
- Pull requests into `master` run the BuildAndTest workflow (`.github/workflows/build-and-test.yaml`) on Windows, macOS, and Linux.
- Releases come only from pushed `v*` tags (`release-mobtime.yaml`), which run the jDeploy GitHub Action. Merging to `master` never publishes.
- Never delete the `jdeploy` tag: installed copies read it to find updates.
- The tag sets the version. Don't hand-edit version numbers; update `release.md` notes before tagging.
- Dependabot groups updates weekly. JavaFX stays on the Java 25 compatible line.
