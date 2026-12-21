package com.parkrunner.app

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.parkrunner.app.data.ParkRunnerViewModel
import com.parkrunner.app.location.LocationTracker
import com.parkrunner.app.navigation.ParkRunnerApp
import com.parkrunner.app.ui.theme.ParkRunnerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ParkRunnerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val locationTracker = remember { LocationTracker(this) }

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { grants ->
                val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                viewModel.setLocationPermission(granted)
                if (granted) {
                    locationTracker.startUpdates { reading ->
                        viewModel.updateLocation(reading.latitude, reading.longitude, reading.isLiveGps)
                    }
                }
            }

            DisposableEffect(Unit) {
                if (locationTracker.hasLocationPermission()) {
                    viewModel.setLocationPermission(true)
                    locationTracker.startUpdates { reading ->
                        viewModel.updateLocation(reading.latitude, reading.longitude, reading.isLiveGps)
                    }
                }
                onDispose {
                    locationTracker.stopUpdates()
                }
            }

            ParkRunnerTheme {
                ParkRunnerApp(
                    viewModel = viewModel,
                    onRequestLocationPermission = {
                        if (locationTracker.hasLocationPermission()) {
                            locationTracker.startUpdates { reading ->
                                viewModel.updateLocation(reading.latitude, reading.longitude, reading.isLiveGps)
                            }
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                )
            }
        }
    }
}
