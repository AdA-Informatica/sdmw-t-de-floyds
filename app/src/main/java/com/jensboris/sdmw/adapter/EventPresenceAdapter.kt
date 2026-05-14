package com.jensboris.sdmw.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jensboris.sdmw.R
import com.jensboris.sdmw.entity.Account

class EventPresenceAdapter(
    private val participants: List<Account>,
    private val presenceMap: MutableMap<Int, Boolean>
) : RecyclerView.Adapter<EventPresenceAdapter.ViewHolder>() {

    var onPresenceChanged: (() -> Unit)? = null

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val avatarTextView: TextView = view.findViewById(R.id.tv_event_presence_item_avatar)
        val nameTextView: TextView = view.findViewById(R.id.tv_event_presence_item_name)
        val statusTextView: TextView = view.findViewById(R.id.tv_event_presence_item_status)
        val presentCheckBox: CheckBox = view.findViewById(R.id.cb_event_presence_item_present)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_attendance_participant, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val participant = participants[position]
        val isPresent = presenceMap[participant.id] ?: false

        holder.avatarTextView.text = participant.name.first().uppercaseChar().toString()
        holder.nameTextView.text = participant.name

        // Remove listener to prevent triggering while binding
        holder.presentCheckBox.setOnCheckedChangeListener(null)
        holder.presentCheckBox.isChecked = isPresent
        updateStatusLabel(holder, isPresent)

        holder.presentCheckBox.setOnCheckedChangeListener { _, checked ->
            presenceMap[participant.id!!] = checked
            updateStatusLabel(holder, checked)
            onPresenceChanged?.invoke()
        }
    }

    private fun updateStatusLabel(holder: ViewHolder, isPresent: Boolean) {
        if (isPresent) {
            holder.statusTextView.text = holder.itemView.context.getString(R.string.event_presence_label_present)
            holder.statusTextView.setTextColor(android.graphics.Color.parseColor("#248F63"))
        } else {
            holder.statusTextView.text = holder.itemView.context.getString(R.string.event_presence_label_absent)
            holder.statusTextView.setTextColor(android.graphics.Color.parseColor("#DE1616"))
        }
    }

    override fun getItemCount() = participants.size
}
