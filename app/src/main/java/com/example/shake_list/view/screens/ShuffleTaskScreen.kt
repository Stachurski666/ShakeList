package com.example.shake_list.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.shake_list.R
import com.example.shake_list.view.components.SafeBackIconButton
import com.example.shake_list.viewmodel.MainViewModel

// Ekran losowania pokazuje wylosowane zadanie, obsługuje shakeTrigger oraz brak aktywnych / wszystko wykonane
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShuffleTaskScreen(
    viewModel: MainViewModel,
    categoryId: Int,
    shakeTrigger: Int,
    navController: NavController
) {
    // Aktualnie wylosowane zadanie (null - brak aktywnych do losowania).
    val randomTask by viewModel.randomTask.collectAsState()
    val tasks by viewModel.tasks.collectAsState()

    // Przy wejściu na ekran pobieramy listę zadań danej kategorii.
    LaunchedEffect(categoryId) {
        viewModel.loadTasks(categoryId)
    }

    // Losowanie wykonuje się przy wejściu oraz przy zmianie shakeTrigger
    LaunchedEffect(categoryId, shakeTrigger) {
        viewModel.pickRandomTask(categoryId)
    }

    // True jeśli w kategorii są zadania, ale wszystkie są oznaczone jako wykonane (active=false).
    val allDoneInCategory = tasks.isNotEmpty() && tasks.all { !it.active }
    val emptyStyle = MaterialTheme.typography.bodyLarge

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.shuffle_title)) },
                // Bezpieczny back (blokuje szybkie wielokrotne cofnięcia).
                navigationIcon = { SafeBackIconButton(navController) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Gdy wszystkie zadania w kategorii są wykonane
            if (randomTask == null && allDoneInCategory) {
                Text(
                    text = stringResource(R.string.shuffle_all_done),
                    style = emptyStyle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                return@Column
            }

            // Gdy brak aktywnych zadań do losowania
            if (randomTask == null) {
                Text(
                    text = stringResource(R.string.shuffle_no_active),
                    style = emptyStyle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                return@Column
            }

            // Gdy jest wylosowane zadanie –  treść i akcje.
            Text(
                text = randomTask!!.content,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Losowanie kolejnego zadania przyciskiem
            Button(
                onClick = { viewModel.pickRandomTask(categoryId) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.shuffle_again))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Oznaczenie zadania jako wykonane
            Button(
                onClick = { viewModel.markTaskAsDone(categoryId, randomTask!!) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.shuffle_done))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(stringResource(R.string.shuffle_hint))
        }
    }
}