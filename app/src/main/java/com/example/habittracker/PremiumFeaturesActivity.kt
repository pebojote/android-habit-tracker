package com.example.habittracker

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PremiumFeaturesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_premium) // You would create a layout for this

        val unlockButton = findViewById<Button>(R.id.btnUnlock) // Assuming a button with this ID
        unlockButton.setOnClickListener {
            // In a real app, you would have purchase logic here.
            // For this example, we just simulate the purchase.
            val sharedPref = getSharedPreferences("HabitTrackerPrefs", Context.MODE_PRIVATE)
            with(sharedPref.edit()) {
                putBoolean("isPremium", true)
                apply()
            }
            Toast.makeText(this, "Premium Features Unlocked!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
