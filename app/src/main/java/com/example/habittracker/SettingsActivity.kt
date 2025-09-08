package com.example.habittracker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.google.android.material.switchmaterial.SwitchMaterial
import java.io.File
import java.io.FileWriter
import java.util.concurrent.Executor

class SettingsActivity : AppCompatActivity() {

    private lateinit var executor: Executor
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val btnGoPremium = findViewById<Button>(R.id.btnGoPremium)
        btnGoPremium.setOnClickListener {
            startActivity(Intent(this, PremiumFeaturesActivity::class.java))
        }

        val switchPasscode = findViewById<SwitchMaterial>(R.id.switchPasscode)
        val sharedPref = getSharedPreferences("HabitTrackerPrefs", Context.MODE_PRIVATE)
        switchPasscode.isChecked = sharedPref.getBoolean("isPasscodeEnabled", false)

        executor = ContextCompat.getMainExecutor(this)
        biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    with(sharedPref.edit()) {
                        putBoolean("isPasscodeEnabled", true)
                        apply()
                    }
                    switchPasscode.isChecked = true
                    Toast.makeText(applicationContext, "Biometric lock enabled.", Toast.LENGTH_SHORT).show()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    switchPasscode.isChecked = false
                    Toast.makeText(applicationContext, "Authentication failed.", Toast.LENGTH_SHORT).show()
                }
            })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric login for Habit Tracker")
            .setSubtitle("Log in using your biometric credential")
            .setNegativeButtonText("Use account password")
            .build()

        switchPasscode.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                biometricPrompt.authenticate(promptInfo)
            } else {
                with(sharedPref.edit()) {
                    putBoolean("isPasscodeEnabled", false)
                    apply()
                }
                Toast.makeText(this, "Passcode disabled", Toast.LENGTH_SHORT).show()
            }
        }

        val btnExportData = findViewById<Button>(R.id.btnExportData)
        btnExportData.setOnClickListener {
            exportDatabaseToCSV()
        }

        val btnChangeTheme = findViewById<Button>(R.id.btnChangeTheme)
        btnChangeTheme.setOnClickListener {
            Toast.makeText(this, "Theme customization (Premium)", Toast.LENGTH_SHORT).show()
        }

    }

    private fun exportDatabaseToCSV() {
        val dbHelper = DatabaseHelper(this)
        val file = File(getExternalFilesDir(null), "habits.csv")
        try {
            file.createNewFile()
            val csvWrite = FileWriter(file)
            val habits = dbHelper.getAllHabits()
            csvWrite.append("ID,Name,IsCompleted,Streak\n")
            for (habit in habits) {
                csvWrite.append("${habit.id},${habit.name},${habit.isCompleted},${habit.streak}\n")
            }
            csvWrite.flush()
            csvWrite.close()
            Toast.makeText(this, "Data exported to ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error exporting data.", Toast.LENGTH_SHORT).show()
        }
    }
}
