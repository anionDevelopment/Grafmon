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

## Open points

- The release-build is signed with the debug-key of the build-machine. A real signing-configuration (keystore) is required before the app is distributed, otherwise an update can not be installed over a previous installation which was signed with another key.

## Further information

- Which requirements have to be fulfilled to run the scripts of this codeunit is documented in [Hints.md](./Other/Reference/ReferenceContent/Hints.md).
- How this codeunit is built is documented in [HowToBuild.md](./Other/Reference/ReferenceContent/HowToBuild.md).
