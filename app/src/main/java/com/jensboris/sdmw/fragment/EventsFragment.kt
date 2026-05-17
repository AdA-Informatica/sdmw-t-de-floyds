package com.jensboris.sdmw.fragment

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Filter
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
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
    private lateinit var searchTextField: AutoCompleteTextView
    private lateinit var addButton: CardView
    private lateinit var filterButton: CardView
    private lateinit var adapter: EventsAdapter
    private lateinit var suggestionAdapter: ArrayAdapter<String>
    private lateinit var requestQueue: RequestQueue
    
    private val apiSuggestions = mutableListOf<String>()
    private val searchHandler = Handler(Looper.getMainLooper())
    private var searchRunnable: Runnable? = null

    // Volledige lijst van events en gemeentes voor het filteren
    private var allEvents: List<Event> = emptyList()
    private var communeNames: Map<Int, String> = emptyMap()

    // Actieve filters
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

        requestQueue = Volley.newRequestQueue(requireContext())

        // Views ophalen
        recyclerView = view.findViewById(R.id.rv_events_list)
        searchTextField = view.findViewById(R.id.et_events_search)
        addButton = view.findViewById(R.id.cv_events_add_button)
        filterButton = view.findViewById(R.id.cv_events_filter_button)

        searchTextField.setDropDownBackgroundResource(R.color.background_color)
        searchTextField.threshold = 1

        suggestionAdapter = object : ArrayAdapter<String>(requireContext(), R.layout.list_item_suggestion, apiSuggestions) {
            override fun getFilter(): Filter {
                return object : Filter() {
                    override fun performFiltering(constraint: CharSequence?): FilterResults {
                        val results = FilterResults()
                        results.values = apiSuggestions
                        results.count = apiSuggestions.size
                        return results
                    }
                    override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                        notifyDataSetChanged()
                    }
                }
            }
        }
        searchTextField.setAdapter(suggestionAdapter)

        // Adapter instellen
        adapter = EventsAdapter(
            events = emptyList(),
            communeNames = emptyMap(),
            onDetailClick = { event ->
                startActivity(Intent(requireContext(), EventDetailsPageActivity::class.java).apply { putExtra("event", event) })
            },
            onEditClick = { event ->
                startActivity(Intent(requireContext(), CreateEventPageActivity::class.java).apply { putExtra("event", event) })
            },
            onDeleteClick = { event ->
                AlertDialog.Builder(requireContext(), R.style.DarkAlertDialog)
                    .setTitle(getString(R.string.dialog_delete_event_title))
                    .setMessage(getString(R.string.dialog_delete_event_message, event.name))
                    .setPositiveButton(getString(R.string.dialog_delete_event_positive)) { _, _ ->
                        lifecycleScope.launch {
                            withContext(Dispatchers.IO) { EventDao.delete(event.id!!) }
                            loadData()
                        }
                    }
                    .setNegativeButton(getString(R.string.dialog_delete_event_negative), null)
                    .show()
            },
        )

        // RecyclerView instellen
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // AddButton om events toe te voegen alleen voor de rol COMMUNE beschikbaar
        if (SessionManager.loggedInAccount?.role == AccountRole.COMMUNE) {
            addButton.setOnClickListener { startActivity(Intent(requireContext(), CreateEventPageActivity::class.java)) }
        } else {
            addButton.visibility = View.GONE
        }

        // Filter knop click event instellen
        filterButton.setOnClickListener { showFilterDialog() }

        // Zoekbalk instellen
        searchTextField.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                applyFilters(query)

                searchRunnable?.let { searchHandler.removeCallbacks(it) }
                searchRunnable = Runnable {
                    if (query.length >= 2) {
                        fetchSuggestions(query)
                    } else {
                        apiSuggestions.clear()
                        suggestionAdapter.notifyDataSetChanged()
                    }
                }
                searchHandler.postDelayed(searchRunnable!!, 200)
            }
        })

        searchTextField.setOnItemClickListener { parent, _, position, _ ->
            val selection = parent.getItemAtPosition(position) as String
            applyFilters(selection)
        }

        // Events en gemeentes laden uit de database
        loadData()
    }

    private fun fetchSuggestions(query: String) {
        requestQueue.cancelAll("pdok_search")

        // Gebruik suggest endpoint voor autocomplete
        val url = "https://api.pdok.nl/bzk/locatieserver/search/v3_1/suggest?q=${Uri.encode(query)}&fq=type:gemeente&rows=15"

        val jsonObjectRequest = JsonObjectRequest(Request.Method.GET, url, null,
            { response ->
                try {
                    val docs = response.getJSONObject("response").getJSONArray("docs")
                    val suggestions = mutableListOf<String>()
                    for (i in 0 until docs.length()) {
                        val doc = docs.getJSONObject(i)
                        val weergave = doc.optString("weergavenaam", "")
                        if (weergave.isNotEmpty()) {
                            // De weergavenaam is vaak "Gemeente X, X". We halen X eruit.
                            val parts = weergave.split(",")
                            val name = if (parts.size > 1) {
                                parts[1].trim()
                            } else {
                                parts[0].replace("Gemeente ", "", ignoreCase = true).trim()
                            }
                            suggestions.add(name)
                        }
                    }
                    
                    val distinctSorted = suggestions.filter { it.isNotBlank() }.distinct().sorted()
                    apiSuggestions.clear()
                    apiSuggestions.addAll(distinctSorted)
                    suggestionAdapter.notifyDataSetChanged()

                    if (apiSuggestions.isNotEmpty() && searchTextField.hasFocus()) {
                        searchTextField.showDropDown()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            { error -> error.printStackTrace() }
        )

        jsonObjectRequest.tag = "pdok_search"
        requestQueue.add(jsonObjectRequest)
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            // Events en communes ophalen
            val events = withContext(Dispatchers.IO) { EventDao.findAll() }
            val communes = withContext(Dispatchers.IO) { CommuneDao.findAll() }

            // Communes omzetten naar een map van id's en hier de name uit pakken
            communeNames = communes.mapNotNull { commune -> commune.id?.let { it to commune.name } }.toMap()
            allEvents = events
            
            adapter.updateCommuneNames(communeNames)
            adapter.updateEvents(events)
        }
    }

    private fun showFilterDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_events_filter, null)

        // Checkboxes ophalen
        val cbGastles = dialogView.findViewById<CheckBox>(R.id.cb_filter_type_gastles)
        val cbBeleefDag = dialogView.findViewById<CheckBox>(R.id.cb_filter_type_beleef_dag)
        val cbMdtMissie = dialogView.findViewById<CheckBox>(R.id.cb_filter_type_mdt_missie)
        val cbSocialeMissie = dialogView.findViewById<CheckBox>(R.id.cb_filter_type_sociale_missie)
        val etDateFrom = dialogView.findViewById<EditText>(R.id.et_filter_date_from)
        val etDateTo = dialogView.findViewById<EditText>(R.id.et_filter_date_to)

        // Huidige filters instellen op de checkboxes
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
            .setTitle(getString(R.string.dialog_filter_title))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.dialog_filter_positive)) { _, _ ->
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
            .setNegativeButton(getString(R.string.dialog_filter_negative)) { _, _ ->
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
                event.name.contains(query, ignoreCase = true) || communeName.contains(query, ignoreCase = true)
            }
        }
        if (activeTypes.isNotEmpty()) {
            filtered = filtered.filter { event -> activeTypes.contains(event.type) }
        }
        activeDateFrom?.let { from -> filtered = filtered.filter { event -> event.date >= from } }
        activeDateTo?.let { to -> filtered = filtered.filter { event -> event.date <= to } }
        adapter.updateEvents(filtered)
    }
}
