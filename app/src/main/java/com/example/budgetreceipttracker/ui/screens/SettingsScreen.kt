package com.example.budgetreceipttracker.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.budgetreceipttracker.viewmodel.BudgetViewModel

@Composable
fun SettingsScreen(viewModel: BudgetViewModel) {

    val context = LocalContext.current

    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE)
                as SensorManager
    }

    val hasAccelerometer = remember {
        sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        ) != null
    }

    val hasLightSensor = remember {
        sensorManager.getDefaultSensor(
            Sensor.TYPE_LIGHT
        ) != null
    }

    val themeMode by
    viewModel.themeMode.collectAsStateWithLifecycle()

    val shakeEnabled by
    viewModel.shakeEnabled.collectAsStateWithLifecycle()

    val autoLightEnabled by
    viewModel.autoLightEnabled.collectAsStateWithLifecycle()

    val lightLevel by
    viewModel.lightLevel.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            "Appearance",
            style = MaterialTheme.typography.titleLarge
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                listOf(
                    "SYSTEM" to "System default",
                    "LIGHT" to "Light theme",
                    "DARK" to "Dark theme"
                ).forEach { (mode, label) ->

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = themeMode == mode,
                            enabled = !autoLightEnabled ||
                                    !hasLightSensor,
                            onClick = {
                                viewModel.setThemeMode(mode)
                            }
                        )

                        Text(label)
                    }
                }
            }
        }

        Text(
            "Sensor Features",
            style = MaterialTheme.typography.titleLarge
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Shake to Add Transaction",
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "Shake your device on the Dashboard " +
                                    "to quickly add a transaction.",
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }

                    Switch(
                        checked = shakeEnabled && hasAccelerometer,
                        enabled = hasAccelerometer,
                        onCheckedChange = {
                            viewModel.setShakeEnabled(it)
                        }
                    )
                }

                Text(
                    if (hasAccelerometer)
                        "Accelerometer available"
                    else
                        "Accelerometer unavailable",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Automatic Light Theme",
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "Adjust the application theme based " +
                                    "on surrounding brightness.",
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }

                    Switch(
                        checked = autoLightEnabled && hasLightSensor,
                        enabled = hasLightSensor,
                        onCheckedChange = {
                            viewModel.setAutoLightEnabled(it)
                        }
                    )
                }

                Text(
                    if (hasLightSensor)
                        "Light sensor available"
                    else
                        "Light sensor unavailable",
                    style = MaterialTheme.typography.bodySmall
                )

                if (autoLightEnabled && hasLightSensor) {
                    Text(
                        "Current brightness: " +
                                (lightLevel?.let {
                                    "${it.toInt()} lux"
                                } ?: "Waiting for sensor...")
                    )
                }
            }
        }

        HorizontalDivider()

        Text(
            "About",
            style = MaterialTheme.typography.titleLarge
        )

        Text("Budget & Receipt Tracker")
        Text("Version 1.0")

        Text(
            "Your transactions and receipts are stored locally " +
                    "on your device.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}