package com.jensboris.sdmw.ui

import com.jensboris.sdmw.service.SessionManager
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.widget.RelativeLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.jensboris.sdmw.R
import com.jensboris.sdmw.dao.CommuneDao
import com.jensboris.sdmw.dao.EventDao
import com.jensboris.sdmw.entity.Commune
import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

class CreateEventPageActivity : AppCompatActivity() {

    private lateinit var headingTextView: TextView
    private lateinit var nameTextField: EditText
    private lateinit var dateTextField: EditText
    private lateinit var locationTextField: EditText
    private lateinit var communeTextField: AutoCompleteTextView
    private lateinit var typeTextField: AutoCompleteTextView
    private lateinit var descriptionTextField: EditText
    private lateinit var submitButton: Button
    private lateinit var backButton: LinearLayout
    private lateinit var loadingScreen: RelativeLayout

    private lateinit var nameErrorTextView: TextView
    private lateinit var dateErrorTextView: TextView
    private lateinit var locationErrorTextView: TextView
    private lateinit var communeErrorTextView: TextView
    private lateinit var typeErrorTextView: TextView
    private lateinit var descriptionErrorTextView: TextView

    private var selectedCommuneId: Int? = null
    private var selectedDate: LocalDateTime? = null
    private var selectedType: EventType? = null

