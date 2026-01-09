package com.example.shake_list.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.shake_list.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShuffleTaskScreen(
    viewModel: MainViewModel,
    categoryId: Int,
    shakeTrigger: Int,
    navController: NavController
) {
    val randomTask by viewModel.randomTask.collectAsState()

    LaunchedEffect(categoryId, shakeTrigger) {
        viewModel.pickRandomTask(categoryId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Losowanie zadania") },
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
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Twoje zadanie", style = MaterialTheme.typography.headlineMedium)

            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Box(
                    modifier = Modifier.padding(32.dp).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = randomTask?.content ?: "Brak dostępnych zadań!",
                        style = MaterialTheme.typography.displaySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { viewModel.pickRandomTask(categoryId) },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Losuj ponownie")
                }

                Spacer(modifier = Modifier.height(12.dp))

                ElevatedButton(
                    onClick = { randomTask?.let { viewModel.markRandomTaskAsInactive(categoryId) } },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = randomTask != null
                ) {
                    Text("Zrobione!")
                }
            }
        }
    }
}