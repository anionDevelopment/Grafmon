# Grafmon

Grafmon is an android-app to view grafana-dashboards.

## Codeunits

| Codeunit                       | Description             |
| ------------------------------ | ----------------------- |
| [Grafmon](./Grafmon/ReadMe.md) | The android-app (java). |

## Build

The repository implements the CommonProjectStructure using ScriptCollection. Build all codeunits with `task bb` (or `scbuildcodeunits`).

The android-app is built on an android-task-runner, which has to be configured using the environment-variables `Runner_Android_URL`, `Runner_Android_Username` and `Runner_Android_Password`.

## License

See `License.txt`.
