package com.example.habittracker

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var habitAdapter: HabitAdapter
    private var isPremium = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        dbHelper = DatabaseHelper(this)
        val rvHabits = findViewById<RecyclerView>(R.id.rvHabits)
        rvHabits.layoutManager = LinearLayoutManager(this)

        habitAdapter = HabitAdapter(dbHelper.getAllHabits().toMutableList()) { habit ->
            // Update streak
            if(habit.isCompleted) {
                habit.streak++
            } else {
                if(habit.streak > 0) habit.streak--
            }
            dbHelper.updateHabit(habit)
            refreshHabits()
        }
        rvHabits.adapter = habitAdapter

        val fabAddHabit = findViewById<FloatingActionButton>(R.id.fabAddHabit)
        fabAddHabit.setOnClickListener {
            if (!isPremium && dbHelper.getHabitsCount() >= 5) {
                // Show premium dialog
                showPremiumDialog()
            } else {
                showAddHabitDialog()
            }
        }

        loadPremiumStatus()
    }

    private fun showAddHabitDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Add a new habit")
        val input = EditText(this)
        builder.setView(input)
        builder.setPositiveButton("Add") { dialog, _ ->
            val habitName = input.text.toString()
            if (habitName.isNotEmpty()) {
                val newHabit = Habit(0, habitName, false, 0)
                val id = dbHelper.addHabit(newHabit)
                habitAdapter.addHabit(Habit(id, habitName, false, 0))
            }
            dialog.dismiss()
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun showPremiumDialog() {
        AlertDialog.Builder(this)
            .setTitle("Premium Feature")
            .setMessage("You have reached the maximum number of habits for free users. Unlock unlimited habits by going premium!")
            .setPositiveButton("Go Premium") { _, _ ->
                startActivity(Intent(this, PremiumFeaturesActivity::class.java))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }


    private fun refreshHabits() {
        habitAdapter.updateHabits(dbHelper.getAllHabits())
    }

    private fun loadPremiumStatus() {
        val sharedPref = getSharedPreferences("HabitTrackerPrefs", Context.MODE_PRIVATE)
        isPremium = sharedPref.getBoolean("isPremium", false)
        invalidateOptionsMenu()
    }

    override fun onResume() {
        super.onResume()
        loadPremiumStatus()
        refreshHabits()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        val premiumItem = menu?.findItem(R.id.action_premium_stats)
        premiumItem?.isVisible = isPremium
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.action_premium_stats -> {
                // Here you would open your advanced statistics screen
                // For now, just a placeholder toast
                android.widget.Toast.makeText(this, "Advanced Statistics (Premium)", android.widget.Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
