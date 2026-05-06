package com.jensboris.sdmw.fragment

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jensboris.sdmw.R
import com.jensboris.sdmw.adapter.EventsAdapter
import com.jensboris.sdmw.dao.CommuneDao
import com.jensboris.sdmw.dao.EventDao
import com.jensboris.sdmw.entity.AccountRole
import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventType
import com.jensboris.sdmw.service.SessionManager
import com.jensboris.sdmw.ui.CreateEventPageActivity
import com.jensboris.sdmw.ui.event.EventDetailsPageActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.util.Calendar

class EventsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchTextField: EditText
    private lateinit var addButton: CardView
    private lateinit var filterButton: CardView
    private lateinit var adapter: EventsAdapter

    private var allEvents: List<Event> = emptyList()
    private var communeNames: Map<Int, String> = emptyMap()

    private var activeTypes: Set<EventType> = emptySet()
    private var activeDateFrom: LocalDateTime? = null
    private var activeDateTo: LocalDateTime? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_events, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.rv_events_list)
        searchTextField = view.findViewById(R.id.et_events_search)
        addButton = view.findViewById(R.id.cv_events_add_button)
        filterButton = view.findViewById(R.id.cv_events_filter_button)

        adapter = EventsAdapter(
            events = emptyList(),
            communeNames = emptyMap(),
            onDetailClick = { event ->
                startActivity(
                    Intent(requireContext(), EventDetailsPageActivity::class.java).apply {
                        putExtra("event", event)
                    }
                )
            },
            onEditClick = { event ->
                startActivity(
                    Intent(requireContext(), CreateEventPageActivity::class.java).apply {
                        putExtra("event", event)
                    }
                )
            },
            onDeleteClick = { event ->
                AlertDialog.Builder(requireContext(), R.style.DarkAlertDialog)
                    .setTitle("Event verwijderen")
                    .setMessage("Weet je zeker dat je '${event.name}' wilt verwijderen?")
                    .setPositiveButton("Verwijderen") { _, _ ->
                        lifecycleScope.launch {
                            withContext(Dispatchers.IO) {
                                EventDao.delete(event.id!!)
                            }
                            loadData()
                        }
                    }
                    .setNegativeButton("Annuleren", null)
                    .show()
            },
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        if (SessionManager.loggedInAccount?.role == AccountRole.COMMUNE) {
            addButton.setOnClickListener {
                startActivity(Intent(requireContext(), CreateEventPageActivity::class.java))
            }
        } else {
            addButton.visibility = View.GONE
        }

        filterButton.setOnClickListener {
            showFilterDialog()
        }

        searchTextField.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters(s.toString())
            }
        })

        loadData()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            val events = withContext(Dispatchers.IO) { EventDao.findAll() }
            val communes = withContext(Dispatchers.IO) { CommuneDao.findAll() }

            communeNames = communes.mapNotNull { commune ->
                commune.id?.let { it to commune.name }
            }.toMap()
            allEvents = events

            adapter.updateCommuneNames(communeNames)
            adapter.updateEvents(events)
        }
    }

    private fun showFilterDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_events_filter, null)

        val cbGastles = dialogView.findViewById<CheckBox>(R.id.cb_filter_type_gastles)
        val cbBeleefDag = dialogView.findViewById<CheckBox>(R.id.cb_filter_type_beleef_dag)
        val cbMdtMissie = dialogView.findViewById<CheckBox>(R.id.cb_filter_type_mdt_missie)
        val cbSocialeMissie = dialogView.findViewById<CheckBox>(R.id.cb_filter_type_sociale_missie)
        val etDateFrom = dialogView.findViewById<EditText>(R.id.et_filter_date_from)
        val etDateTo = dialogView.findViewById<EditText>(R.id.et_filter_date_to)

        cbGastles.isChecked = activeTypes.contains(EventType.GASTLES)
        cbBeleefDag.isChecked = activeTypes.contains(EventType.BELEEF_DAG)
        cbMdtMissie.isChecked = activeTypes.contains(EventType.MDT_MISSIE)
        cbSocialeMissie.isChecked = activeTypes.contains(EventType.SOCIALE_MISSIE)

        var selectedDateFrom = activeDateFrom
        var selectedDateTo = activeDateTo

        etDateFrom.setText(activeDateFrom?.let { "${it.dayOfMonth}-${it.monthValue}-${it.year}" } ?: "")
        etDateTo.setText(activeDateTo?.let { "${it.dayOfMonth}-${it.monthValue}-${it.year}" } ?: "")

        etDateFrom.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, year, month, day ->
                selectedDateFrom = LocalDateTime.of(year, month + 1, day, 0, 0)
                etDateFrom.setText("$day-${month + 1}-$year")
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        etDateTo.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, year, month, day ->
                selectedDateTo = LocalDateTime.of(year, month + 1, day, 23, 59)
                etDateTo.setText("$day-${month + 1}-$year")
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        AlertDialog.Builder(requireContext(), R.style.DarkAlertDialog)
            .setTitle("Filteren")
            .setView(dialogView)
            .setPositiveButton("Toepassen") { _, _ ->
                val selectedTypes = mutableSetOf<EventType>()
                if (cbGastles.isChecked) selectedTypes.add(EventType.GASTLES)
                if (cbBeleefDag.isChecked) selectedTypes.add(EventType.BELEEF_DAG)
                if (cbMdtMissie.isChecked) selectedTypes.add(EventType.MDT_MISSIE)
                if (cbSocialeMissie.isChecked) selectedTypes.add(EventType.SOCIALE_MISSIE)

                activeTypes = selectedTypes
                activeDateFrom = selectedDateFrom
                activeDateTo = selectedDateTo

                applyFilters(searchTextField.text.toString())
            }
            .setNegativeButton("Reset") { _, _ ->
                activeTypes = emptySet()
                activeDateFrom = null
                activeDateTo = null
                applyFilters(searchTextField.text.toString())
            }
            .show()
    }

    private fun applyFilters(query: String) {
        var filtered = allEvents

        if (query.isNotBlank()) {
            filtered = filtered.filter { event ->
                val communeName = communeNames[event.communeId] ?: ""
                event.name.contains(query, ignoreCase = true) ||
                        communeName.contains(query, ignoreCase = true)
            }
        }

        if (activeTypes.isNotEmpty()) {
            filtered = filtered.filter { event ->
                activeTypes.contains(event.type)
            }
        }

        activeDateFrom?.let { from ->
            filtered = filtered.filter { event -> event.date >= from }
        }

        activeDateTo?.let { to ->
            filtered = filtered.filter { event -> event.date <= to }
        }

        adapter.updateEvents(filtered)
    }
}