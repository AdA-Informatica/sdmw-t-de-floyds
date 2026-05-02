package com.jensboris.sdmw.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.jensboris.sdmw.R
import com.jensboris.sdmw.entity.AccountRole
import com.jensboris.sdmw.service.SessionManager
import com.jensboris.sdmw.ui.CreateEventPageActivity

class EventsFragment : Fragment() {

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