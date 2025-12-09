package com.example.shake_list.view.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shake_list.viewmodel.MainViewModel
import androidx.compose.runtime.LaunchedEffect

@Composable
fun TaskScreen(
    viewModel: MainViewModel,
    selectedCategoryId: Int?
) {
    val tasks by viewModel.tasks.collectAsState()
    var taskText by remember { mutableStateOf("") }

    LaunchedEffect(selectedCategoryId) {
        selectedCategoryId?.let { viewModel.loadTasks(it) }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Text(text = "Zadania dla wybranej kategorii", style = MaterialTheme.typography.titleLarge)

        Row {
            TextField(
                value = taskText,
                onValueChange = { taskText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Nowe zadanie") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                selectedCategoryId?.let { catId ->
                    if (taskText.isNotBlank()) {
                        viewModel.addTask(catId, taskText)
                        taskText = ""
                    }
                }
            }) {
                Text("Dodaj")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            items(tasks) { task ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(task.content)
                    Button(onClick = {
                        selectedCategoryId?.let { catId ->
                            viewModel.deleteTask(catId, task)
                        }
                    }) {
                        Text("Usuń")
                    }
                }
            }
        }
    }
}