    private var existingEvent: Event? = null
    private val isEditMode get() = existingEvent != null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_event_page)

        // Views ophalen
        headingTextView = findViewById(R.id.tv_create_event_page_heading)
        nameTextField = findViewById(R.id.et_create_event_page_form_name)
        dateTextField = findViewById(R.id.et_create_event_page_form_date)
        locationTextField = findViewById(R.id.et_create_event_page_form_location)
        communeTextField = findViewById(R.id.actv_create_event_page_form_commune)
        typeTextField = findViewById(R.id.actv_create_event_page_form_type)
        descriptionTextField = findViewById(R.id.et_create_event_page_form_description)
        submitButton = findViewById(R.id.btn_create_event_page_submit_button)
        backButton = findViewById(R.id.ll_create_event_page_cancel_button)
        loadingScreen = findViewById(R.id.rl_create_event_page_loading_screen)

        // Foutmeldingen ophalen
        nameErrorTextView = findViewById(R.id.tv_create_event_page_form_name_error)
        dateErrorTextView = findViewById(R.id.tv_create_event_page_form_date_error)
        locationErrorTextView = findViewById(R.id.tv_create_event_page_form_location_error)
        communeErrorTextView = findViewById(R.id.tv_create_event_page_form_commune_error)
        typeErrorTextView = findViewById(R.id.tv_create_event_page_form_type_error)
        descriptionErrorTextView = findViewById(R.id.tv_create_event_page_form_description_error)

        // Edit mode controleren
        existingEvent = intent.extras?.getSerializable("event") as? Event

        // Dropdowns en datepicker opstellen
        setupTypeDropdown()
        setupDatePicker()
        setupCommuneDropdown()

        // Titel en knoptekst aanpassen op basis van modus
        if (isEditMode) {
            headingTextView.text = getString(R.string.edit_event_page_heading_header)
            submitButton.text = getString(R.string.edit_event_page_form_submit_button)

            // Eenvoudige velden voorinvullen
            existingEvent!!.let { event ->
                nameTextField.setText(event.name)
                locationTextField.setText(event.location)
                descriptionTextField.setText(event.description)
                selectedDate = event.date
                dateTextField.setText("${event.date.dayOfMonth}-${event.date.monthValue}-${event.date.year}")
                selectedType = event.type
                selectedCommuneId = event.communeId
            }
        }

        // Click events instellen op knoppen
        submitButton.setOnClickListener { handleFormSubmit() }
        backButton.setOnClickListener { finish() }
    }

    private fun setupCommuneDropdown() {

        // Gemeentes ophalen uit tabel communes en opstellen in dropdown
        lifecycleScope.launch {
            val communes = withContext(Dispatchers.IO) { CommuneDao.findAll() }
            val adapter = ArrayAdapter(
                this@CreateEventPageActivity,
                android.R.layout.simple_dropdown_item_1line,
                communes.map { it.name }
            )
            communeTextField.setAdapter(adapter)
            communeTextField.setOnClickListener { communeTextField.showDropDown() }

            // Wanneer een gemeente geselecteerd wordt, de id opslaan
            communeTextField.setOnItemClickListener { _, _, position, _ ->
                selectedCommuneId = communes[position].id
            }

            // In edit mode de juiste gemeente voorinvullen nadat de lijst geladen is
            if (isEditMode) {
                val commune = communes.find { it.id == existingEvent!!.communeId }
                communeTextField.setText(commune?.name ?: "", false)
            }
        }
    }

    private fun setupTypeDropdown() {
        // Types ophalen uit enum en opstellen in dropdown
        val types = EventType.entries.map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, types)
        typeTextField.setAdapter(adapter)
        typeTextField.setOnClickListener { typeTextField.showDropDown() }

        // Wanneer een type geselecteerd wordt, de enum waarde opslaan
        typeTextField.setOnItemClickListener { _, _, position, _ ->
            selectedType = EventType.entries[position]
        }

        // In edit mode het juiste type voorinvullen
        if (isEditMode) {
            typeTextField.setText(existingEvent!!.type.name, false)
        }
    }

    private fun setupDatePicker() {
        // Datepicker tonen wanneer gebruiker op de datumveld klikt
        dateTextField.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    selectedDate = LocalDateTime.of(year, month + 1, day, 0, 0)
                    dateTextField.setText("$day-${month + 1}-$year")
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun handleFormSubmit() {
        resetFormErrors()

        // Controleer of alle velden correct zijn ingevuld
        var hasErrors = false
        if (!isNameValid()) hasErrors = true
        if (!isDateValid()) hasErrors = true
        if (!isLocationValid()) hasErrors = true
        if (!isCommuneValid()) hasErrors = true
        if (!isTypeValid()) hasErrors = true
        if (!isDescriptionValid()) hasErrors = true
        if (hasErrors) return

        // Checken of sessie nog geldig is
        val currentAccount = SessionManager.loggedInAccount
        val accountId = currentAccount?.id

        // Sessie verlopen? Breng gebruiker naar het login scherm
        if (accountId == null) {
            startActivity(Intent(this, LoginPageActivity::class.java))
            finish()
            return
        }

        // Veldwaarden ophalen
        val name = nameTextField.text.toString()
        val description = descriptionTextField.text.toString()
        val location = locationTextField.text.toString()
        val date = selectedDate!!
        val type = selectedType!!
        val communeId = selectedCommuneId!!

        // Laadscherm tonen
        loadingScreen.visibility = View.VISIBLE

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    if (isEditMode) {
                        // Bestaand event bijwerken
                        EventDao.update(
                            existingEvent!!.copy(
                                name = name,
                                description = description,
                                date = date,
                                location = location,
                                type = type,
                                communeId = communeId
                            )
                        )
                    } else {
                        // Nieuw event aanmaken
                        EventDao.save(
                            Event(
                                name = name,
                                description = description,
                                date = date,
                                location = location,
                                type = type,
                                communeId = communeId,
                                eventCreatorId = accountId
                            )
                        )
                    }
                    withContext(Dispatchers.Main) {
                        loadingScreen.visibility = View.GONE
                        val message = if (isEditMode) "Evenement bijgewerkt!" else "Evenement opgeslagen!"
                        Toast.makeText(this@CreateEventPageActivity, message, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                } catch (e: Exception) {
                    Log.e("CreateEventPage", "Fout bij opslaan", e)
                    withContext(Dispatchers.Main) {
                        loadingScreen.visibility = View.GONE
                        Toast.makeText(this@CreateEventPageActivity, "Fout bij opslaan: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun resetFormErrors() {
        // Alle foutstijlen en foutmeldingen resetten
        nameTextField.setBackgroundResource(R.drawable.form_input_field)
        dateTextField.setBackgroundResource(R.drawable.form_input_field)
        locationTextField.setBackgroundResource(R.drawable.form_input_field)
        communeTextField.setBackgroundResource(R.drawable.form_input_field)
        typeTextField.setBackgroundResource(R.drawable.form_input_field)
        descriptionTextField.setBackgroundResource(R.drawable.form_input_field)

        nameErrorTextView.visibility = View.GONE
        dateErrorTextView.visibility = View.GONE
        locationErrorTextView.visibility = View.GONE
        communeErrorTextView.visibility = View.GONE
        typeErrorTextView.visibility = View.GONE
        descriptionErrorTextView.visibility = View.GONE
    }

    private fun isNameValid(): Boolean {
        if (nameTextField.text.isNullOrBlank()) {
            nameTextField.setBackgroundResource(R.drawable.form_error_input_field)
            nameErrorTextView.visibility = View.VISIBLE
            return false
        }
        return true
    }

    private fun isDateValid(): Boolean {
        if (selectedDate == null) {
            dateTextField.setBackgroundResource(R.drawable.form_error_input_field)
            dateErrorTextView.visibility = View.VISIBLE
            return false
        }
        return true
    }

    private fun isLocationValid(): Boolean {
        if (locationTextField.text.isNullOrBlank()) {
            locationTextField.setBackgroundResource(R.drawable.form_error_input_field)
            locationErrorTextView.visibility = View.VISIBLE
            return false
        }
        return true
    }

    private fun isCommuneValid(): Boolean {
        if (selectedCommuneId == null) {
            communeTextField.setBackgroundResource(R.drawable.form_error_input_field)
            communeErrorTextView.visibility = View.VISIBLE
            return false
        }
        return true
    }

    private fun isTypeValid(): Boolean {
        if (selectedType == null) {
            typeTextField.setBackgroundResource(R.drawable.form_error_input_field)
            typeErrorTextView.visibility = View.VISIBLE
            return false
        }
        return true
    }

    private fun isDescriptionValid(): Boolean {
        if (descriptionTextField.text.isNullOrBlank()) {
            descriptionTextField.setBackgroundResource(R.drawable.form_error_input_field)
            descriptionErrorTextView.visibility = View.VISIBLE
            return false
        }
        return true
    }
}