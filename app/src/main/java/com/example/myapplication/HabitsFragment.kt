package com.example.myapplication
import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

class HabitsFragment : Fragment() {

    private lateinit var preferenceManager: PreferenceManager
    private lateinit var habitAdapter: HabitAdapter
    private val habits = mutableListOf<Habit>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_habits, container, false)

        preferenceManager = PreferenceManager(requireContext())

        val recyclerView = view.findViewById<RecyclerView>(R.id.habitsRecyclerView)
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fabAddHabit)

        habits.clear()
        habits.addAll(preferenceManager.getHabits())

        habitAdapter = HabitAdapter(habits,
            onHabitClick = { habit -> showEditHabitDialog(habit) },
            onHabitDelete = { habit -> deleteHabit(habit) },
            onHabitToggle = { habit, completed -> toggleHabitCompletion(habit, completed) }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = habitAdapter

        fabAdd.setOnClickListener { showAddHabitDialog() }

        return view
    }

    private fun showAddHabitDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Add New Habit")

        val input = EditText(requireContext())
        input.hint = "Enter habit name"
        input.setPadding(50, 30, 50, 30)
        builder.setView(input)

        builder.setPositiveButton("Add") { _, _ ->
            val habitName = input.text.toString().trim()
            if (habitName.isNotEmpty()) {
                addHabit(habitName)
            }
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun addHabit(name: String) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val habit = Habit(
            id = UUID.randomUUID().toString(),
            name = name,
            icon = getRandomIcon(),
            createdDate = dateFormat.format(Date())
        )
        habits.add(habit)
        habitAdapter.notifyItemInserted(habits.size - 1)
        preferenceManager.saveHabits(habits)
    }

    private fun showEditHabitDialog(habit: Habit) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Edit Habit")

        val input = EditText(requireContext())
        input.setText(habit.name)
        input.setPadding(50, 30, 50, 30)
        builder.setView(input)

        builder.setPositiveButton("Update") { _, _ ->
            val newName = input.text.toString().trim()
            if (newName.isNotEmpty()) {
                habit.name = newName
                habitAdapter.notifyDataSetChanged()
                preferenceManager.saveHabits(habits)
            }
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun deleteHabit(habit: Habit) {
        val position = habits.indexOf(habit)
        habits.remove(habit)
        habitAdapter.notifyItemRemoved(position)
        preferenceManager.saveHabits(habits)
    }

    private fun toggleHabitCompletion(habit: Habit, completed: Boolean) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        if (completed) {
            if (!habit.completedDates.contains(today)) {
                habit.completedDates.add(today)
            }
        } else {
            habit.completedDates.remove(today)
        }
        preferenceManager.saveHabits(habits)
    }

    private fun getRandomIcon(): String {
        val icons = listOf("💧", "🧘", "🏃", "📚", "🥗", "😴", "💪", "🎯")
        return icons.random()
    }
}