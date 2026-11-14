# Grafmon-reference

`Grafmon` is an android-app to view the dashboards of a self-hosted grafana-instance.

- The list of the dashboards is loaded from the search-api of grafana (`/api/search?type=dash-db`) using an api-token (for example the token of a service-account with the role "Viewer").
- A dashboard is shown by opening the grafana-website in kiosk-mode in a web-view. The web-view keeps the session-cookie of grafana, so the user has to log in on the website once.

The functions which do not depend on the android-framework are located in `de.aniondev.grafmon.grafana` and `de.aniondev.grafmon.settings.ServerSettings`, so that they are testable with jvm-unit-tests. The activities (`MainActivity`, `SettingsActivity`, `DashboardActivity`) only contain the user-interface.
