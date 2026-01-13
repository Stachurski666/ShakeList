package com.example.shake_list

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.shake_list.notifications.ReminderScheduler
import com.example.shake_list.preferences.ShakePreferences
import com.example.shake_list.shake.ShakeDetector
import com.example.shake_list.util.LocaleHelper
import com.example.shake_list.view.screens.CategoryScreen
import com.example.shake_list.view.screens.CategorySelectionScreen
import com.example.shake_list.view.screens.HomeScreen
import com.example.shake_list.view.screens.OptionsScreen
import com.example.shake_list.view.screens.ShuffleTaskScreen
import com.example.shake_list.view.screens.TaskScreen
import com.example.shake_list.viewmodel.MainViewModel

//Aktywność aplikacji - ustawia język (z LocaleHelper), nawigację Compose,  shake i powiadomienia
class MainActivity : AppCompatActivity() {

    // akcelerometr do wykrywania potrząśnięcia
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    //ViewModel z logiką aplikacji
    private lateinit var viewModel: MainViewModel

    // Detektor shake
    private var shakeDetector: ShakeDetector? = null

    // Prośba o zgodę na powiadomienia
    private val notifPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    // Podmiana Contextu, aby teksty były ładowane w wybranym języku.
    override fun attachBaseContext(newBase: Context) {
        val prefs = ShakePreferences(newBase)
        val wrapped = LocaleHelper.wrapContext(newBase, prefs.getAppLanguageTag())
        super.attachBaseContext(wrapped)
    }

    // Wywoływane po włączeniu powiadomień - prosi o uprawnienie na Android
    fun requestNotificationsPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ukrywamy systemowy ActionBar, bo UI ma własne topbary w Compose.
        supportActionBar?.hide()

        // Czyścimy (LocaleHelper, żeby uniknąć systemowych komunikatów)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())

        val prefs = ShakePreferences(applicationContext)
        if (prefs.getNotificationsEnabled()) {
            ReminderScheduler.scheduleDaily(
                context = applicationContext,
                hour = prefs.getNotificationHour(),
                minute = prefs.getNotificationMinute()
            )
        }

        // Inicjalizacja ViewModelu
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        // Inicjalizacja akcelerometru do wykrywania shake
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        setContent {
            val navController = rememberNavController()

            //Zwiększany przy każdym shake – ekran losowania reaguje na zmianę wartości
            val shakeTriggerState = remember { mutableIntStateOf(0) }

            // Detektor inicjalizujemy raz
            if (shakeDetector == null) {
                shakeDetector = ShakeDetector(
                    thresholdProvider = { viewModel.shakeThreshold.value },
                    cooldownMs = 800L
                ) {
                    shakeTriggerState.intValue++
                }
            }

            // Nawigacja po ekranach aplikacji
            NavHost(navController = navController, startDestination = "home") {

                composable("home") {
                    HomeScreen(navController = navController)
                }

                composable("categories") {
                    CategoryScreen(
                        viewModel = viewModel,
                        navController = navController,
                        onCategoryClick = { categoryId ->
                            navController.navigate("tasks/$categoryId")
                        }
                    )
                }

                composable("select_category") {
                    CategorySelectionScreen(
                        viewModel = viewModel,
                        onCategoryClick = { categoryId ->
                            navController.navigate("shuffle/$categoryId")
                        },
                        navController = navController
                    )
                }

                composable("tasks/{categoryId}") { entry ->
                    val categoryId = entry.arguments?.getString("categoryId")?.toIntOrNull() ?: 0
                    TaskScreen(
                        viewModel = viewModel,
                        selectedCategoryId = categoryId,
                        navController = navController
                    )
                }

                composable("shuffle/{categoryId}") { entry ->
                    val categoryId = entry.arguments?.getString("categoryId")?.toIntOrNull() ?: 0
                    ShuffleTaskScreen(
                        viewModel = viewModel,
                        categoryId = categoryId,
                        shakeTrigger = shakeTriggerState.intValue,
                        navController = navController
                    )
                }

                composable("options") {
                    OptionsScreen(
                        viewModel = viewModel,
                        navController = navController,
                        onRequestNotificationPermission = { requestNotificationsPermissionIfNeeded() }
                    )
                }
            }
        }
    }

    //listener akcelerometru, gdy aplikacja jest na pierwszym planie.
    override fun onResume() {
        super.onResume()
        val detector = shakeDetector
        val accel = accelerometer
        if (detector != null && accel != null) {
            sensorManager.registerListener(detector, accel, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        shakeDetector?.let { sensorManager.unregisterListener(it) }
    }
}