This minimal reproducible example demonstrates satellite imagery jitter occurring when following the location puck with `FollowPuckViewportState` in a map using the `MapboxStandardSatelliteStyle`.

### Running

Provide a public access token to `MapboxOptions.accessToken` in `MainActivity.kt` and a private downloads token by either setting environment variable `MAPBOX_DOWNLOADS_TOKEN` or hardcoding it in `settings.gradle.kts` in the project root, and then run the app.
