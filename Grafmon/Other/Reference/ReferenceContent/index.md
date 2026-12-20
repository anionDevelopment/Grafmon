# Grafmon-reference

`Grafmon` is an android-app to view the dashboards of self-hosted grafana-instances.

- The user configures one or more grafana-instances, each with a username and a password.
- The app logs in the same way the login-page of grafana does (`POST /login`) and uses the resulting session-cookies for the search-api of grafana (`/api/search?type=dash-db`).
- A dashboard is shown by opening the grafana-website in kiosk-mode in a web-view. The session-cookies are handed over to the web-view before, so the login-page of grafana is not shown.
- The home-screen, which is shown when the app is started, shows the default dashboard if one is set.
- The language of the app is chosen in the settings (`AppCulture`); the available languages and their texts are described in the readme of the codeunit.

Structure of the source-code:

- `de.aniondev.grafmon.grafana`: the access to a grafana-instance (`GrafanaClient`, `GrafanaSession`, `GrafanaUrls`).
- `de.aniondev.grafmon.servers`: the configured grafana-instances, their check (`ServerStatusChecker`) and the default dashboard (`DefaultDashboardResolver`).
- `de.aniondev.grafmon`: the pages of the app (`HomeActivity`, `ServersActivity`, `DashboardsActivity`, `DashboardActivity`, `SettingsActivity`, `ServerEditActivity`), the web-view which shows a dashboard (`DashboardWebView`) and the navigation between them (`Navigation`).

The classes which do not depend on the android-framework are testable with jvm-unit-tests; the pages are tested with robolectric against a simulated grafana-instance (`FakeGrafanaServer` in the testcases).
