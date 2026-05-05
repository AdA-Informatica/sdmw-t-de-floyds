package com.jensboris.sdmw.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.jensboris.sdmw.R
import com.jensboris.sdmw.dao.EventDao
import com.jensboris.sdmw.entity.AccountRole
import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.service.SessionManager
import com.jensboris.sdmw.ui.CreateEventPageActivity
import com.jensboris.sdmw.ui.event.EventDetailsPageActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EventsFragment : Fragment() {

    private lateinit var event: Event

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_events, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val addButton = view.findViewById<CardView>(R.id.cv_events_add_button)

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                event = EventDao.findById(16)!!
                view.findViewById<Button>(R.id.btn_events_temp_button).setOnClickListener {
                    startActivity(Intent(requireContext(), EventDetailsPageActivity::class.java).apply {
                        putExtras(Bundle().apply {
                            putSerializable("event", event)
                        })
                    })
                }
            }
        }

        // AddButton voor events word alleen getoond als gebruiker de rol COMMUNE bezit
        if (SessionManager.loggedInAccount?.role == AccountRole.COMMUNE) {
            addButton.setOnClickListener {
                startActivity(Intent(requireContext(), CreateEventPageActivity::class.java))
            }
        } else {
            addButton.visibility = View.GONE
        }
    }
}
