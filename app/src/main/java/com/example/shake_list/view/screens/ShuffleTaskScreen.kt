package com.example.shake_list.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shake_list.viewmodel.MainViewModel
import com.example.shake_list.data.model.Task

@Composable
fun ShuffleTaskScreen(
    viewModel: MainViewModel = viewModel(),
    categoryId: Int,
    shakeTrigger: Int

) {
    val randomTask by viewModel.randomTask.collectAsState()

    // Załaduj listę aktywnych zadań przy wejściu na ekran
    LaunchedEffect(categoryId) {

        viewModel.pickRandomTask(categoryId)
    }

    var taskText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(text = "Losowanie zadania", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // Pokazuje wylosowane zadanie
        Text(
            text = randomTask?.content ?: "Brak zadań w kategorii",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = {
            viewModel.pickRandomTask(categoryId)
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Losuj zadanie")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = {
            randomTask?.let { viewModel.markRandomTaskAsInactive(categoryId) }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Oznacz zadanie jako wykonane")
        }
    }
}