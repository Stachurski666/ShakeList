package com.example.shake_list.view.components

import android.app.Activity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.shake_list.R
import kotlinx.coroutines.delay

@Composable
fun SafeBackIconButton(
    navController: NavController,
    homeRoute: String = "home"
) {
    val activity = LocalContext.current as? Activity

    var locked by remember { mutableStateOf(false) }
    LaunchedEffect(locked) {
        if (locked) {
            delay(300) // debounce
            locked = false
        }
    }

    IconButton(
        enabled = !locked,
        onClick = {
            if (locked) return@IconButton
            locked = true

            // Jeśli już jesteśmy na home (np. po pierwszym pop), nie popuj dalej
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute == homeRoute) return@IconButton

            // Popuj bezpiecznie; jak się nie da - zamknij Activity (zamiast czarnego ekranu)
            val popped = navController.popBackStack()
            if (!popped) {
                activity?.finish()
            }
        }
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.back)
        )
    }
}
