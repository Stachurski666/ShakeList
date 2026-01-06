package com.example.shake_list

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.shake_list.view.screens.CategoryScreen
import com.example.shake_list.viewmodel.MainViewModel
import com.example.shake_list.view.screens.TaskScreen

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.room.Room
import com.example.shake_list.data.db.AppDatabase
import com.example.shake_list.data.model.Category
import com.example.shake_list.data.repository.CategoryRepository
import com.example.shake_list.view.screens.CategorySelectionScreen
import com.example.shake_list.view.screens.HomeScreen
import com.example.shake_list.view.screens.ShuffleTaskScreen
import com.example.shake_list.viewmodel.CategoryViewModel
import com.example.shake_list.viewmodel.CategoryViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch




class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    // Reaktywne "wstrząśnięcie", przekazywane do Compose
    private val _shakeTrigger = mutableStateOf(0)
    val shakeTrigger: State<Int> get() = _shakeTrigger

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- SENSOR SETUP ---
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        setContent {
            val navController = rememberNavController()
            val viewModel: MainViewModel = viewModel()

            NavHost(navController = navController, startDestination = "home") {

                // EKRAN STARTOWY
                composable("home") {
                    HomeScreen(navController = navController)
                }

                // ZARZĄDZANIE KATEGORIAMI
                composable("categories") {
                    CategoryScreen(
                        viewModel = viewModel,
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
                        }
                    )
                }

                // LISTA ZADAŃ W KATEGORII
                composable("tasks/{categoryId}") { entry ->
                    val categoryId = entry.arguments?.getString("categoryId")?.toIntOrNull() ?: 0
                    TaskScreen(
                        viewModel = viewModel,
                        selectedCategoryId = categoryId
                    )
                }

                // LOSOWANIE ZADAŃ (OBSŁUGA SHAKE)
                composable("shuffle/{categoryId}") { entry ->
                    val categoryId = entry.arguments?.getString("categoryId")?.toIntOrNull() ?: 0

                    ShuffleTaskScreen(
                        viewModel = viewModel,
                        categoryId = categoryId,
                        shakeTrigger = shakeTrigger.value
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

        if (shake > 12) {            // ★ TUTAJ PRÓG WSTRZĄSU
            _shakeTrigger.value += 1 // inkrementacja powoduje reakcję Compose
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
}

//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContent {
//            val context = LocalContext.current
//            val db = Room.databaseBuilder(
//                context,
//                AppDatabase::class.java,
//                "shake_list.db"
//            ).build()
//
//            val categoryRepository = CategoryRepository(db.categoryDao())
//            val viewModel: CategoryViewModel = viewModel(
//                factory = CategoryViewModelFactory(categoryRepository)
//            )
//            CategoryScreen()
//            //TaskScreen()
//        }
//    }
//}

//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContent {
//            MaterialTheme {
//                AppNavHost()
//            }
//        }
//    }
//}
//
//@Composable
//fun AppNavHost() {
//    val navController = rememberNavController()
//    val viewModel: MainViewModel = viewModel()
//
//    NavHost(navController = navController, startDestination = "categories") {
//
//        composable("categories") {
//            CategoryScreen(
//                viewModel = viewModel,
//                onCategoryClick = { categoryId: Int -> // <-- jawnie określ typ
//                    navController.navigate("tasks/$categoryId")
//                }
//            )
//        }
//
//        composable("tasks/{categoryId}") { backStackEntry ->
//            val categoryId = backStackEntry.arguments?.getString("categoryId")?.toInt() ?: 0
//            TaskScreen(
//                viewModel = viewModel,
//                selectedCategoryId = categoryId
//            )
//        }
//    }
//
//}

