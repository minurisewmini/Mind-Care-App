package com.example.mindcareapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mindcareapp.R

class SettingsFragement : Fragment() { // ✅ Corrected class name (fixed typo)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        // 🔙 Back button → Go back to Dashboard
        btnBack.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DashboardFragment())
                .addToBackStack(null)
                .commit()
        }

        // 🚪 Logout button
        btnLogout.setOnClickListener {
            Toast.makeText(requireContext(), "Logged Out", Toast.LENGTH_SHORT).show()
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DashboardFragment())
                .commit()
        }

        // ⚙️ Explicitly assign titles for each setting row
        val settingsList = listOf(
            Pair(R.id.rowProfile, "Profile"),
            Pair(R.id.rowNotifications, "Notifications"),
            Pair(R.id.rowSecurity, "Security"),
            Pair(R.id.rowSubscription, "Subscription"),
            Pair(R.id.rowHelpCenter, "Help Center"),
            Pair(R.id.rowContactUs, "Contact Us"),
            Pair(R.id.rowTerms, "Terms of Service"),
            Pair(R.id.rowPrivacy, "Privacy Policy")
        )

        for ((id, title) in settingsList) {
            val row = view.findViewById<View>(id)
            val textView = row?.findViewById<TextView>(R.id.tvSettingTitle)
            textView?.text = title

            // Row click listener
            row?.setOnClickListener {
                Toast.makeText(requireContext(), "$title clicked", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        requireActivity().findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
    }

    override fun onPause() {
        super.onPause()
        requireActivity().findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE
    }
}
