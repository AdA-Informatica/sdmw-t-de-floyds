package com.jensboris.sdmw.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.jensboris.sdmw.R
import com.jensboris.sdmw.fragment.EventsFragment
import com.jensboris.sdmw.fragment.HomeFragment
import com.jensboris.sdmw.fragment.ProfileFragment

class MainActivity : AppCompatActivity() {

    private lateinit var navigationMenu: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        navigationMenu = findViewById(R.id.navigation_menu)

        // Stel een listener in voor het navigatiemenu om te reageren op item selecties.
        navigationMenu.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_menu_item_home -> {
                    switchFragment(HomeFragment())
                    true
                }

                R.id.navigation_menu_item_events -> {
                    switchFragment(EventsFragment())
                    true
                }

                R.id.navigation_menu_item_profile -> {
                    switchFragment(ProfileFragment())
                    true
                }

                else -> false
            }
        }

        // Als er geen opgeslagen staat is, stel dan de home fragment in als standaard fragment.
        if (savedInstanceState == null) {
            navigationMenu.selectedItemId = R.id.navigation_menu_item_home
        }

    }

    private fun switchFragment(fragment: androidx.fragment.app.Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container_view, fragment)
            .commit()
    }

}