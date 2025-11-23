package com.example.myapplication
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*
class HabitAdapter(
    private val habits: List<Habit>,
    private val onHabitClick: (Habit) -> Unit,
    private val onHabitDelete: (Habit) -> Unit,
    private val onHabitToggle: (Habit, Boolean) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    inner class HabitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val iconText: TextView = view.findViewById(R.id.habitIcon)
        val nameText: TextView = view.findViewById(R.id.habitName)
        val streakText: TextView = view.findViewById(R.id.habitStreak)
        val checkBox: CheckBox = view.findViewById(R.id.habitCheckbox)
        val deleteButton: ImageButton = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        holder.iconText.text = habit.icon
        holder.nameText.text = habit.name
        holder.streakText.text = "${habit.completedDates.size} days completed"
        holder.checkBox.isChecked = habit.completedDates.contains(today)

        holder.itemView.setOnClickListener { onHabitClick(habit) }
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            onHabitToggle(habit, isChecked)
        }
        holder.deleteButton.setOnClickListener { onHabitDelete(habit) }
    }

    override fun getItemCount() = habits.size
}