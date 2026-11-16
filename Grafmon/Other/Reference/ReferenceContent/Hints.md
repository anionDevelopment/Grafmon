# Hints

## Requirements

The following tools are required to build this codeunit:

- `docfx`
- `git`
- `python`
- `reportgenerator`
- `scriptcollection`

All gradle-tasks (build, linting, testcases, bill-of-materials) require the android-sdk and therefore run on an android-task-runner (SCTaskRunnerAndroid). The runner has to be configured using the environment-variables `Runner_Android_URL`, `Runner_Android_Username` and `Runner_Android_Password` (see `.ScriptCollection/ProductInformation.xml`).

The gradle-version is pinned by the gradle-wrapper (`Grafmon/gradle/wrapper/gradle-wrapper.properties`), the versions of the plugins and dependencies are pinned in `Grafmon/build.gradle`.

Regenerating the pictures (see `Other/Resources/PictureGenerationScripts`) additionally requires the python-package `Pillow`. It is not required to build the codeunit, because the generated pictures are part of the repository.

## IDE

The recommended IDE for this codeunit is [Android Studio](https://developer.android.com/studio) (open the folder `Grafmon/Grafmon`).
