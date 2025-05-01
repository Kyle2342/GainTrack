package com.example.gaintrackrefactoring.workout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gaintrackrefactoring.Workout

@Composable
fun EditWorkoutDialog(
    workout: Workout,
    onDismiss: () -> Unit,
    onSave: (Workout) -> Unit
) {
    var date by remember { mutableStateOf(workout.date) }
    var targetMuscle by remember { mutableStateOf(workout.targetMuscle) }
    var lengthOfWorkout by remember { mutableStateOf(workout.lengthOfWorkout) }
    var styleOfTraining by remember { mutableStateOf(workout.styleOfTraining) }
    //var description by remember { mutableStateOf(workout.description) }

    val (dateTf, targetMuscleTf, lengthOfWorkoutTf, styleOfTrainingTf) = remember { FocusRequester.createRefs() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(true) {
        dateTf.requestFocus()
    }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        confirmButton = {

            keyboardController?.hide()

            Button(onClick = {

                val updatedWorkout = workout.copy(
                    date = date,
                    targetMuscle = targetMuscle,
                    lengthOfWorkout = lengthOfWorkout,
                    styleOfTraining = styleOfTraining,
                )

                onSave(updatedWorkout)
            }) {
                Text("Save")
            }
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
        title = { Text("Edit Workout") },

        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    placeholder = { Text("e.g. 04-25-2025") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(dateTf),
                    label = { Text("Date") },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text
                    ),
                    keyboardActions = KeyboardActions(onNext = { targetMuscleTf.requestFocus() })

                )

                OutlinedTextField(
                    value = targetMuscle,
                    onValueChange = { targetMuscle = it },
                    placeholder = { Text("e.g. Back, Chest, Arms") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(targetMuscleTf),
                    label = { Text("Target Muscle(s)") },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text
                    ),
                    keyboardActions = KeyboardActions(onNext = { lengthOfWorkoutTf.requestFocus() })
                )

                OutlinedTextField(
                    value = lengthOfWorkout,
                    onValueChange = { lengthOfWorkout = it },
                    placeholder = { Text("e.g. 1:30, 1 hour, 30 mins") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(lengthOfWorkoutTf),
                    label = { Text("Length of Workout") },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text
                    ),
                    keyboardActions = KeyboardActions(onNext = { styleOfTrainingTf.requestFocus() })
                )

                OutlinedTextField(
                    value = styleOfTraining,
                    onValueChange = { styleOfTraining = it },
                    placeholder = { Text("e.g. Strength, Hypertrophy") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(styleOfTrainingTf),
                    label = { Text("Style of Training") },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done,
                        keyboardType = KeyboardType.Text
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { keyboardController?.hide() }
                    )
                )


                /*
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                 */
            }
        }
    )
}