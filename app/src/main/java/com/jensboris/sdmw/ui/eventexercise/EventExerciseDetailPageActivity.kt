package com.jensboris.sdmw.ui.eventexercise

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import com.jensboris.sdmw.R
import com.jensboris.sdmw.dao.EventExerciseDao
import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventExercise
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.util.Calendar

class EventExerciseDetailPageActivity : AppCompatActivity() {

    private lateinit var event: Event

    private lateinit var backButton: LinearLayout
    private lateinit var eventNameTextView: TextView
    private lateinit var fullscreenLoadingScreen: RelativeLayout
    private lateinit var timeEditText: EditText
    private lateinit var titleEditText: EditText
    private lateinit var formSubmitButton: LinearLayout
    private lateinit var timeErrorTextView: TextView
    private lateinit var titleErrorTextView: TextView
    private lateinit var exercisesListHeadingTextView: TextView
    private lateinit var exercisesListContainer: LinearLayout
    private lateinit var exercisesListLoadingSpinner: ProgressBar
    private lateinit var emptyExercisesListTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_exercise_detail_page)

        // Event ophalen.
        event = intent.getSerializableExtra("event") as Event

        // Views ophalen.
        backButton = findViewById(R.id.ll_event_exercise_details_back_button)
        eventNameTextView = findViewById(R.id.tv_event_exercise_detail_heading_event_name)
        fullscreenLoadingScreen = findViewById(R.id.rl_event_exercise_detail_page_loading_screen)
        timeEditText = findViewById(R.id.et_event_exercise_detail_form_time)
        titleEditText = findViewById(R.id.et_event_exercise_detail_form_title)
        formSubmitButton = findViewById(R.id.ll_event_exercise_detail_form_submit_button)
        timeErrorTextView = findViewById(R.id.tv_event_exercise_detail_form_time_error_text)
        titleErrorTextView = findViewById(R.id.tv_event_exercise_detail_form_title_error_text)
        exercisesListHeadingTextView = findViewById(R.id.tv_event_exercise_detail_exercises_list_heading)
        exercisesListContainer = findViewById(R.id.ll_event_exercise_detail_exercises_list_container)
        exercisesListLoadingSpinner = findViewById(R.id.pb_event_exercise_detail_event_exercise_list_loading_spinner)
        emptyExercisesListTextView = findViewById(R.id.tv_event_exercise_detail_event_exercise_list_no_exercises)

        // Terug knop functionaliteit.
        backButton.setOnClickListener {
            finish() // Sluit deze activiteit en ga terug naar de vorige.
        }

        // Event naam instellen.
        eventNameTextView.text = event.name

        // Time picker instellen.
        setupTimePicker()

        // Form klik listener instellen.
        formSubmitButton.setOnClickListener {
            submitForm()
        }

        // Oefeningen lijst laden.
        loadEventExercises()
    }

    private fun setupTimePicker() {
        timeEditText.setOnClickListener {
            val calendar = Calendar.getInstance()

            TimePickerDialog(
                this,
                { _, hourOfDay, minute ->
                    val timeString = String.format("%02d:%02d", hourOfDay, minute)
                    timeEditText.setText(timeString)
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }
    }

    private fun submitForm() = lifecycleScope.launch {
        // Loading state instellen.
        fullscreenLoadingScreen.visibility = LinearLayout.VISIBLE

        // Form resetten.
        resetFormErrors()

        // Velden valideren.
        if (!validateTime() or !validateTitle()) {
            fullscreenLoadingScreen.visibility = LinearLayout.GONE
            return@launch
        }

        // Oefening opslaan in database.
        withContext(Dispatchers.IO) {
            EventExerciseDao.save(
                EventExercise(
                    name = titleEditText.text.toString(),
                    time = LocalTime.parse(timeEditText.text.toString()),
                    eventId = event.id!!
                )
            )
        }

        // Success state instellen.
        resetWholeForm()
        fullscreenLoadingScreen.visibility = LinearLayout.GONE
        Toast.makeText(this@EventExerciseDetailPageActivity, "Oefening succesvol toegevoegd!", Toast.LENGTH_SHORT).show()

        // Oefeningen lijst herladen.
        loadEventExercises()
    }

    private fun resetFormErrors() {
        timeEditText.setBackgroundResource(R.drawable.form_input_field)
        titleEditText.setBackgroundResource(R.drawable.form_input_field)
        timeErrorTextView.visibility = TextView.GONE
        titleErrorTextView.visibility = TextView.GONE
    }

    private fun resetWholeForm() {
        resetFormErrors()
        timeEditText.text.clear()
        titleEditText.text.clear()
    }

    private fun validateTime(): Boolean {
        val time = timeEditText.text.toString()

        // Checken of veld leeg is.
        if (time.isBlank()) {
            timeEditText.setBackgroundResource(R.drawable.form_error_input_field)
            timeErrorTextView.text = getString(R.string.event_exercise_details_form_empty_field_error)
            timeErrorTextView.visibility = TextView.VISIBLE
            return false
        }

        // Checken of tijd in correct formaat is.
        try {
            LocalTime.parse(time)
        } catch (_: Exception) {
            timeEditText.setBackgroundResource(R.drawable.form_error_input_field)
            timeErrorTextView.text = getString(R.string.event_exercise_details_form_time_format_field_error)
            timeErrorTextView.visibility = TextView.VISIBLE
            return false
        }

        return true
    }

    private fun validateTitle(): Boolean {
        val title = titleEditText.text.toString()

        // Checken of veld leeg is.
        if (title.isBlank()) {
            titleEditText.setBackgroundResource(R.drawable.form_error_input_field)
            titleErrorTextView.text = getString(R.string.event_exercise_details_form_empty_field_error)
            titleErrorTextView.visibility = TextView.VISIBLE
            return false
        }

        return true
    }

    private fun loadEventExercises() {
        lifecycleScope.launch {
            refreshEventExercises()
        }
    }

    private suspend fun refreshEventExercises() {
        // Loading state instellen.
        exercisesListContainer.removeAllViews()
        emptyExercisesListTextView.visibility = TextView.GONE
        exercisesListHeadingTextView.text = getString(R.string.event_exercise_details_exercises_list_heading)
        exercisesListLoadingSpinner.visibility = ProgressBar.VISIBLE

        // Oefeningen ophalen uit database.
        val eventExercises = withContext(Dispatchers.IO) {
            EventExerciseDao.findAllByEventId(event.id!!)
        }

        // Heading updaten.
        exercisesListHeadingTextView.text = getString(R.string.event_exercise_details_exercises_list_heading_with_count, eventExercises.size)

        // Nieuwe views toevoegen aan de container.
        eventExercises.forEach { eventExercise ->
            val exerciseView = layoutInflater.inflate(R.layout.list_item_manage_event_exercise, exercisesListContainer, false)

            // Oefening details instellen.
            exerciseView.findViewById<TextView>(R.id.tv_fragment_event_details_event_exercise_name).text = eventExercise.name
            exerciseView.findViewById<TextView>(R.id.tv_fragment_event_details_event_exercise_time).text = eventExercise.time.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))

            // Delete knop functionaliteit instellen.
            exerciseView.findViewById<CardView>(R.id.cv_fragment_manage_event_exervise_delete_button).setOnClickListener {
                deleteEventExercise(eventExercise.id!!)
            }

            exercisesListContainer.addView(exerciseView)
        }

        // Lege lijst tekst tonen indien er geen oefeningen zijn.
        if (eventExercises.isEmpty()) {
            emptyExercisesListTextView.visibility = TextView.VISIBLE
        }

        // Loading state verwijderen.
        exercisesListLoadingSpinner.visibility = ProgressBar.GONE
    }

    private fun deleteEventExercise(eventExerciseId: Int) = lifecycleScope.launch {
        // Loading state instellen.
        fullscreenLoadingScreen.visibility = LinearLayout.VISIBLE

        // Oefening verwijderen uit database.
        withContext(Dispatchers.IO) {
            EventExerciseDao.deleteById(eventExerciseId)
        }

        // Oefeningen lijst herladen.
        loadEventExercises()

        // Loading state verwijderen.
        fullscreenLoadingScreen.visibility = LinearLayout.GONE

        // Success toast tonen.
        Toast.makeText(this@EventExerciseDetailPageActivity, "Oefening succesvol verwijderd!", Toast.LENGTH_SHORT).show()
    }

}