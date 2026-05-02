package com.jensboris.sdmw.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.jensboris.sdmw.R
import com.jensboris.sdmw.entity.Badge

class BadgeAdapter(
    private val context: Context,
    private val badges: List<Badge>,
) : BaseAdapter() {

    override fun getCount(): Int = badges.size

    override fun getItem(position: Int): Badge = badges[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, baseView: View?, parent: ViewGroup?): View? {
        var view: View

        if (baseView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.list_item_profile_page_badge, parent, false)
        } else {
            view = baseView
        }

        view.findViewById<TextView>(R.id.tv_list_item_profile_page_badge_name).text = badges[position].name

        return view
    }

}