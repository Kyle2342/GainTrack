package com.example.gaintrackrefactoring.nav

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(appNavController: NavHostController) {
    val mainNavController = rememberNavController()


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GainTrack") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onSecondary
                )
            )
        },

        bottomBar = { BottomBar(mainNavController = mainNavController) }
    ) { pv ->
        MainNavGraph(mainNavController = mainNavController, appNavController = appNavController, modifier = Modifier.padding(pv))
    }
}