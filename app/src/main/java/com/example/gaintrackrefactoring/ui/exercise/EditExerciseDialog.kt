package com.example.gaintrackrefactoring.ui.exercise

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gaintrackrefactoring.data.exercise.Exercise

@OptIn(ExperimentalMaterial3Api::class)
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

    val validExercises = listOf(
        "bench", "bench press", "incline bench press", "decline bench press", "flat bench press", "dumbbell bench press",
        "incline dumbbell press", "decline dumbbell press", "smith bench press", "smith incline press", "close grip bench press",
        "spoto press", "push-up", "wide push-up", "diamond push-up", "archer push-up", "deficit push-up", "clap push-up",
        "banded push-up", "resistance push-up", "machine chest press", "pec deck", "cable chest fly", "low to high cable fly",
        "high to low cable fly", "dumbbell fly", "incline dumbbell fly", "decline dumbbell fly", "chest dip", "assisted dip", "ring dip",

        "shoulder press", "overhead press", "dumbbell shoulder press", "seated dumbbell press", "barbell overhead press",
        "arnold press", "machine shoulder press", "smith overhead press", "military press", "landmine press", "behind the neck press",
        "cable shoulder press", "lateral raise", "dumbbell lateral raise", "cable lateral raise", "machine lateral raise",
        "seated lateral raise", "lying lateral raise", "front raise", "barbell front raise", "plate front raise", "cable front raise",
        "rear delt fly", "reverse pec deck", "bent-over rear delt fly", "cable rear delt fly", "face pull", "upright row",
        "barbell upright row", "dumbbell upright row",

        "pull-up", "chin-up", "neutral grip pull-up", "wide grip pull-up", "assisted pull-up", "banded pull-up", "weighted pull-up",
        "lat pulldown", "close grip lat pulldown", "wide grip lat pulldown", "behind the neck pulldown", "straight arm pulldown",
        "barbell row", "pendlay row", "dumbbell row", "one arm dumbbell row", "t-bar row", "seated cable row", "v-bar cable row",
        "chest-supported row", "inverted row", "smith machine row", "machine row", "landmine row", "meadows row",

        "deadlift", "sumo deadlift", "romanian deadlift", "conventional deadlift", "stiff-leg deadlift", "trap bar deadlift",
        "snatch grip deadlift", "block pull", "rack pull", "deficit deadlift", "smith deadlift",

        "squat", "barbell back squat", "high bar squat", "low bar squat", "front squat", "smith machine squat", "box squat",
        "pause squat", "zombie squat", "overhead squat", "goblet squat", "dumbbell squat", "split squat", "bulgarian split squat",
        "rear foot elevated squat", "hack squat", "leg press", "narrow stance leg press", "wide stance leg press", "single leg press",
        "machine squat press", "step-up", "barbell step-up", "dumbbell step-up", "lunge", "forward lunge", "reverse lunge",
        "walking lunge", "side lunge", "curtsy lunge", "smith lunge",

        "leg extension", "single leg extension", "machine leg curl", "lying leg curl", "seated leg curl", "standing leg curl",
        "glute bridge", "barbell glute bridge", "hip thrust", "barbell hip thrust", "smith machine hip thrust", "cable pull-through",
        "kickback", "glute kickback", "cable glute kickback", "donkey kick", "fire hydrant", "frog pump", "stepmill",

        "calf raise", "seated calf raise", "standing calf raise", "donkey calf raise", "smith calf raise", "leg press calf raise",
        "single leg calf raise",

        "barbell curl", "dumbbell curl", "alternating dumbbell curl", "preacher curl", "machine preacher curl", "spider curl",
        "cable curl", "rope curl", "hammer curl", "crossbody hammer curl", "zottman curl", "concentration curl", "ez bar curl", "21s",

        "tricep pushdown", "rope tricep pushdown", "straight bar pushdown", "v-bar pushdown", "reverse grip pushdown",
        "overhead tricep extension", "dumbbell overhead extension", "barbell overhead extension", "skullcrusher",
        "close grip bench press", "bench dips", "cable overhead extension", "kickback", "tricep kickback",

        "plank", "side plank", "weighted plank", "plank to push-up", "rkc plank", "crunch", "bicycle crunch", "reverse crunch",
        "sit-up", "decline sit-up", "v-up", "flutter kick", "mountain climber", "leg raise", "hanging leg raise", "cable crunch",
        "ab wheel rollout", "machine crunch", "russian twist", "seated twist", "toe touch", "jackknife", "dragon flag",

        "running", "treadmill running", "outdoor running", "jogging", "sprinting", "cycling", "spin bike", "rowing", "air bike",
        "stair climber", "elliptical", "jump rope", "jumping jack", "burpee", "mountain climber", "box jump", "high knees",
        "butt kicks", "sled push", "sled pull", "battle ropes",

        "kettlebell swing", "kettlebell clean", "kettlebell press", "kettlebell snatch", "kettlebell goblet squat",
        "kettlebell lunge", "turkish get-up", "man maker", "thruster", "wall ball", "medicine ball slam", "sandbag carry",
        "farmers carry", "yoke carry", "log press", "atlas stone lift", "tire flip", "sledgehammer swing", "sled drag",
        "weighted carry",

        "yoga", "downward dog", "cobra pose", "cat cow", "pigeon pose", "bridge pose", "seated twist", "child’s pose", "plow pose",
        "thread the needle", "sun salutation", "lizard pose", "hamstring stretch", "quad stretch", "hip flexor stretch",
        "shoulder dislocate", "thoracic rotation",

        "foam rolling", "resistance band stretch", "ankle mobility drill", "hip opener", "wall ankle dorsiflexion",
        "shoulder wall slide", "scapular push-up", "band pull-apart", "shoulder external rotation", "shoulder internal rotation"
    ).map { it.lowercase() }

    fun isValidExerciseName(exercise: String): Boolean {
        val trimmed = exercise.lowercase().trim()
        return trimmed in validExercises
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            keyboardController?.hide()
            Button(onClick = {
                val parsedSets = sets.toIntOrNull()
                val parsedReps = reps.toIntOrNull()
                val parsedWeight = weight.toDoubleOrNull()

                when {
                    !isValidExerciseName(name) -> errorMessage = "Enter valid exercise name."
                    name.isBlank() -> errorMessage = "Exercise name cannot be blank."
                    parsedSets == null || parsedSets !in 1..9 -> errorMessage = "Please enter the number of sets."
                    parsedReps == null || parsedReps !in 1..99 -> errorMessage = "Please enter a valid number of reps."
                    parsedWeight == null || parsedWeight < 0 || parsedWeight > 999 -> errorMessage = "Please enter a valid weight."
                    else -> {
                        onSave(exercise.copy(
                            name = name,
                            sets = parsedSets,
                            reps = parsedReps,
                            weight = parsedWeight
                        ))
                    }
                }
            },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
                ) { Text("Save") }
        },
        dismissButton = {
            Button(
                onClick = { onDismiss() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) { Text("Cancel") }
        },
        title = { Text("Edit Exercise", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Exercise Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).focusRequester(nameTf),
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
                        value = reps,
                        onValueChange = { reps = it },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(repTf),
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
                        value = weight,
                        onValueChange = { weight = it },
                        placeholder = { Text("Weight") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(weightTf),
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
            }
        }
    )




}
