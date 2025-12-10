package com.example.mindcareapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mindcareapp.MainActivity
import com.example.mindcareapp.R
import com.google.android.material.button.MaterialButton

class WelcomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        // Continue button → open MainActivity (which shows DashboardFragment by default)
        val btnContinue = findViewById<MaterialButton>(R.id.btnContinue)
        btnContinue.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish() // Close Welcome screen so user can’t go back
        }
    }
}
