package com.jensboris.sdmw.ui.event

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.jensboris.sdmw.R
import com.jensboris.sdmw.dao.EventExerciseDao
import com.jensboris.sdmw.dao.EventRegistrationDao
import com.jensboris.sdmw.entity.AccountRole
import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventRegistration
import com.jensboris.sdmw.service.SessionManager
import com.jensboris.sdmw.ui.eventexercise.EventExerciseDetailPageActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.format.DateTimeFormatter
import java.util.Locale

class EventDetailsPageActivity : AppCompatActivity() {

    private lateinit var event: Event

    private lateinit var backButton: LinearLayout
    private lateinit var eventNameTextView: TextView
    private lateinit var eventDescriptionTextView: TextView
    private lateinit var eventDateTextView: TextView
    private lateinit var eventLocationTextView: TextView
    private lateinit var eventExercisesList: LinearLayout
    private lateinit var noEventExercisesTextView: TextView
    private lateinit var eventExercisesLoadingSpinner: ProgressBar
    private lateinit var registerButton: LinearLayout
    private lateinit var registerButtonTextView: TextView
    private lateinit var registerStateImageView: ImageView
    private lateinit var registeredStateImageView: ImageView
    private lateinit var registerButtonLoadingSpinner: ProgressBar
    private lateinit var manageEventExercisesButton: LinearLayout
    private lateinit var attendanceButton: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_details_page)

        // Views ophalen.
        backButton = findViewById(R.id.ll_event_details_back_button)
        eventNameTextView = findViewById(R.id.tv_event_detail_page_event_name)
        eventDescriptionTextView = findViewById(R.id.tv_event_details_page_information_description)
        eventDateTextView = findViewById(R.id.tv_event_details_page_information_tag_date)
        eventLocationTextView = findViewById(R.id.tv_event_details_page_information_tag_location)
        eventExercisesList = findViewById(R.id.ll_event_details_page_event_exercise_list)
        noEventExercisesTextView = findViewById(R.id.tv_event_details_page_no_event_exercises_text)
        eventExercisesLoadingSpinner = findViewById(R.id.event_details_event_exercise_list_loading_spinner)
        registerButton = findViewById(R.id.ll_event_details_event_register_button)
        registerStateImageView = findViewById(R.id.iv_event_details_event_register_button_register_state)
        registerButtonTextView = findViewById(R.id.tv_event_details_register_button_text)
        registeredStateImageView = findViewById(R.id.iv_event_details_event_register_button_registered_state)
        registerButtonLoadingSpinner = findViewById(R.id.event_details_register_button_loading_spinner)
        manageEventExercisesButton = findViewById(R.id.ll_event_details_manage_event_exercises_button)
        attendanceButton = findViewById(R.id.ll_event_details_attendance_button)

        // Back button functionaliteit.
        backButton.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // Event ophalen uit intent.
        val serializableEvent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("event", Event::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("event") as? Event
        }

        if (serializableEvent != null) {
            event = serializableEvent
        } else {
            finish()
            return
        }

        // Event details instellen.
        eventNameTextView.text = event.name
        eventDescriptionTextView.text = event.description
        eventDateTextView.text = event.date.toLocalDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("nl-NL")))
        eventLocationTextView.text = event.location

        // Initiele data laden
        loadEventExercises()
        loadRegisterAndAttendanceState()

        // Inschrijven knop event instellen.
        registerButton.setOnClickListener {
            handleRegisterButtonClick()
        }

        // Event onderdelen beheren knop alleen tonen als gebruiker een gemeente is.
        if (SessionManager.loggedInAccount?.role == AccountRole.COMMUNE) {
            manageEventExercisesButton.visibility = View.VISIBLE
            manageEventExercisesButton.setOnClickListener {
                startActivity(Intent(this, EventExerciseDetailPageActivity::class.java).apply {
                    putExtra("event", event)
                })
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadEventExercises()
        loadRegisterAndAttendanceState()
    }

    private fun loadRegisterAndAttendanceState() = lifecycleScope.launch {
        val user = SessionManager.loggedInAccount ?: return@launch

        // Registratie ophalen van account.
        val eventRegistration = withContext(Dispatchers.IO) {
            EventRegistrationDao.findByEventAndAccount(event, user)
        }

        val isRegistered = eventRegistration != null

        // 1. Update Inschrijf-knop UI.
        if (isRegistered) {
            showRegisteredButtonState()
        } else {
            showRegisterButtonState()
        }

        // 2. Update Attendance-knop visibility.
        // MONITOR of COMMUNE mogen de presentielijst ALTIJD zien.
        val canManageAttendance = (user.role == AccountRole.MONITOR || user.role == AccountRole.COMMUNE)

        attendanceButton.visibility = if (canManageAttendance) View.VISIBLE else View.GONE
        if (canManageAttendance) {
            attendanceButton.setOnClickListener {
                startActivity(Intent(this@EventDetailsPageActivity, AttendancePageActivity::class.java).apply {
                    putExtra("event", event)
                })
            }
        }
    }

    private fun loadEventExercises() = lifecycleScope.launch {
        eventExercisesList.removeAllViews()
        noEventExercisesTextView.visibility = View.GONE
        eventExercisesLoadingSpinner.visibility = View.VISIBLE

        val eventExercises = withContext(Dispatchers.IO) {
            EventExerciseDao.findAllByEventId(event.id!!)
        }

        eventExercises.forEach { eventExercise ->
            val exerciseView = layoutInflater.inflate(R.layout.list_item_event_details_event_exercise, eventExercisesList, false)
            exerciseView.findViewById<TextView>(R.id.tv_list_item_event_details_event_exercise_name).text = eventExercise.name
            exerciseView.findViewById<TextView>(R.id.tv_list_item_event_details_event_exercise_time).text = eventExercise.time.format(DateTimeFormatter.ofPattern("HH:mm"))
            eventExercisesList.addView(exerciseView)
        }

        if (eventExercises.isEmpty()) noEventExercisesTextView.visibility = View.VISIBLE
        eventExercisesLoadingSpinner.visibility = View.GONE
    }

    private fun handleRegisterButtonClick() = lifecycleScope.launch {
        val user = SessionManager.loggedInAccount ?: return@launch
        showLoadingButtonState()

        val eventRegistration = withContext(Dispatchers.IO) {
            EventRegistrationDao.findByEventAndAccount(event, user)
        }

        withContext(Dispatchers.IO) {
            if (eventRegistration == null) {
                EventRegistrationDao.save(EventRegistration(event = event, account = user))
            } else {
                EventRegistrationDao.deleteById(eventRegistration.id!!)
            }
        }

        loadRegisterAndAttendanceState()
    }

    private fun showLoadingButtonState() {
        registerButton.isClickable = false
        registerStateImageView.visibility = View.GONE
        registeredStateImageView.visibility = View.GONE
        registerButtonTextView.visibility = View.GONE
        registerButtonLoadingSpinner.visibility = View.VISIBLE
    }

    private fun showRegisterButtonState() {
        registerButton.isClickable = true
        registerButtonLoadingSpinner.visibility = View.GONE
        registerStateImageView.visibility = View.VISIBLE
        registeredStateImageView.visibility = View.GONE
        registerButtonTextView.visibility = View.VISIBLE
        registerButtonTextView.text = getString(R.string.event_details_event_register_button)
    }

    private fun showRegisteredButtonState() {
        registerButton.isClickable = true
        registerButtonLoadingSpinner.visibility = View.GONE
        registerStateImageView.visibility = View.GONE
        registeredStateImageView.visibility = View.VISIBLE
        registerButtonTextView.visibility = View.VISIBLE
        registerButtonTextView.text = getString(R.string.event_details_event_register_button_registered)
    }
}
