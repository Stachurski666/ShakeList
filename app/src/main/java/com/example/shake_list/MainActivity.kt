package com.example.shake_list

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.shake_list.view.screens.CategoryScreen
import com.example.shake_list.view.screens.CategorySelectionScreen
import com.example.shake_list.view.screens.HomeScreen
import com.example.shake_list.view.screens.OptionsScreen
import com.example.shake_list.view.screens.ShuffleTaskScreen
import com.example.shake_list.view.screens.TaskScreen
import com.example.shake_list.viewmodel.MainViewModel

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    // Reaktywne "wstrząśnięcie", przekazywane do Compose
    private var _shakeTrigger by mutableIntStateOf(0)
    private val shakeTrigger: Int get() = _shakeTrigger

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- SENSOR SETUP ---
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setContent {
            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "home") {

                // EKRAN STARTOWY
                composable("home") {
                    HomeScreen(navController = navController)
                }

                // EKRAN OPCJI
                composable("options") {
                    OptionsScreen(navController = navController, viewModel = viewModel)
                }

                // ZARZĄDZANIE KATEGORIAMI
                composable("categories") {
                    CategoryScreen(
                        viewModel = viewModel,
                        navController = navController, // Musisz to dopisać tutaj
                        onCategoryClick = { categoryId ->
                            navController.navigate("tasks/$categoryId")
                        }
                    )
                }

                // WYBÓR KATEGORII DO LOSOWANIA
                composable("select_category") {
                    CategorySelectionScreen(
                        viewModel = viewModel,
                        onCategoryClick = { categoryId ->
                            navController.navigate("shuffle/$categoryId")
                        },
                        navController = navController
                    )
                }

                // LISTA ZADAŃ W KATEGORII
                composable("tasks/{categoryId}") { entry ->
                    val categoryId = entry.arguments?.getString("categoryId")?.toIntOrNull() ?: 0
                    TaskScreen(
                        viewModel = viewModel,
                        selectedCategoryId = categoryId,
                        navController = navController
                    )
                }

                // LOSOWANIE ZADAŃ (OBSŁUGA SHAKE)
                composable("shuffle/{categoryId}") { entry ->
                    val categoryId = entry.arguments?.getString("categoryId")?.toIntOrNull() ?: 0

                    ShuffleTaskScreen(
                        viewModel = viewModel,
                        categoryId = categoryId,
                        shakeTrigger = shakeTrigger,
                        navController = navController
                    )
                }
            }
        }
    }

    // START nasłuchu akcelerometru
    override fun onResume() {
        super.onResume()
        accelerometer?.also {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    // STOP nasłuchu
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    // DETEKCJA WSTRZĄSU
    private var lastAcceleration = 0f
    private var currentAcceleration = 0f
    private var shake = 0f

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        lastAcceleration = currentAcceleration
        currentAcceleration = kotlin.math.sqrt((x * x + y * y + z * z).toDouble()).toFloat()
        val delta = currentAcceleration - lastAcceleration
        shake = shake * 0.9f + delta

        if (shake > viewModel.shakeThreshold.value) {            // ★ TUTAJ PRÓG WSTRZĄSU
            _shakeTrigger += 1 // inkrementacja powoduje reakcję Compose
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
}