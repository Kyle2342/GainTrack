package com.example.gaintrackrefactoring.nav

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.gaintrackrefactoring.R

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    appNavController: NavHostController,
    isDarkTheme: MutableState<Boolean>,
) {
    val mainNavController = rememberNavController()
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row {
                        Image(
                            painter = painterResource(id = R.drawable.gaintrack_logo),
                            contentDescription = "GainTrack Logo",
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "GainTrack",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                },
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
        MainNavGraph(
            mainNavController = mainNavController,
            appNavController = appNavController,
            modifier = Modifier.padding(pv),
            isDarkTheme = isDarkTheme,
        )
    }
}