package com.example.gaintrackrefactoring.nav

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.gaintrackrefactoring.R
import com.example.gaintrackrefactoring.data.WeatherApiClient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    appNavController: NavHostController,
    isDarkTheme: MutableState<Boolean>,
) {
    val mainNavController = rememberNavController()
    var temp by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            try {
                val response = WeatherApiClient.api.getCurrentWeather(
                    lat = 39.388998444,
                    lon = -76.602830922,
                )
                val tempC = response.current.temperature
                temp = ((tempC * 9.0 / 5.0) + 38).toInt()
            } catch (e: Exception) {
                temp = null
            }

        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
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

                        if (temp != null) {
                            Text(
                                text = "${temp}°F",
                                modifier = Modifier.padding(end = 16.dp)
                            )
                        }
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