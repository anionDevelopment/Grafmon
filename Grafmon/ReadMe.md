# Grafmon

## Purpose

`Grafmon` is an android-app (java) to view the dashboards of a self-hosted grafana-instance.

## Usage

1. Create a service-account with the role "Viewer" in grafana and create a token for it.
2. Open the settings of the app (menu in the top-right corner) and enter the address of the grafana-instance (for example `https://grafana.example.com`) and the token.
3. The app lists all dashboards the token can access. Tap on a dashboard to open it.
4. The dashboard is shown by the grafana-website in kiosk-mode. When opening the first dashboard, log in on the website; the session is kept.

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

- The release-build is signed with the debug-key of the build-machine. A real signing-configuration (keystore) is required before the app is distributed, otherwise an update can not be installed over a previous installation which was signed with another key.

## Further information

- Which requirements have to be fulfilled to run the scripts of this codeunit is documented in [Hints.md](./Other/Reference/ReferenceContent/Hints.md).
- How this codeunit is built is documented in [HowToBuild.md](./Other/Reference/ReferenceContent/HowToBuild.md).
