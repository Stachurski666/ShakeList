package com.example.shake_list.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.shake_list.R
import com.example.shake_list.view.components.SafeBackIconButton
import com.example.shake_list.viewmodel.MainViewModel
import kotlinx.coroutines.launch

// Limit znaków dla treści zadania (UX: brak bardzo długich wpisów).
private const val MAX_TASK_LENGTH = 120

// Ekran zarządzania zadaniami w wybranej kategorii dodawanie, usuwanie, przywracanie wykonanych
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    viewModel: MainViewModel,
    selectedCategoryId: Int,
    navController: NavController
) {
    // Lista zadań dla danej kategorii z ViewModelu.
    val tasks by viewModel.tasks.collectAsState()

    // Lokalny stan pola wpisywania nowego zadania.
    var taskContent by remember { mutableStateOf("") }

    // Snackbar do krótkich komunikatów i akcji cofnij
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // Teksty (lokalizacja)
    val txtEmptyTaskError = stringResource(R.string.tasks_content_empty_error)
    val txtDeleted = stringResource(R.string.tasks_deleted)
    val txtUndo = stringResource(R.string.undo)
    val txtRestoredOne = stringResource(R.string.tasks_restored_one)
    val txtRestoredAll = stringResource(R.string.tasks_restored_all)

    // Przy wejściu/zmianie kategorii dociągamy zadania.
    LaunchedEffect(selectedCategoryId) {
        viewModel.loadTasks(selectedCategoryId)
    }

    // Dodanie zadania z walidacją (puste po trim).
    fun tryAddTask() {
        val content = taskContent.trim()
        if (content.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar(txtEmptyTaskError) }
            return
        }
        viewModel.addTask(selectedCategoryId, content)
        taskContent = ""
        focusManager.clearFocus()
    }

    // Czy są jakieś wykonane (inactive) zadania – wtedy możliwość Przywróć wszystkie.
    val hasInactive = tasks.any { !it.active }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tasks_title)) },
                // Bezpieczny back (blokuje szybkie wielokrotne cofnięcia).
                navigationIcon = { SafeBackIconButton(navController) }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = taskContent,
                onValueChange = { newValue ->
                    // Limit znaków w UI.
                    if (newValue.length <= MAX_TASK_LENGTH) {
                        taskContent = newValue
                    }
                },
                label = { Text(stringResource(R.string.tasks_new_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text("${taskContent.length}/$MAX_TASK_LENGTH") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { tryAddTask() })
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { tryAddTask() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.add))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Przywracanie wszystkich wykonanych zadań w kategorii.
            if (hasInactive) {
                OutlinedButton(
                    onClick = {
                        viewModel.restoreAllTasks(selectedCategoryId)
                        scope.launch { snackbarHostState.showSnackbar(txtRestoredAll) }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Restore, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.tasks_restore_all))
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Pusty stan lub lista zadań.
            if (tasks.isEmpty()) {
                Text(stringResource(R.string.tasks_empty))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tasks) { task ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.content,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    // Oznaczenie wizualne zadań wykonanych.
                                    if (!task.active) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = stringResource(R.string.done_label),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }

                                Row {
                                    // Przywrócenie pojedynczego zadania do losowania
                                    if (!task.active) {
                                        IconButton(onClick = {
                                            viewModel.restoreTask(selectedCategoryId, task.id)
                                            scope.launch { snackbarHostState.showSnackbar(txtRestoredOne) }
                                        }) {
                                            Icon(
                                                imageVector = Icons.Default.Restore,
                                                contentDescription = stringResource(R.string.cd_restore_task)
                                            )
                                        }
                                    }

                                    // Usuwanie zadania + opcja cofnij
                                    IconButton(
                                        onClick = {
                                            val deletedContent = task.content
                                            viewModel.deleteTask(selectedCategoryId, task)

                                            scope.launch {
                                                val result = snackbarHostState.showSnackbar(
                                                    message = txtDeleted,
                                                    actionLabel = txtUndo,
                                                    withDismissAction = true,
                                                    duration = SnackbarDuration.Short
                                                )
                                                if (result == SnackbarResult.ActionPerformed) {
                                                    viewModel.addTask(selectedCategoryId, deletedContent)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = stringResource(R.string.cd_delete_task)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}