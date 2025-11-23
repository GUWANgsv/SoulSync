package com.example.myapplication
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
class MoodAdapter(
    private val moodEntries: List<MoodEntry>,
    private val onDelete: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    inner class MoodViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val emojiText: TextView = view.findViewById(R.id.moodEmoji)
        val moodNameText: TextView = view.findViewById(R.id.moodName)
        val dateText: TextView = view.findViewById(R.id.moodDate)
        val timeText: TextView = view.findViewById(R.id.moodTime)
        val noteText: TextView = view.findViewById(R.id.moodNote)
        val deleteButton: ImageButton = view.findViewById(R.id.deleteMoodButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val entry = moodEntries[position]

        holder.emojiText.text = entry.emoji
        holder.moodNameText.text = entry.moodName
        holder.dateText.text = entry.date
        holder.timeText.text = entry.time
        holder.noteText.text = entry.note
        holder.noteText.visibility = if (entry.note.isEmpty()) View.GONE else View.VISIBLE

        holder.deleteButton.setOnClickListener { onDelete(entry) }
    }

    override fun getItemCount() = moodEntries.size
}