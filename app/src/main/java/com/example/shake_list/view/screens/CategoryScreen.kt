package com.example.shake_list.view.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.shake_list.R
import com.example.shake_list.data.model.Category
import com.example.shake_list.viewmodel.MainViewModel
import kotlinx.coroutines.launch

private const val MAX_CATEGORY_LENGTH = 30

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    viewModel: MainViewModel,
    navController: NavController,
    onCategoryClick: (categoryId: Int) -> Unit
) {
    val categories by viewModel.categories.collectAsState()

    var categoryName by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var categoryToDelete by remember { mutableStateOf<Category?>(null) }

    val txtEmptyNameError = stringResource(R.string.categories_name_empty_error)
    val txtDuplicateError = stringResource(R.string.categories_duplicate_error)

    LaunchedEffect(Unit) {
        viewModel.loadCategories()
    }

    fun normalizeName(s: String): String = s.trim().lowercase()

    fun tryAddCategory() {
        val name = categoryName.trim()
        if (name.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar(txtEmptyNameError) }
            return
        }

        // ✅ blokada duplikatów (case-insensitive, po trim)
        val newKey = normalizeName(name)
        val exists = categories.any { normalizeName(it.name) == newKey }
        if (exists) {
            scope.launch { snackbarHostState.showSnackbar(txtDuplicateError) }
            return
        }

        viewModel.addCategory(name)
        categoryName = ""
        focusManager.clearFocus()
    }

    categoryToDelete?.let { cat ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text(stringResource(R.string.categories_delete_title)) },
            text = { Text(stringResource(R.string.categories_delete_text)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCategory(cat)
                    categoryToDelete = null
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.categories_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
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
                value = categoryName,
                onValueChange = { newValue ->
                    if (newValue.length <= MAX_CATEGORY_LENGTH) {
                        categoryName = newValue
                    }
                },
                label = { Text(stringResource(R.string.categories_new_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text("${categoryName.length}/$MAX_CATEGORY_LENGTH") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { tryAddCategory() })
            )


            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { tryAddCategory() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.add))
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (categories.isEmpty()) {
                Text(stringResource(R.string.categories_empty))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { category ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCategoryClick(category.id) }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )

                                IconButton(onClick = { categoryToDelete = category }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.delete)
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
