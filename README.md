# MobTime
Mob timer written in JavaFX

![MobTime Build](https://github.com/GreatWebGuy/MobTime/workflows/MobTime%20Build/badge.svg)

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

## Build

### CI

- Create a feature or maintenance branch from master or the current release branch.
- Push changes to GitHub; Actions builds Windows, macOS, and Linux installers.
- Open a PR into the release branch to consolidate changes for the next release.
- Follow the release checklist below before merging the release branch into master.

Dependabot groups Gradle dependencies and build tools into one version-update PR,
and GitHub Actions into another. Security updates are grouped separately for each
ecosystem. JavaFX stays on the Java 21 compatible release line. Review the combined
changes and wait for all platform builds to pass before merging.
Branch builds verify dependency graph generation; builds on master submit that
graph to GitHub so Dependabot can alert on vulnerable Gradle dependencies.

### Local
#### Requirements
- OpenJDK 21 (latest security patch; CI downloads the latest Temurin 21)

#### Windows
- enable .net framework 3.5.1 on Windows 10
- Install WIX build tools

### Build and run locally
```./gradlew run```

### Package generation
> MacOSX
> ```./gradlew jpackage -PinstallerType=pkg```

> Windows
> ```gradlew.bat jpackage -PinstallerType=msi```

> Linux (Ubuntu)
> ```./gradlew jpackage -PinstallerType=deb```

## Releasing

Use a release branch to collect all changes intended for a release. **Every push
to `master`, including a merged PR, automatically runs the MobTime Release
workflow and publishes or updates a GitHub release.** Keep work on feature,
maintenance, or release branches until it is ready to publish.

1. Create a release branch from an up-to-date `master`, for example `release/1.7.9`.
2. Consolidate all feature, fix, and Dependabot branches intended for this release
   into that release branch. Resolve conflicts and review the combined changes.
3. Choose the next semantic version and update all release data listed below.
   Versions must agree; the workflow does not increment them automatically.
4. Push the release branch and wait for all four CI checks to pass: `build_linux`,
   `build_windows`, `build_mac_amd64`, and `build_mac_arm64`. Download the workflow
   artifacts and smoke-test the installers on the target platforms.
5. Open a PR from the release branch into `master`. Once reviewed and all required
   checks pass, merge it to start the release automatically.

Update these files on the release branch before merging:

| File | Release data |
| --- | --- |
| [build.gradle](build.gradle) | Set `jlink.jpackage.appVersion` to the new version, such as `1.7.9`. This sets the application bundle and installer version. Update dependency versions here as needed. |
| [.github/workflows/release-mobtime.yaml](.github/workflows/release-mobtime.yaml) | Set `version_semver` in the Version step to the same version without a `v` prefix. The workflow uses it for the release name, tag, and installer upload paths. |
| [application.fxml](src/main/resources/com/greatwebguy/application/application.fxml) | Update the visible version label, such as `v1.7.9`. |
| [release.md](release.md) | Replace the previous release notes with the new version heading and a summary of the changes being released. |

After the merge, the workflow creates the `v<version>` tag and public GitHub
release using `release.md`, then builds and uploads the Linux DEB, Windows MSI,
Intel Mac PKG, and Apple Silicon Mac PKG. No manual tag creation, release creation,
or installer upload is needed. Monitor the MobTime Release run in GitHub Actions
and verify that all four installers appear on the release.

The release becomes public before the installers finish building, so assets
appear as each platform completes. If a job fails, rerun the failed job and verify
its upload. Running the workflow again with the same version updates the existing
release rather than creating a new version.
