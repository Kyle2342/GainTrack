package com.example.gaintrackrefactoring.exercise

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusRequester.Companion.FocusRequesterFactory.component1
import androidx.compose.ui.focus.FocusRequester.Companion.FocusRequesterFactory.component2
import androidx.compose.ui.focus.FocusRequester.Companion.FocusRequesterFactory.component3
import androidx.compose.ui.focus.FocusRequester.Companion.FocusRequesterFactory.component4
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gaintrackrefactoring.Exercise

@Composable
fun EditExerciseDialog(
    exercise: Exercise,
    onDismiss: () -> Unit,
    onSave: (Exercise) -> Unit
) {
    var name by remember { mutableStateOf(exercise.name) }
    var sets by remember { mutableStateOf(exercise.sets.toString()) }
    var reps by remember { mutableStateOf(exercise.reps.toString()) }
    var weight by remember { mutableStateOf(exercise.weight.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val (nameTf, setTf, repTf, weightTf) = remember { FocusRequester.createRefs() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(true) {
        nameTf.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                val parsedSets = sets.toIntOrNull()
                val parsedReps = reps.toIntOrNull()
                val parsedWeight = weight.toIntOrNull()

                when {
                    name.isBlank() -> errorMessage = "Name cannot be empty"
                    parsedSets == null || parsedSets <= 0 -> errorMessage = "Invalid sets"
                    parsedReps == null || parsedReps <= 0 -> errorMessage = "Invalid reps"
                    parsedWeight == null || parsedWeight < 0 -> errorMessage = "Invalid weight"
                    else -> {
                        onSave(exercise.copy(
                            name = name,
                            sets = parsedSets,
                            reps = parsedReps,
                            weight = parsedWeight
                        ))
                    }
                }
            }) { Text("Save") }
        },
        dismissButton = {
            Button(
                onClick = { onDismiss() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Text("Cancel")
            }
        },
        title = { Text("Edit Exercise") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Exercise Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).focusRequester(nameTf),
                    label = { Text("Exercise Name") },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text
                    ),
                    keyboardActions = KeyboardActions(onNext = { setTf.requestFocus() })
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {


                    OutlinedTextField(
                        value = sets,
                        onValueChange = { sets = it },
                        placeholder = { Text("Sets") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(setTf),
                        label = { Text("Sets") },
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next,
                            keyboardType = KeyboardType.Number
                        ),
                        keyboardActions = KeyboardActions(onNext = { repTf.requestFocus() })
                    )

                    OutlinedTextField(
                        value = reps,
                        onValueChange = { reps = it },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(repTf),
                        label = { Text("Reps") },
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next,
                            keyboardType = KeyboardType.Number
                        ),
                        keyboardActions = KeyboardActions(onNext = { weightTf.requestFocus() })
                    )


                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        placeholder = { Text("Weight") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(weightTf),
                        label = { Text("Weight") },
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Done,
                            keyboardType = KeyboardType.Number
                        ),
                        keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() })
                    )
                }
            }
        }
    )
}
