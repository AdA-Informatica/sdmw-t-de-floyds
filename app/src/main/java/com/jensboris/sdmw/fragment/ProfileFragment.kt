package com.jensboris.sdmw.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.flexbox.FlexboxLayout
import com.jensboris.sdmw.R
import com.jensboris.sdmw.adapter.BadgeAdapter
import com.jensboris.sdmw.entity.Account
import com.jensboris.sdmw.entity.Badge
import com.jensboris.sdmw.service.SessionManager

class ProfileFragment : Fragment() {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Views ophalen.
        val profileNameTextView = view.findViewById<TextView>(R.id.tv_profile_page_account_container_account_name)
        val profileRoleTextView = view.findViewById<TextView>(R.id.tv_profile_page_account_container_account_role)
        val profileBadgesList = view.findViewById<FlexboxLayout>(R.id.profile_page_badges_flexbox)

        // Account ophalen.
        val account: Account = SessionManager.loggedInAccount!!

        // Views updaten met account gegevens.
        profileNameTextView.text = account.name
        profileRoleTextView.text = account.role.displayName

        // Badges ophalen en in een lijst weergeven
        val badges = listOf(Badge(null, "Event #1ggjhghjg", -1, -1), Badge(null, "Event #2", -1, -1), Badge(null, "Event #3hjhjkhkj", -1, -1), Badge(null, "Event #4", -1, -1), Badge(null, "Event #5jhghj", -1, -1))
        badges.forEach { badge ->
            val view = LayoutInflater.from(requireContext()).inflate(R.layout.list_item_profile_page_badge, profileBadgesList, false)

            view.findViewById<TextView>(R.id.tv_list_item_profile_page_badge_name).text = badge.name

            profileBadgesList.addView(view)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }
}

