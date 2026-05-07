package com.jensboris.sdmw.ui.event

import android.content.Intent
import android.os.Bundle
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

        // Back button functionaliteit.
        backButton.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // Event ophalen uit intent.
        event = intent.extras?.getSerializable("event") as Event

        // Event details instellen.
        eventNameTextView.text = event.name
        eventDescriptionTextView.text = event.description
        eventDateTextView.text = event.date.toLocalDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("nl-NL")))
        eventLocationTextView.text = event.location

        // Event onderdelen ophalen en weergeven.
        loadEventExercises()

        // Inschrijfstatus van de knop instellen.
        loadRegisterButtonState()

        // Inschrijven knop event instellen.
        registerButton.setOnClickListener {
            handleRegisterButtonClick()
        }

        // Event onderdelen beheren knop alleen tonen als gebruiker een gemeente is.
        if (SessionManager.loggedInAccount?.role == AccountRole.COMMUNE) {
            manageEventExercisesButton.visibility = LinearLayout.VISIBLE

            // Klik event instellen voor beheren van event onderdelen.
            manageEventExercisesButton.setOnClickListener {
                startActivity(Intent(this, EventExerciseDetailPageActivity::class.java).apply {
                    putExtra("event", event)
                })
            }
        }
    }

    override fun onResume() {
        super.onResume()

        // Event onderdelen opnieuw laden.
        loadEventExercises()
    }

    private fun loadRegisterButtonState() = lifecycleScope.launch {
        // Registratie ophalen van account.
        val eventRegistration: EventRegistration? = withContext(Dispatchers.IO) {
            EventRegistrationDao.findByEventAndAccount(event, SessionManager.loggedInAccount!!)
        }

        // Knop op basis van de registratie instellen.
        if (eventRegistration == null) {
            showRegisterButtonState()
        } else {
            showRegisteredButtonState()
        }
    }

    private fun loadEventExercises() = lifecycleScope.launch {
        // Loading state instellen.
        eventExercisesList.removeAllViews()
        noEventExercisesTextView.visibility = TextView.GONE
        eventExercisesLoadingSpinner.visibility = ProgressBar.VISIBLE

        // Event onderdelen ophalen.
        val eventExercises = withContext(Dispatchers.IO) {
            EventExerciseDao.findAllByEventId(event.id!!)
        }

        // Event onderdelen in de UI zetten.
        eventExercises.forEach { eventExercise ->
            val exerciseView = layoutInflater.inflate(R.layout.list_item_event_details_event_exercise, eventExercisesList, false)

            // Event onderdeel details instellen.
            exerciseView.findViewById<TextView>(R.id.tv_list_item_event_details_event_exercise_name).text = eventExercise.name
            exerciseView.findViewById<TextView>(R.id.tv_list_item_event_details_event_exercise_time).text = eventExercise.time.format(DateTimeFormatter.ofPattern("HH:mm"))

            eventExercisesList.addView(exerciseView)
        }

        if (eventExercises.isEmpty()) {
            noEventExercisesTextView.visibility = TextView.VISIBLE
        }

        // Loading spinner verbergen.
        eventExercisesLoadingSpinner.visibility = ProgressBar.GONE
    }

    private fun handleRegisterButtonClick() = lifecycleScope.launch {
        // Knop in "loading" state zetten.
        showLoadingButtonState()

        // Registratie ophalen van account.
        val eventRegistration: EventRegistration? = withContext(Dispatchers.IO) {
            EventRegistrationDao.findByEventAndAccount(event, SessionManager.loggedInAccount!!)
        }

        // Controleren of account al geregistreerd is voor dit event.
        if (eventRegistration == null) {
            // Registratie maken en opslaan.
            withContext(Dispatchers.IO) {
                EventRegistrationDao.save(EventRegistration(
                    event = event,
                    account = SessionManager.loggedInAccount!!
                ))
            }

            // Knop in "registered" state zetten.
            showRegisteredButtonState()
        } else {
            // Registratie verwijderen.
            withContext(Dispatchers.IO) {
                EventRegistrationDao.deleteById(eventRegistration.id!!)
            }

            // Knop in "register" state zetten.
            showRegisterButtonState()
        }
    }

    private fun showLoadingButtonState() {
        registerButton.isClickable = false
        registerButton.isFocusable = false
        registerStateImageView.visibility = ImageView.GONE
        registeredStateImageView.visibility = ImageView.GONE
        registerButtonTextView.visibility = TextView.GONE
        registerButtonLoadingSpinner.visibility = ProgressBar.VISIBLE
    }

    private fun showRegisterButtonState() {
        registerButton.isClickable = true
        registerButton.isFocusable = true
        registerButtonLoadingSpinner.visibility = ProgressBar.GONE
        registerStateImageView.visibility = ImageView.VISIBLE
        registeredStateImageView.visibility = ImageView.GONE
        registerButtonTextView.visibility = TextView.VISIBLE
        registerButtonTextView.text = getString(R.string.event_details_event_register_button)
    }

    private fun showRegisteredButtonState() {
        registerButton.isClickable = true
        registerButton.isFocusable = true
        registerButtonLoadingSpinner.visibility = ProgressBar.GONE
        registerStateImageView.visibility = ImageView.GONE
        registeredStateImageView.visibility = ImageView.VISIBLE
        registerButtonTextView.visibility = TextView.VISIBLE
        registerButtonTextView.text = getString(R.string.event_details_event_register_button_registered)
    }

}