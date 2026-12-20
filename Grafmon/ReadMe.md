# Grafmon

## Purpose

`Grafmon` is an android-app (java) to view the dashboards of self-hosted grafana-instances.

## Usage

1. Open "Settings" (gear-icon in the menu in the top-right corner) and add one or more grafana-servers, each with an optional label, its address (for example `https://grafana.example.com`), a username and a password. The label is the name of the server in the app: it is shown instead of the address in the lists of the servers and in the title of the page which shows the dashboards of the server. If the label is left empty, the domain of the address (for example `grafana.example.com`) is used as label when the server is saved.
2. The home-screen (house-icon in the menu) is shown when the app is started. It shows the default dashboard if its server is reachable, the login works and the dashboard exists. Otherwise it shows a message, for example "No default dashboard set.".
3. The server-list (list-icon in the menu, available on every page) lists all configured servers. The icon of a server states whether it is reachable and whether the login works there:
   - green check-mark: reachable and the login works. A tap shows the dashboards of the server. On that page the copy-icon ("Copy link") in the menu copies the address of the grafana-instance into the clipboard.
   - yellow warning: reachable, but the login does not work. A tap shows the error-message.
   - red cross: not reachable. A tap shows the error-message.
4. A tap on a dashboard shows it. Dashboards are shown as the grafana-website in kiosk-mode. The app logs in itself and hands the session over to the web-view, so the login-page of grafana is not shown. The default dashboard is chosen in the settings.
5. The language of the app is chosen in the settings ("Language"). "System default" follows the language of the operating-system.
6. The settings also show the version of the app.

The passwords are stored encrypted with a key of the android-keystore (AES-GCM), in the private storage of the app which is excluded from backups.

If the URL of a server starts with `http://`, a warning is shown after saving it, because the password and the content of the dashboards are then transmitted unencrypted.

The app logs in the same way the login-page of grafana does (`POST /login`), so it only works with users which can log in with a username and a password (not with users which only log in via OAuth or LDAP-proxies).

## User interface

