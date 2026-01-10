package com.example.shake_list.view.screens

import android.app.Activity
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.shake_list.R
import com.example.shake_list.notifications.ReminderScheduler
import com.example.shake_list.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionsScreen(
    viewModel: MainViewModel,
    navController: NavController,
    onRequestNotificationPermission: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val threshold = viewModel.shakeThreshold.value
    val selectedLang = viewModel.appLanguageTag.value // "pl" or "en"

    val notifEnabled = viewModel.notificationsEnabled.value
    val notifHour = viewModel.notificationHour.value
    val notifMinute = viewModel.notificationMinute.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.options_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // --- Shake ---
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.options_shake_sensitivity_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.options_shake_threshold, "%.1f".format(threshold)))
                    Spacer(modifier = Modifier.height(12.dp))

                    Slider(
                        value = threshold,
                        onValueChange = { viewModel.updateShakeThreshold(it) },
                        valueRange = 0f..25f
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.options_shake_hint),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // --- Language ---
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.options_language_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedLang == "pl",
                            onClick = {
                                viewModel.updateAppLanguage("pl")
                                // pewne odświeżenie UI po zmianie locale
                                activity?.recreate()
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.weight(1f)
                        ) { Text(stringResource(R.string.options_language_polish)) }

                        SegmentedButton(
                            selected = selectedLang == "en",
                            onClick = {
                                viewModel.updateAppLanguage("en")
                                activity?.recreate()
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.weight(1f)
                        ) { Text(stringResource(R.string.options_language_english)) }
                    }
                }
            }

            // --- Notifications ---
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.options_notifications_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.options_notifications_daily_desc),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.options_notifications_daily_toggle))
                        Switch(
                            checked = notifEnabled,
                            onCheckedChange = { enabled ->
                                viewModel.setNotificationsEnabled(enabled)

                                if (enabled) {
                                    onRequestNotificationPermission()
                                    // zaplanuj od razu
                                    ReminderScheduler.scheduleDaily(
                                        context = context,
                                        hour = viewModel.notificationHour.value,
                                        minute = viewModel.notificationMinute.value
                                    )
                                } else {
                                    ReminderScheduler.cancel(context)
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(stringResource(R.string.options_notifications_time_label))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(
                                    R.string.options_notifications_time_format,
                                    notifHour,
                                    notifMinute
                                ),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        OutlinedButton(
                            enabled = notifEnabled,
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        viewModel.setNotificationTime(h, m)
                                        // jeśli włączone, przeplanuj na nową godzinę
                                        if (viewModel.notificationsEnabled.value) {
                                            ReminderScheduler.scheduleDaily(context, h, m)
                                        }
                                    },
                                    notifHour,
                                    notifMinute,
                                    true
                                ).show()
                            }
                        ) {
                            Text(stringResource(R.string.options_notifications_pick_time))
                        }
                    }
                }
            }
        }
    }
}
