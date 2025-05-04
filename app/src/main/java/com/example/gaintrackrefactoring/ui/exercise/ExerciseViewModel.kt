package com.example.gaintrackrefactoring.ui.exercise

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gaintrackrefactoring.data.DatabaseProvider
import com.example.gaintrackrefactoring.data.UserPrefs
import com.example.gaintrackrefactoring.data.exercise.Exercise
import com.example.gaintrackrefactoring.data.workout.Workout
import com.example.gaintrackrefactoring.ui.workout.validTrainingStyles
import com.example.gaintrackrefactoring.worker.NotificationHelper
import kotlinx.coroutines.launch
import kotlin.String

class ExerciseViewModel(app: Application) : AndroidViewModel(app) {

    private val currentUserId: Int
        get() = UserPrefs.getUserId(getApplication())

    private val db = DatabaseProvider.getDatabase(app)

    // UI input states
    var name by mutableStateOf("")
    var sets by mutableStateOf("")
    var reps by mutableStateOf("")
    var weight by mutableStateOf("")
    var workoutId by mutableStateOf<Int?>(null)

    // Selected workout by suer
    var workout by mutableStateOf<Workout?>(null)

    // Error message
    var errorMessage by mutableStateOf<String?>(null)

    // Recent Exercises added
    var exercises by mutableStateOf<List<Exercise>>(emptyList())

    // Exercise edit request
    var exerciseBeingEdited by mutableStateOf<Exercise?>(null)

    // Displays workouts in lazy row
    var workouts by mutableStateOf<List<Workout>>(emptyList())

    // Loading
    var isLoading by mutableStateOf(false)

    val validExercises = listOf(
        "bench press", "incline bench press", "decline bench press", "flat bench press", "dumbbell bench press",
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

    init {
        fetchWorkouts()
        fetchExercises()
    }

    fun fetchWorkouts() {
        viewModelScope.launch {
            isLoading = true
            // Collect updates from the database using a Flow
            // This will automatically trigger when the DB changes
            db.workoutDao().getWorkoutsByUserIdOrderedByDate(currentUserId)
                .collect { workoutList ->
                    workouts = workoutList
                    isLoading = false
                }
        }
    }
    fun fetchExercises() {
        viewModelScope.launch {
            isLoading = true
            // Collect updates from the database using a Flow
            // This will automatically trigger when the DB changes
            db.exerciseDao().getAllExercisesForUser(currentUserId)
                .collect { exerciseList ->
                    exercises = exerciseList.reversed()
                    isLoading = false
                }
        }
    }


    fun clearInputs() {
        name = ""
        sets = ""
        reps = ""
        weight = ""
        workoutId = null
        workout = null
        errorMessage = null
    }


    fun onClick(selectedWorkout: Workout) {
        if(workout == selectedWorkout) {
            workout = null
        }
        else {
            workout = selectedWorkout
        }
    }


    fun validateInputs(): Boolean {
        // Clear previous error
        errorMessage = null

        // Validate name
        if (name.isBlank()) {
            errorMessage = "Exercise name cannot be blank."
            return false
        }

        if (!isValidExerciseName(name))
        {
            errorMessage = "Enter valid exercise name."
            return false
        }

        // Validate sets
        val parsedSets = sets.toIntOrNull()
        if (sets.isBlank()) {
            errorMessage = "Please enter the number of sets."
            return false
        }
        if (parsedSets == null || parsedSets < 1 || parsedSets > 9) {
            errorMessage = "Please enter a valid number of sets."
            return false
        }


        // Validate reps
        val parsedReps = reps.toIntOrNull()
        if (reps.isBlank()) {
            errorMessage = "Please enter the number of reps."
            return false
        }
        if (parsedReps == null || parsedReps < 1 || parsedReps > 99) {
            errorMessage = "Please enter a valid number of reps."
            return false
        }

        // Validate weight
        val parsedWeight = weight.toDoubleOrNull()
        if (weight.isBlank()) {
            errorMessage = "Please enter the weight used."
            return false
        }
        if (parsedWeight == null || parsedWeight < 0 || parsedWeight > 999) {
            errorMessage = "Please enter a valid weight."
            return false
        }

        // Validate workout selection
        if (workout == null) {
            errorMessage = "Please select a workout."
            return false
        }
        return true
    }

    fun isValidExerciseName(exercise: String): Boolean {
        val trimmed = exercise.lowercase().trim()
        return trimmed in validExercises
    }

    fun isWorkoutSelected(workout: Workout): Boolean {
        return this.workout?.id == workout.id
    }


    fun addExercise() {
        val newExercise = Exercise(
            name = name,
            sets = sets.toInt(),
            reps = reps.toInt(),
            weight = weight.toInt(),
            workoutId = workout!!.id,
        )
        viewModelScope.launch {
            isLoading = true
            db.exerciseDao().insert(newExercise)
            val workoutDate = workoutIDToDate(newExercise.workoutId)
            // Show notification for added exercise
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = newExercise,
                action = NotificationHelper.ExerciseAction.ADDED,
                workoutDate = workoutDate
            )
            isLoading = false
        }
        clearInputs()
    }

    // Delete
    fun deleteExercise(exercise: Exercise) {
        viewModelScope.launch {
            isLoading = true
            db.exerciseDao().delete(exercise)
            val workoutDate = workoutIDToDate(exercise.workoutId)
            // Show notification for deleted exercise
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = exercise,
                action = NotificationHelper.ExerciseAction.DELETED,
                workoutDate = workoutDate
            )
            isLoading = false
        }
    }

    // Start editing
    fun onEdit(exercise: Exercise) {
        exerciseBeingEdited = exercise
    }

    // Save edits
    fun updateExercise(updatedExercise: Exercise) {
        viewModelScope.launch {
            isLoading = true
            db.exerciseDao().update(updatedExercise)
            // Show notification for updated exercise
            val workoutDate = workoutIDToDate(updatedExercise.workoutId)
            NotificationHelper.showExerciseNotification(
                context = getApplication(),
                exercise = updatedExercise,
                action = NotificationHelper.ExerciseAction.EDITED,
                workoutDate = workoutDate
            )
            isLoading = false
        }
    }


    // Dialog Dismiss
    fun onDismiss() {
        exerciseBeingEdited = null
    }

    // Dialog save
    fun onSave(updatedExercise: Exercise) {
        updateExercise(updatedExercise)
        exerciseBeingEdited = null
    }


    suspend fun workoutIDToDate(id: Int): String {
        isLoading = true
        val date = db.workoutDao().getDateById(id)
        isLoading = false
        return date
    }
}