The ui uses Material 3 of the library [Material Components for Android](https://github.com/material-components/material-components-android) (theme `Theme.Grafmon` in `Grafmon/src/main/res/values/themes.xml`), so the pages are `AppCompatActivity`s and dialogs are created with `MaterialAlertDialogBuilder`. The icons in the menu (`Grafmon/src/main/res/drawable/ic_home.xml`, `ic_settings.xml` and `ic_content_copy.xml`) are taken unchanged from [Material Symbols](https://github.com/google/material-design-icons) (Apache License 2.0); the commit they are taken from is noted in each file.

## Translations

The English texts are maintained in `Grafmon/src/main/res/values/strings.xml`. Which languages the app is available in is defined by the call of `organize_translations` in `Other/CommonTasks.py`; English is the fallback and always has to be contained, and a language with a region (for example `zh-CN`) requires its language (`zh`).

Every build (`task bb`):

- writes the English texts into `Other/Resources/Translations/messages.xlf` and synchronizes the `messages.<language>.xlf`-files with it,
- generates the localized resources (`Grafmon/src/main/res/values-<qualifier>`) and `values/available_cultures.xml`, which are never edited by hand.

A text which is not translated yet falls back to the language (for a language with a region) and then to English. `task t` translates the missing texts with the translation-service; a translation which is maintained by hand needs the state `translated` in its xlf-file. A text which is not to be translated (for example the name of the app) is marked with `translatable="false"`.

## Structure

The gradle-project is located in `Grafmon` and contains its testcases in its own `src/test`-folder, because that is the layout gradle and the android-gradle-plugin define.

## Build and test

The codeunit is built and tested by the scripts of the CommonProjectStructure, so by the pipeline of the repository (`task bb` in the repository-root) and not by calling gradle directly. All gradle-tasks are run on an android-task-runner because they require the android-sdk.

What the scripts run:

- `Other/Build/Build.py`: `gradlew bundleRelease assembleRelease cyclonedxBom`. The results are stored in `Other/Artifacts/BuildResult_AAB`, `Other/Artifacts/BuildResult_APK` and `Other/Artifacts/BOM`.
- `Other/QualityCheck/Linting.py`: `gradlew lintDebug`. The ruleset is configured in the `lint`-block of `Grafmon/build.gradle`.
- `Other/QualityCheck/RunTestcases.py`: `gradlew createDebugUnitTestCoverageReport`, which runs the jvm-unit-tests and generates their coverage-report.

## Pictures

The pictures are not drawn by hand: every one of them is generated by a script in `Other/Resources/PictureGenerationScripts`, and `task up` in the repository-root (or `Other/Resources/PictureGenerationScripts/GenerateAllPictures.py`) regenerates all of them. The generated PNGs belong to the repository, so change the script and regenerate them instead of editing the PNGs. The logo itself is defined once in `LogoToolkit.py`. On every build `Other/Scripts/PrepareBuildCodeunits.py` of the repository regenerates them inside a container of the `SCBuilder`-image (it calls itself with `--generatelogo` there), because the bytes of a picture depend on the version of the imaging-library and therefore differ between machines; a picture generated directly on a machine is replaced by the next build.

- `GenerateLauncherIcon.py`: the layers of the launcher-icon (`Grafmon/src/main/res/mipmap-<density>/ic_launcher_*.png`). `Grafmon/src/main/res/mipmap-anydpi/ic_launcher.xml` combines them to an adaptive icon with a transparent background.
- `GeneratePlayStoreGraphics.py`: the app-icon (512x512) and the feature-graphic (1024x500) for Google Play in `Other/Resources/PlayStore`.

## Signing

- A productive build (`scbuildcodeunits --targetenvironment Productive`, which is also what a release does) signs the release-build with the upload-key for Google Play, so `Other/Artifacts/BuildResult_AAB` can be uploaded there. The upload-key is taken from the environment-variables `Android_Signing_Keystore` (base64-encoding of the keystore-file), `Android_Signing_StorePassword`, `Android_Signing_KeyAlias` and `Android_Signing_KeyPassword`; the productive build fails if one of them is missing. ScriptCollection gives them to gradle on the android-task-runner without transferring them as part of the repository (see the remote-build-article in the reference of ScriptCollection), and `Grafmon/build.gradle` uses them in its `signingConfigs`.
- Every other build (for example `task bb` on a developer-machine) is signed with the debug-key of the android-task-runner. Its apk (`Other/Artifacts/BuildResult_APK`) can be installed for testing, but its app-bundle is not accepted by Google Play.

## Google Play

At the end of the build `Other/OnBuildingFinished.py` collects everything which is required for the store-listing in Google Play in the artifact `Other/Artifacts/PlayStore`:

- `AppIcon.png` and `FeatureGraphic.png` (see "Pictures").
- `playstore-screenshot-*.png`: the screenshots (1080x1920). They are visual-regression-tests (`Grafmon/src/test/java/de/aniondev/grafmon/visualregression/PlayStoreScreenshots.java`), so they are verified in every build and are regenerated together with all other baselines.
- `PrivacyPolicy.txt`: the privacy policy, whose source is `Other/Resources/PrivacyPolicy/PrivacyPolicy.txt`. Google Play requires it as a publicly reachable url.

## F-Droid

F-Droid builds the app itself out of the tagged commit of a release and reads its store-listing from the fastlane-metadata in `fastlane/metadata/android/en-US` in the repository-root. This folder is located outside of the codeunit, because F-Droid only reads it from there (and not from the folder of the gradle-project).

- `title.txt`, `short_description.txt` (at most 80 characters) and `full_description.txt`: maintained by hand.
- `images`: synchronized by `Other/OnBuildingFinished.py` in every build out of the same graphics and screenshots which are used for Google Play (see "Google Play"), so it must not be changed by hand. The result belongs to the repository, because F-Droid reads it from the tagged commit.

The apk which F-Droid builds must not contain the encrypted dependency-metadata of the android-gradle-plugin, therefore `Grafmon/build.gradle` disables it in its `dependenciesInfo`-block.

The build is reproducible, so F-Droid can verify that its own build of a release is identical to the apk of `Other/Artifacts/BuildResult_APK` and publish the apk signed by the developer: the apk is the one `gradlew assembleRelease` builds (which is also what F-Droid builds), and the gradle-version, the java-version and the versions of the plugins and dependencies are pinned by the repository (see "Java-version"). The recipe of F-Droid has to use the same java-version.

## Java-version

The app is built with java 21. ScriptCollection requires every android-app to state its java-version (17, 21 or 25) and has no default for it; it is stated in `Grafmon/gradle/gradle-daemon-jvm.properties` (`toolchainVersion=21`). Gradle itself reads this file as well, and ScriptCollection runs every gradle-task on the android-task-runner with `JAVA_HOME` set to the JDK of that version. The sourcecode is compiled for java 21 too (`compileOptions` in `Grafmon/build.gradle`).

## Visual-regression-tests

`Grafmon/src/test/java/de/aniondev/grafmon/visualregression/VisualRegressionTests.java` captures screenshots of the pages of the app with [roborazzi](https://github.com/takahirom/roborazzi) (rendered by robolectric, so no emulator is required). The baseline-images are located in `Other/Resources/VisualRegressionBaselines` and belong to the repository.

- `Other/QualityCheck/RunTestcases.py` compares the screenshots with the baselines (`gradlew verifyRoborazziDebug`). If a comparison fails, the actual images and the comparison-images are stored in `Other/Artifacts/VisualRegressionTestFailures`.
- The version of the app on the settings-page is always the version of the codeunit, so it changes with every new version. Therefore its area is not compared (`IgnoredAreas` and `IgnoredAreasImageComparator` in the same folder): in the baselines it is filled with magenta, which marks an area that is not compared.
- If the appearance of the app was changed intentionally, regenerate the baselines with `task uvrb` in the repository-root (or `Other/QualityCheck/UpdateVisualRegressionBaselines.py`), review the changed images and commit them together with the change.

Like all gradle-tasks, the visual-regression-tests run on the android-task-runner, both locally and in the build-pipeline. Therefore the screenshots are always rendered in the same environment and the baselines are reproducible.

## Open points

- Every check of a server on the server-list logs in and therefore creates a new session on the grafana-instance. Grafana removes unused sessions after its configured inactivity-lifetime.

## Further information

- Which requirements have to be fulfilled to run the scripts of this codeunit is documented in [Hints.md](./Other/Reference/ReferenceContent/Hints.md).
- How this codeunit is built is documented in [HowToBuild.md](./Other/Reference/ReferenceContent/HowToBuild.md).
