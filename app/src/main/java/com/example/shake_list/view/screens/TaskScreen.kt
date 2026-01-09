package com.example.shake_list.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.shake_list.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    viewModel: MainViewModel,
    selectedCategoryId: Int?,
    navController: NavController
) {
    val tasks by viewModel.tasks.collectAsState()
    var taskText by remember { mutableStateOf("") }
    val categories by viewModel.categories.collectAsState()
    val category = categories.find { it.id == selectedCategoryId }

    LaunchedEffect(selectedCategoryId) {
        selectedCategoryId?.let { 
            viewModel.loadTasks(it)
            viewModel.loadCategories()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(category?.name ?: "Zadania") },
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
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = taskText,
                    onValueChange = { taskText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Co trzeba zrobić?") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        selectedCategoryId?.let { catId ->
                            if (taskText.isNotBlank()) {
                                viewModel.addTask(catId, taskText)
                                taskText = ""
                            }
                        }
                    },
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Dodaj")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(tasks) { task ->
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(task.content, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        IconButton(onClick = {
                            selectedCategoryId?.let { catId -> viewModel.deleteTask(catId, task) }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Usuń")
                        }
                    }
                }
            }
        }
    }
}