package se.danielkvist.mapboxsatellitejittersample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.mapbox.common.MapboxOptions
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.style.standard.MapboxStandardSatelliteStyle
import com.mapbox.maps.plugin.locationcomponent.LocationConsumer
import com.mapbox.maps.plugin.locationcomponent.LocationProvider
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.viewport.data.DefaultViewportTransitionOptions
import com.mapbox.maps.plugin.viewport.data.FollowPuckViewportStateOptions
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        MapboxOptions.accessToken = "YOUR MAPBOX TOKEN HERE"

        setContent {
            MaterialTheme {
                val viewportState = rememberMapViewportState()
                val locationProvider = remember {
                    object : LocationProvider {
                        private val consumers = mutableSetOf<LocationConsumer>()

                        override fun registerLocationConsumer(locationConsumer: LocationConsumer) {
                            consumers.add(locationConsumer)
                        }

                        override fun unRegisterLocationConsumer(locationConsumer: LocationConsumer) {
                            consumers.remove(locationConsumer)
                        }

                        fun emit(point: Point) {
                            consumers.forEach { it.onLocationUpdated(point) }
                        }
                    }
                }
                val start = remember { Point.fromLngLat(18.0686, 59.3293) }
                val end = remember { Point.fromLngLat(18.0750, 59.3350) }

                LaunchedEffect(Unit) {
                    val steps = 100
                    repeat(steps) { i ->
                        val fraction = i.toDouble() / steps
                        val lon = start.longitude() + (end.longitude() - start.longitude()) * fraction
                        val lat = start.latitude() + (end.latitude() - start.latitude()) * fraction
                        locationProvider.emit(Point.fromLngLat(lon, lat))
                        delay(300)
                    }
                }

                MapboxMap(
                    modifier = Modifier.fillMaxSize(),
                    mapViewportState = viewportState,
                    style = { MapboxStandardSatelliteStyle() }
                ) {
                    MapEffect(Unit) { mapView ->
                        mapView.location.updateSettings {
                            enabled = true
                            locationPuck = createDefault2DPuck()
                        }
                        mapView.location.setLocationProvider(locationProvider)
                        locationProvider.emit(start)
                        viewportState.transitionToFollowPuckState(
                            FollowPuckViewportStateOptions.Builder().zoom(15.0).build(),
                            DefaultViewportTransitionOptions.Builder().maxDurationMs(0).build()
                        )
                    }
                }
            }
        }
    }
}
