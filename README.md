# MobTime
Mob timer written in JavaFX

[![BuildAndTest](https://github.com/GreatWebGuy/MobTime/actions/workflows/build-and-test.yaml/badge.svg?branch=master)](https://github.com/GreatWebGuy/MobTime/actions/workflows/build-and-test.yaml?query=branch%3Amaster)

For Timing Mob Sessions

## Run
- Download the MacOSX, Windows, or Linux (Ubuntu/Debian) installer, install and run
- Default time is 7 minutes
- Click center of screen to start timer

### Installing on macOS

The macOS installers are not yet signed or notarized. Until signing and
notarization are set up, macOS may block the downloaded `.pkg` from opening.

Download the installer from the [official MobTime releases](https://github.com/GreatWebGuy/MobTime/releases).
Choose `aarch64` for Apple Silicon or `x86-64` for an Intel Mac. Before installing,
open Terminal and remove quarantine from the downloaded **`.pkg` installer**,
then open it:

```sh
xattr -d com.apple.quarantine "$HOME/Downloads/mobtime-macos-aarch64-1.7.9.pkg"
open "$HOME/Downloads/mobtime-macos-aarch64-1.7.9.pkg"
```

Replace the example filename in both commands with the exact filename you
downloaded, including its version and architecture. You can run these commands
even when Finder will not open the installer. Complete the installation after
the package opens.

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
when a `v*` tag is pushed, or when it is started manually from the Actions tab
with a version entered.

1. Make sure everything intended for the release is merged into `master` and
   the platform builds are green.
2. Choose the next semantic version and write the release notes in
   `release.md` (below). Nothing else needs editing: the tag drives the
   installer version in `build.gradle` and the in-app version label at build
   time.
3. Merge the release-notes update into `master`. To smoke-test the installers
   first, download them from any branch build of the BuildAndTest workflow.
4. Tag the release and push the tag to start the release:

   ```sh
   git tag v1.8.0
   git push origin v1.8.0
   ```

   Or run the MobTime Release workflow manually from the Actions tab and
   enter the version (e.g. `1.8.0`, a leading `v` is accepted); it creates
   the tag for you. The version must be a semantic version, otherwise the
   workflow fails immediately.

Update this file before tagging:

| File | Release data |
| --- | --- |
| [release.md](release.md) | Replace the previous release notes with a summary of the changes being released. Keep the heading as `## MobTime {{VERSION}}` — the workflow fills in the version from the tag. |

The installer version (`jlink.jpackage.appVersion` in `build.gradle`) and the
version label in the app (`application.fxml`) are set from the tag
automatically: the workflow passes the tag version to Gradle
(`-PmobtimeVersion`), and the build stamps it into the installer metadata and
the UI. For local builds the version falls back to the default in
`build.gradle` (or `MOBTIME_VERSION` if set).

The workflow creates a **draft** GitHub release using `release.md`. Each
platform job then runs the test suite (`./gradlew build`) and, only if the
tests pass, builds and uploads its installer (Linux DEB, Windows MSI, Intel Mac
PKG, Apple Silicon Mac PKG) to the draft. A final job publishes the release
only when all four platform jobs succeed. Monitor the MobTime Release run in
GitHub Actions and verify that all four installers appear on the release.

If any test or build fails, the release stays a draft and is never public.
Fix the problem and rerun the failed jobs (the publish job runs once they all
pass), or delete the draft. Running the workflow again with the same version
updates the existing release rather than creating a new version. The MobTime
Build workflow also runs the tests on every pull request.
