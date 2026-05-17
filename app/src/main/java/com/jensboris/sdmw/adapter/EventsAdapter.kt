package com.jensboris.sdmw.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.jensboris.sdmw.R
import com.jensboris.sdmw.entity.AccountRole
import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.service.SessionManager
import java.time.format.DateTimeFormatter

class EventsAdapter(
    private var events: List<Event>,
    private var communeNames: Map<Int, String>,
    private val onDetailClick: (Event) -> Unit,
    private val onEditClick: (Event) -> Unit,
    private val onDeleteClick: (Event) -> Unit,
) : RecyclerView.Adapter<EventsAdapter.EventViewHolder>() {

    companion object {
        private val DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy")
    }

    inner class EventViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleTextView: TextView = view.findViewById(R.id.tv_event_card_title)
        val dateTextView: TextView = view.findViewById(R.id.tv_event_card_date)
        val gemeenteTextView: TextView = view.findViewById(R.id.tv_event_card_gemeente)
        val detailButton: CardView = view.findViewById(R.id.cv_event_card_detail_button)
        val actionsLayout: LinearLayout = view.findViewById(R.id.ll_event_card_actions)
        val editButton: ImageButton = view.findViewById(R.id.btn_event_card_edit)
        val deleteButton: ImageButton = view.findViewById(R.id.btn_event_card_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event_card, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]

        val communeName = communeNames[event.communeId] ?: "Onbekend"

        holder.titleTextView.text = event.name
        holder.dateTextView.text = event.date.format(DATE_FORMATTER)
        holder.gemeenteTextView.text = communeName

        holder.detailButton.setOnClickListener { onDetailClick(event) }

        if (SessionManager.loggedInAccount?.role == AccountRole.COMMUNE) {
            holder.actionsLayout.visibility = View.VISIBLE
            holder.editButton.setOnClickListener { onEditClick(event) }
            holder.deleteButton.setOnClickListener { onDeleteClick(event) }
        } else {
            holder.actionsLayout.visibility = View.GONE
        }
    }

    override fun getItemCount() = events.size

    fun updateEvents(newEvents: List<Event>) {
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = events.size
            override fun getNewListSize() = newEvents.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) =
                events[oldPos].id == newEvents[newPos].id
            override fun areContentsTheSame(oldPos: Int, newPos: Int) =
                events[oldPos] == newEvents[newPos]
        })
        events = newEvents
        diff.dispatchUpdatesTo(this)
    }

    fun updateCommuneNames(newNames: Map<Int, String>) {
        communeNames = newNames
    }
}