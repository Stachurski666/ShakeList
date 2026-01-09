package com.example.shake_list.view.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.shake_list.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionsScreen(navController: NavController, viewModel: MainViewModel) {
    val shakeThreshold by viewModel.shakeThreshold.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Opcje") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Cofnij"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text("Czułość potrząśnięcia", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Próg potrząśnięcia: ${shakeThreshold.toInt()}", modifier = Modifier.weight(1f))
                Slider(
                    value = shakeThreshold,
                    onValueChange = { viewModel.setShakeThreshold(it) },
                    valueRange = 5f..20f,
                    steps = 14
                )
            }
        }
    }
}