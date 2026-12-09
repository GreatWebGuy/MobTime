# MobTime

![MobTime icon](icon.png)

Mob timer written in JavaFX

[![BuildAndTest](https://github.com/GreatWebGuy/MobTime/actions/workflows/build-and-test.yaml/badge.svg?branch=master)](https://github.com/GreatWebGuy/MobTime/actions/workflows/build-and-test.yaml?query=branch%3Amaster)

For Timing Mob Sessions

## Run
- Download the installer for macOS, Windows, or Linux from the [official MobTime releases](https://github.com/GreatWebGuy/MobTime/releases), install and run
- MobTime updates itself: each time it starts, it installs the latest release
- Default time is 7 minutes
- Click center of screen to start timer

### Toolbar
 * Pause to pause current user
 * Skip to skip to the next user
 * Stop to stop rotate nag alarm or current users turn
 * Settings - Add/Remove users for named rotation and Skip/Reorders users 
 
### Secret Menu
 * If a user is called `break` it will function as a break
 * If you add an environment variable such as `export MOBTIME_SCRIPT=/Users/jason-crow/{name}.py` it will run that file if it exists for current person

![Info Graphic Mobtime](docs/images/mobtime-info-graphic.png "Info Graphic Mobtime")


[http://greatwebguy.github.io/MobTime/](http://greatwebguy.github.io/MobTime/)

## Control from a terminal
MobTime can be controlled from a terminal while it is running.
Run the installed `MobTime` program with a command, for example `MobTime add-person Ann`, `MobTime start-timer` or `MobTime status`.
`MobTime help` lists every command, and `MobTime start-mobtime` starts MobTime if it isn't running.
Any other command says "MobTime is not running" when it isn't.
MobTime listens on 127.0.0.1 only, and the CLI finds it through the file `~/.mobtime-control`.
An MCP server for AI agents, with the same commands, is planned.
See `InternalDocuments/microfeatures/mcp-and-cli.md` for details.

## Build

### CI

- Create a feature or maintenance branch from master.
- Push changes to GitHub; Actions builds Windows, macOS, and Linux installers.
- Open a PR into master and merge when the platform builds pass. Merging to
  master never publishes a release.
- Releases are published by pushing a version tag; see the release checklist
  below.

Dependabot checks weekly. It groups Gradle dependencies and build tools into one version-update PR,
and GitHub Actions into another. Security updates are grouped separately for each
ecosystem. JavaFX stays on the Java 25 compatible release line. Review the combined
changes and wait for all platform builds to pass before merging.
Branch builds verify dependency graph generation; builds on master submit that
graph to GitHub so Dependabot can alert on vulnerable Gradle dependencies.

### Local
#### Requirements
- OpenJDK 25 (CI uses the Temurin version pinned in `.java-version`)

#### Windows
- enable .net framework 3.5.1 on Windows 10
- Install WIX build tools

### Build and run locally
```./gradlew run```

### Package generation
> MacOSX
> ```mise run jpackage -- -PinstallerType=pkg```

> Windows
> ```mise run jpackage -- -PinstallerType=msi```

> Linux (Ubuntu)
> ```mise run jpackage -- -PinstallerType=deb```

## Releasing

Releases are published from version tags, not from merges. **Merging to
`master` never publishes a release.** The MobTime Release workflow runs only
when a `v*` tag is pushed.

1. Make sure everything intended for the release is merged into `master` and
   the platform builds are green.
1. Choose the next semantic version and write the release notes in
   `release.md` (below). Nothing else needs editing: the tag drives the
   version of the installers and the in-app version label.
1. Merge the release-notes update into `master`.
1. Tag the release and push the tag to start the release:

   ```sh
   git tag v1.8.0
   git push origin v1.8.0
   ```

   The tag must be a semantic version with a leading `v`, otherwise the
   workflow fails immediately.

Update this file before tagging:

| File | Release data |
| --- | --- |
| [release.md](release.md) | Replace the previous release notes with a summary of the changes being released. Keep the heading as `## MobTime {{VERSION}}` — the workflow fills in the version from the tag. |

The workflow creates the GitHub release from `release.md`, runs the tests
(`./gradlew build`), and then uses [jDeploy](https://www.jdeploy.com/) to
build the installers for every platform and upload them to the release.
jDeploy reads its settings from `package.json` and the icon from `icon.png`.

Installed copies of MobTime check for a new release each time they start and
update themselves. jDeploy keeps the information they read on a release tagged
`jdeploy`. **Never delete the `jdeploy` tag or its release**, or installed
copies stop finding updates.

The in-app version label (`application.fxml`) is set from the tag: the
workflow passes the tag version to Gradle (`-PmobtimeVersion`). For local
builds the version falls back to the default in `build.gradle` (or
`MOBTIME_VERSION` if set).
