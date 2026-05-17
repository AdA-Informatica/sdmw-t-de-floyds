package com.jensboris.sdmw.ui.event

import android.os.Build
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jensboris.sdmw.R
import com.jensboris.sdmw.adapter.EventPresenceAdapter
import com.jensboris.sdmw.dao.AccountDao
import com.jensboris.sdmw.dao.EventPresenceDao
import com.jensboris.sdmw.entity.Account
import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventPresence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EventPresenceActivity : AppCompatActivity() {

    private lateinit var event: Event

    private lateinit var backButton: LinearLayout
    private lateinit var eventNameTextView: TextView
    private lateinit var presentCountTextView: TextView
    private lateinit var absentCountTextView: TextView
    private lateinit var loadingSpinner: ProgressBar
    private lateinit var emptyTextView: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var saveButton: LinearLayout
    private lateinit var saveLoadingSpinner: ProgressBar

    private val participants = mutableListOf<Account>()
    private val presenceMap = mutableMapOf<Int, Boolean>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance_page)

        // UI elementen koppelen
        backButton = findViewById(R.id.ll_event_presence_back_button)
        eventNameTextView = findViewById(R.id.tv_event_presence_event_name)
        presentCountTextView = findViewById(R.id.tv_event_presence_present_count)
        absentCountTextView = findViewById(R.id.tv_event_presence_absent_count)
        loadingSpinner = findViewById(R.id.event_presence_loading_spinner)
        emptyTextView = findViewById(R.id.tv_event_presence_empty_text)
        recyclerView = findViewById(R.id.rv_event_presence_list)
        saveButton = findViewById(R.id.ll_event_presence_save_button)
        saveLoadingSpinner = findViewById(R.id.event_presence_save_loading_spinner)

        // Event ophalen uit de intent Android 13+ check
        val serializableEvent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("event", Event::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("event") as? Event
        }

        if (serializableEvent != null) {
            event = serializableEvent
            eventNameTextView.text = event.name
        } else {
            finish()
            return
        }

        // Terugknop en lijstinstellingen
        backButton.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Gegevens laden
        loadParticipants()

        saveButton.setOnClickListener {
            savePresence()
        }
    }

    private fun loadParticipants() = lifecycleScope.launch {
        val eventId = event.id ?: return@launch

        // UI klaarmaken voor laden
        loadingSpinner.visibility = ProgressBar.VISIBLE
        recyclerView.visibility = RecyclerView.GONE
        emptyTextView.visibility = TextView.GONE
        saveButton.visibility = LinearLayout.GONE

        val fetchedParticipants: List<Account>
        val fetchedPresences: List<EventPresence>

        // Data ophalen uit de database
        withContext(Dispatchers.IO) {
            fetchedParticipants = AccountDao.findAllByEventId(eventId)
            fetchedPresences = EventPresenceDao.findAllByEventId(eventId)
        }

        participants.clear()
        participants.addAll(fetchedParticipants)

        // Aanwezigheid in kaart brengen
        presenceMap.clear()
        participants.forEach { presenceMap[it.id!!] = false }
        fetchedPresences.forEach { presenceMap[it.accountId] = it.present }

        loadingSpinner.visibility = ProgressBar.GONE

        if (participants.isEmpty()) {
            emptyTextView.visibility = TextView.VISIBLE
        } else {
            // Lijst vullen met deelnemers
            val adapter = EventPresenceAdapter(participants, presenceMap)
            adapter.onPresenceChanged = { updateCounts() }
            recyclerView.adapter = adapter
            recyclerView.visibility = RecyclerView.VISIBLE
            saveButton.visibility = LinearLayout.VISIBLE
            updateCounts()
        }
    }

    private fun updateCounts() {
        // Tellers op het scherm bijwerken
        val presentCount = presenceMap.values.count { it }
        val absentCount = presenceMap.values.count { !it }
        presentCountTextView.text = presentCount.toString()
        absentCountTextView.text = absentCount.toString()
    }

    private fun savePresence() = lifecycleScope.launch {
        val eventId = event.id ?: return@launch
        
        saveButton.isClickable = false
        saveLoadingSpinner.visibility = ProgressBar.VISIBLE

        // Data omzetten naar objecten voor opslag
        val presences = presenceMap.map { (accountId, present) ->
            EventPresence(
                present = present,
                eventId = eventId,
                accountId = accountId
            )
        }

        // Alles opslaan in de database
        withContext(Dispatchers.IO) {
            EventPresenceDao.saveAll(presences)
        }

        saveButton.isClickable = true
        saveLoadingSpinner.visibility = ProgressBar.GONE
        onBackPressedDispatcher.onBackPressed()
    }
}
