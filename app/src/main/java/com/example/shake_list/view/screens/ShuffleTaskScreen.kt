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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShuffleTaskScreen(
    viewModel: MainViewModel,
    categoryId: Int,
    shakeTrigger: Int,
    navController: NavController
) {
    val randomTask by viewModel.randomTask.collectAsState()
    val tasks by viewModel.tasks.collectAsState()

    // Załaduj listę zadań w tej kategorii (żeby odróżnić "brak zadań" od "wszystkie wykonane")
    LaunchedEffect(categoryId) {
        viewModel.loadTasks(categoryId)
    }

    // Losuj przy wejściu i przy shake
    LaunchedEffect(categoryId, shakeTrigger) {
        viewModel.pickRandomTask(categoryId)
    }

    val allDoneInCategory = tasks.isNotEmpty() && tasks.all { !it.active }
    val emptyStyle = MaterialTheme.typography.bodyLarge

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.shuffle_title)) },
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

            // 1) Wszystkie zadania wykonane -> tylko komunikat
            if (randomTask == null && allDoneInCategory) {
                Text(
                    text = stringResource(R.string.shuffle_all_done),
                    style = emptyStyle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                return@Column
            }

            // 2) Brak aktywnych -> tylko komunikat
            if (randomTask == null) {
                Text(
                    text = stringResource(R.string.shuffle_no_active),
                    style = emptyStyle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                return@Column
            }

            // 3) Jest wylosowane zadanie -> normalny tryb
            Text(
                text = randomTask!!.content,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.pickRandomTask(categoryId) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.shuffle_again))
            }

            Spacer(modifier = Modifier.height(12.dp))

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
