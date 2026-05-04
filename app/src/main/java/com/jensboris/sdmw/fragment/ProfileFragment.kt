package com.jensboris.sdmw.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.flexbox.FlexboxLayout
import com.jensboris.sdmw.R
import com.jensboris.sdmw.adapter.EventRegistrationAdapter
import com.jensboris.sdmw.dao.BadgeDao
import com.jensboris.sdmw.dao.EventRegistrationDao
import com.jensboris.sdmw.entity.Account
import com.jensboris.sdmw.entity.Badge
import com.jensboris.sdmw.entity.EventRegistration
import com.jensboris.sdmw.service.SessionManager
import com.jensboris.sdmw.ui.LoginPageActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileFragment : Fragment() {

    private lateinit var profileNameTextView: TextView
    private lateinit var profileRoleTextView: TextView
    private lateinit var logoutButton: ImageView
    private lateinit var profileBadgesList: FlexboxLayout
    private lateinit var badgesLoadingSpinner: ProgressBar
    private lateinit var noBadgesTextView: TextView
    private lateinit var eventRegistrationList: ListView
    private lateinit var eventRegistrationsLoadingSpinner: ProgressBar
    private lateinit var noEventRegistrationsTextView: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // View's ophalen.
        profileNameTextView = view.findViewById(R.id.tv_profile_page_account_container_account_name)
        profileRoleTextView = view.findViewById(R.id.tv_profile_page_account_container_account_role)
        logoutButton = view.findViewById(R.id.iv_profile_page_logout_button)
        profileBadgesList = view.findViewById(R.id.profile_page_badges_flexbox)
        badgesLoadingSpinner = view.findViewById(R.id.profile_page_badges_loading_spinner)
        noBadgesTextView = view.findViewById(R.id.tv_profile_page_badges_no_badges_text)
        eventRegistrationList = view.findViewById(R.id.lv_profile_page_signed_up_events_list)
        eventRegistrationsLoadingSpinner = view.findViewById(R.id.profile_page_signed_up_events_loading_spinner)
        noEventRegistrationsTextView = view.findViewById(R.id.tv_profile_page_signed_up_events_no_events_text)

        // Account ophalen.
        val account: Account = SessionManager.loggedInAccount!!

        // Views updaten met account gegevens.
        profileNameTextView.text = account.name
        profileRoleTextView.text = account.role.displayName

        // Logout button functionaliteit.
        logoutButton.setOnClickListener {
            SessionManager.loggedInAccount = null
            startActivity(Intent(requireContext(), LoginPageActivity::class.java))
            requireActivity().finish()
        }

        // Badges laden.
        loadBadges(account)

        // Event registraties laden.
        loadEventRegistrations(account)
    }

    private fun loadBadges(account: Account) {
        // Badges ophalen en in een lijst weergeven
        lifecycleScope.launch {
            val badges: List<Badge> = withContext(Dispatchers.IO) {
                BadgeDao.findAllByAccount(account)
            }

            // Voor elke badge een view maken en toevoegen aan de FlexboxLayout.
            badges.forEach { badge ->
                val view = LayoutInflater.from(requireContext()).inflate(R.layout.list_item_profile_page_badge, profileBadgesList, false)

                view.findViewById<TextView>(R.id.tv_list_item_profile_page_badge_name).text = badge.name

                profileBadgesList.addView(view)
            }

            // Als er geen badges zijn, toon dan een tekst die dat aangeeft.
            if (badges.isEmpty()) {
                noBadgesTextView.visibility = View.VISIBLE
            }

            // Spinner verbergen als de badges zijn geladen.
            badgesLoadingSpinner.visibility = View.GONE
        }
    }

    private fun loadEventRegistrations(account: Account) {
        // Event registraties ophalen en in een lijst weergeven
        lifecycleScope.launch {
            val eventRegistrations: List<EventRegistration> = withContext(Dispatchers.IO) {
                EventRegistrationDao.findAllByAccount(account)
            }

            // Adapter instellen.
            eventRegistrationList.adapter = EventRegistrationAdapter(requireContext(), eventRegistrations)

            // Als er geen event registraties zijn, toon dan een tekst die dat aangeeft.
            if (eventRegistrations.isEmpty()) {
                noEventRegistrationsTextView.visibility = View.VISIBLE
            }

            // Spinner verbergen als de event registraties zijn geladen.
            eventRegistrationsLoadingSpinner.visibility = View.GONE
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

