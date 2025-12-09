package com.example.shake_list.view.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.shake_list.viewmodel.MainViewModel
import androidx.compose.runtime.LaunchedEffect
@Composable
fun CategoryScreen(
    viewModel: MainViewModel,
    onCategoryClick: (categoryId: Int) -> Unit
) {
    val categories by viewModel.categories.collectAsState()
    var text by remember { mutableStateOf("") }

    // Załaduj kategorie przy pierwszym wyświetleniu ekranu
    LaunchedEffect(Unit) {
        viewModel.loadCategories()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        // Pole tekstowe
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Nazwa kategorii") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Przycisk dodający kategorię
        Button(
            onClick = {
                if (text.isNotBlank()) {
                    viewModel.addCategory(text.trim())
                    text = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Dodaj kategorię")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Lista kategorii
        categories.forEach { category ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    category.name,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onCategoryClick(category.id) }
                )

                Button(
                    onClick = { viewModel.deleteCategory(category) }
                ) {
                    Text("Usuń")
                }
            }
        }
    }
}
