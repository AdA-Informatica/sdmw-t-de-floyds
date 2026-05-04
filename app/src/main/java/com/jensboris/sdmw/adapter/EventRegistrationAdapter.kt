package com.jensboris.sdmw.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.jensboris.sdmw.R
import com.jensboris.sdmw.entity.Badge
import com.jensboris.sdmw.entity.EventRegistration

/**
 * Adapter voor het weergeven van een lijst van EventRegistrations in een ListView.
 */
class EventRegistrationAdapter(
    private val context: Context,
    private val eventRegistrations: List<EventRegistration>,
) : BaseAdapter() {

    override fun getCount(): Int = eventRegistrations.size

    override fun getItem(position: Int): EventRegistration = eventRegistrations[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, baseView: View?, parent: ViewGroup?): View? {
        var view: View

        if (baseView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.list_item_profle_page_signed_up_event, parent, false)
        } else {
            view = baseView
        }

        view.findViewById<TextView>(R.id.tv_list_item_profile_page_signed_up_event_title).text = eventRegistrations[position].event.name
        view.findViewById<TextView>(R.id.tv_list_item_profile_page_signed_up_event_location).text = eventRegistrations[position].event.location

        return view
    }

}