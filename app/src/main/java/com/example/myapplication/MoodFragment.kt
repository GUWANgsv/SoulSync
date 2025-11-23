package com.example.myapplication

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridLayout
import android.widget.TextView
import androidx.core.view.children
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*
class MoodFragment : Fragment() {

    private lateinit var preferenceManager: PreferenceManager
    private lateinit var moodAdapter: MoodAdapter
    private val moodEntries = mutableListOf<MoodEntry>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mood, container, false)

        preferenceManager = PreferenceManager(requireContext())

        val recyclerView = view.findViewById<RecyclerView>(R.id.moodRecyclerView)
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fabAddMood)

        moodEntries.clear()
        moodEntries.addAll(preferenceManager.getMoodEntries())
        moodEntries.sortByDescending { it.date + it.time }

        moodAdapter = MoodAdapter(moodEntries) { entry -> deleteMoodEntry(entry) }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter= moodAdapter

        fabAdd.setOnClickListener { showMoodDialog() }

        return view
    }

    private fun showMoodDialog() {
        val builder = AlertDialog.Builder(requireContext())
        val dialogView = layoutInflater.inflate(R.layout.dialog_mood_selector, null)
        builder.setView(dialogView)

        val moodGrid = dialogView.findViewById<GridLayout>(R.id.moodGrid)
        val noteInput = dialogView.findViewById<EditText>(R.id.noteInput)

        val moods = listOf(
            "😊" to "Happy", "😔" to "Sad", "😰" to "Anxious", "😌" to "Calm",
            "😡" to "Angry", "😴" to "Tired", "🤗" to "Grateful", "😎" to "Confident"
        )

        var selectedMood: Pair<String, String>? = null

        moods.forEach { mood ->
            val textView = TextView(requireContext()).apply {
                text = mood.first
                textSize = 40f
                setPadding(20, 20, 20, 20)
                setOnClickListener {
                    selectedMood = mood
                    alpha = 1f
                    moodGrid.children.forEach { child ->
                        if (child != this) (child as? TextView)?.alpha = 0.4f
                    }
                }
            }
            moodGrid.addView(textView)
        }

        builder.setPositiveButton("Save") { _, _ ->
            selectedMood?.let { mood ->
                addMoodEntry(mood.first, mood.second, noteInput.text.toString())
            }
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun addMoodEntry(emoji: String, moodName: String, note: String) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val now = Date()

        val entry = MoodEntry(
            id = UUID.randomUUID().toString(),
            emoji = emoji,
            moodName = moodName,
            date = dateFormat.format(now),
            time = timeFormat.format(now),
            note = note
        )

        moodEntries.add(0, entry)
        moodAdapter.notifyItemInserted(0)
        preferenceManager.saveMoodEntries(moodEntries)
    }

    private fun deleteMoodEntry(entry: MoodEntry) {
        val position = moodEntries.indexOf(entry)
        moodEntries.remove(entry)
        moodAdapter.notifyItemRemoved(position)
        preferenceManager.saveMoodEntries(moodEntries)
    }
}
