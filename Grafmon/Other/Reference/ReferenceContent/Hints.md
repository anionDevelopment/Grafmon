# Hints

## Requirements

The following tools are required to build this codeunit:

- `docfx`
- `git`
- `python`
- `reportgenerator`
- `scriptcollection`

All gradle-tasks (build, linting, testcases, bill-of-materials) require the android-sdk and therefore run on an android-task-runner (SCTaskRunnerAndroid). The runner has to be configured using the environment-variables `Runner_Android_URL`, `Runner_Android_Username` and `Runner_Android_Password` (see `.ScriptCollection/ProductInformation.xml`).

The gradle-version is pinned by the gradle-wrapper (`Grafmon/gradle/wrapper/gradle-wrapper.properties`), the java-version by `Grafmon/gradle/gradle-daemon-jvm.properties` (java 21) and the versions of the plugins and dependencies in `Grafmon/build.gradle`. The android-task-runner has to provide the JDK of that java-version (SCTaskRunnerAndroid provides java 17, 21 and 25).

A productive build additionally requires the environment-variables `Android_Signing_Keystore`, `Android_Signing_StorePassword`, `Android_Signing_KeyAlias` and `Android_Signing_KeyPassword` (the upload-key for Google Play, see "Signing" in the [ReadMe.md](../../../ReadMe.md) of the codeunit). They are deliberately not declared in `.ScriptCollection/ProductInformation.xml`, because then every build would require them. The android-task-runner has to run ScriptCollection 4.4.73 or newer for a productive build.

The pictures (see `Other/Resources/PictureGenerationScripts`) are regenerated on every build by `Other/Scripts/PrepareBuildCodeunits.py` of the repository inside a container of the `SCBuilder`-image, so the build requires `docker` but not the python-package `Pillow` on the machine. `Pillow` is only required to run the picture-generation-scripts directly on the machine.

## IDE

The recommended IDE for this codeunit is [Android Studio](https://developer.android.com/studio) (open the folder `Grafmon/Grafmon`).
