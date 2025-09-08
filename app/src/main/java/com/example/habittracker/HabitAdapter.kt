package com.example.habittracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HabitAdapter(private val habits: MutableList<Habit>, private val onHabitChecked: (Habit) -> Unit) :
    RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val habitName: TextView = itemView.findViewById(R.id.tvHabitName)
        val streak: TextView = itemView.findViewById(R.id.tvStreak)
        val checkBox: CheckBox = itemView.findViewById(R.id.cbHabit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.habitName.text = habit.name
        holder.streak.text = "🔥 ${habit.streak}"
        holder.checkBox.isChecked = habit.isCompleted
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            habit.isCompleted = isChecked
            onHabitChecked(habit)
        }
    }

    override fun getItemCount() = habits.size

    fun addHabit(habit: Habit) {
        habits.add(habit)
        notifyItemInserted(habits.size - 1)
    }

    fun updateHabits(newHabits: List<Habit>){
        habits.clear()
        habits.addAll(newHabits)
        notifyDataSetChanged()
    }
}
