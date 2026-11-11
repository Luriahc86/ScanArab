package com.example.siarab.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost

// Halaman baru langsung ditampilkan; konten yang menunggu data menangani loading sendiri.
@Composable
fun InstantNavHost(navController: NavHostController, startDestination: String, builder: NavGraphBuilder.() -> Unit) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
        builder = builder
    )
}
