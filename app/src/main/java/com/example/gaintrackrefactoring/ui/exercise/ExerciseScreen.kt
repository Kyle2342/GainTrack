package com.example.gaintrackrefactoring.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(
    viewModel: ExerciseViewModel,
) {
    // to handle moving focus between TextFields
    val (nameTf, setTf, repTf, weightTf) = remember { FocusRequester.createRefs() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    LaunchedEffect(true) {
        nameTf.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null, // No ripple animation
                interactionSource = remember { MutableInteractionSource() }
            ) {
                focusManager.clearFocus()
            }
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {

            Text(
                text = "New Exercise",
                fontSize = 36.sp,
                modifier = Modifier
                    .padding(16.dp)
                    .focusRequester(nameTf)
            )

            OutlinedTextField(
                value = viewModel.name,
                onValueChange = { viewModel.name = it },
                placeholder = { Text("Exercise Name") },
                singleLine = true,
                modifier = Modifier.padding(16.dp).focusRequester(nameTf),
                label = { Text("Exercise Name") },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.onSurface,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Text
                ),
                keyboardActions = KeyboardActions(onNext = { setTf.requestFocus() })
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = viewModel.sets,
                    onValueChange = { viewModel.sets = it },
                    placeholder = { Text("Sets") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(setTf)
                        .padding(16.dp),
                    label = { Text("Sets") },
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.onSurface,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Number
                    ),
                    keyboardActions = KeyboardActions(onNext = { repTf.requestFocus() })
                )

                OutlinedTextField(
                    value = viewModel.reps,
                    onValueChange = { viewModel.reps = it },
                    placeholder = { Text("Reps") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(repTf)
                        .padding(16.dp),
                    label = { Text("Reps") },
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.onSurface,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Number
                    ),
                    keyboardActions = KeyboardActions(onNext = { weightTf.requestFocus() })
                )

                OutlinedTextField(
                    value = viewModel.weight,
                    onValueChange = { viewModel.weight = it },
                    placeholder = { Text("Weight (lb)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).focusRequester(weightTf).padding(16.dp),
                    label = { Text("Weight") },
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.onSurface,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done,
                        keyboardType = KeyboardType.Number
                    ),
                    keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() })
                )
            }



            if (viewModel.workouts.isEmpty()) {
                Text(
                    text = "No Workouts Found\nCreate New Workout",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    LazyRow {
                        items(viewModel.workouts) { workout ->
                            WorkoutCard(
                                workout = workout,
                                onClick = viewModel::onClick,
                                isWorkoutSelected = viewModel::isWorkoutSelected
                            )
                        }

                    }
                }

                Button(
                    onClick = {
                        if (viewModel.validateInputs()) {
                            viewModel.addExercise()
                        }
                    },
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Add")
                }

            }

            if (viewModel.workouts.isNotEmpty()) {
                viewModel.errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }


            Box(
                modifier = Modifier
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.exercises.isNotEmpty()) {
                    LazyColumn {
                        items(viewModel.exercises) { exercise ->
                            ExerciseCard(
                                exercise = exercise,
                                onDelete = viewModel::deleteExercise,
                                onEdit = viewModel::onEdit,
                                workoutIDToDate = viewModel::workoutIDToDate
                            )
                        }
                    }
                } else {
                    Text("No Recent Exercises", style = MaterialTheme.typography.headlineSmall)
                }
            }

            viewModel.exerciseBeingEdited?.let { exercise ->
                EditExerciseDialog(
                    exercise = exercise,
                    onDismiss = viewModel::onDismiss,
                    onSave = viewModel::onSave
                )
            }

        }

        if (viewModel.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
