# Grafmon

## Purpose

`Grafmon` is an android-app (java) to view the dashboards of self-hosted grafana-instances.

## Usage

1. Open "Settings" (menu in the top-right corner) and add one or more grafana-servers, each with its address (for example `https://grafana.example.com`), a username and a password.
2. The home-screen ("Home" in the menu) lists all configured servers. The icon of a server states whether it is reachable and whether the login works there:
   - green check-mark: reachable and the login works. A tap shows the dashboards of the server. On that page "Copy link" in the menu copies the address of the grafana-instance into the clipboard.
   - yellow warning: reachable, but the login does not work. A tap shows the error-message.
   - red cross: not reachable. A tap shows the error-message.
3. A tap on a dashboard shows it (the grafana-website in kiosk-mode). The app logs in itself and hands the session over to the web-view, so the login-page of grafana is not shown.
4. Optionally choose a default dashboard in the settings. When the app is started, it is shown directly if its server is reachable, the login works and the dashboard exists; otherwise the home-screen is shown.

The app logs in the same way the login-page of grafana does (`POST /login`), so it only works with users which can log in with a username and a password (not with users which only log in via OAuth or LDAP-proxies).

## Structure

The gradle-project is located in `Grafmon` and contains its testcases in its own `src/test`-folder, because that is the layout gradle and the android-gradle-plugin define.

## Build and test

The codeunit is built and tested by the scripts of the CommonProjectStructure, so by the pipeline of the repository (`task bb` in the repository-root) and not by calling gradle directly. All gradle-tasks are run on an android-task-runner because they require the android-sdk.

What the scripts run:

- `Other/Build/Build.py`: `gradlew bundleRelease assembleRelease cyclonedxBom`. The results are stored in `Other/Artifacts/BuildResult_AAB`, `Other/Artifacts/BuildResult_APK` and `Other/Artifacts/BOM`.
- `Other/QualityCheck/Linting.py`: `gradlew lintDebug`. The ruleset is configured in the `lint`-block of `Grafmon/build.gradle`.
- `Other/QualityCheck/RunTestcases.py`: `gradlew createDebugUnitTestCoverageReport`, which runs the jvm-unit-tests and generates their coverage-report.

## Visual-regression-tests

`Grafmon/src/test/java/de/aniondev/grafmon/visualregression/VisualRegressionTests.java` captures screenshots of the pages of the app with [roborazzi](https://github.com/takahirom/roborazzi) (rendered by robolectric, so no emulator is required). The baseline-images are located in `Other/Resources/VisualRegressionBaselines` and belong to the repository.

- `Other/QualityCheck/RunTestcases.py` compares the screenshots with the baselines (`gradlew verifyRoborazziDebug`). If a comparison fails, the actual images and the comparison-images are stored in `Other/Artifacts/VisualRegressionTestFailures`.
- If the appearance of the app was changed intentionally, regenerate the baselines with `task uvrb` in the repository-root (or `Other/QualityCheck/UpdateVisualRegressionBaselines.py`), review the changed images and commit them together with the change.

Like all gradle-tasks, the visual-regression-tests run on the android-task-runner, both locally and in the build-pipeline. Therefore the screenshots are always rendered in the same environment and the baselines are reproducible.

## Open points

- The passwords of the grafana-servers are stored unencrypted in the private storage of the app (which is excluded from backups). Encrypting them with the android-keystore would protect them on a rooted device as well.
- Every check of a server on the home-screen logs in and therefore creates a new session on the grafana-instance. Grafana removes unused sessions after its configured inactivity-lifetime.
- The release-build is signed with the debug-key of the build-machine. A real signing-configuration (keystore) is required before the app is distributed, otherwise an update can not be installed over a previous installation which was signed with another key.

## Further information

- Which requirements have to be fulfilled to run the scripts of this codeunit is documented in [Hints.md](./Other/Reference/ReferenceContent/Hints.md).
- How this codeunit is built is documented in [HowToBuild.md](./Other/Reference/ReferenceContent/HowToBuild.md).
