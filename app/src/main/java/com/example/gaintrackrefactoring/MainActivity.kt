package com.example.gaintrackrefactoring

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.gaintrackrefactoring.nav.AppNavGraph
import com.example.gaintrackrefactoring.ui.theme.GaintrackrefactoringTheme



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val isDarkTheme = rememberSaveable { mutableStateOf( true ) }
            GaintrackrefactoringTheme(darkTheme = isDarkTheme.value, dynamicColor = false) {
                AppNavGraph(
                    isDarkTheme = isDarkTheme
                )
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GaintrackrefactoringTheme {
        Greeting("Android")
    }
}