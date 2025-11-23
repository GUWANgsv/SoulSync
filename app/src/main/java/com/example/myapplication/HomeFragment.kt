package com.example.myapplication
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private lateinit var preferenceManager: PreferenceManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        preferenceManager = PreferenceManager(requireContext())

        setupWelcomeMessage(view)
        setupStatistics(view)
        setupQuickActions(view)

        return view
    }

    private fun setupWelcomeMessage(view: View) {
        val welcomeText = view.findViewById<TextView>(R.id.welcomeText)
        val dateText = view.findViewById<TextView>(R.id.dateText)

        val userName = preferenceManager.getUserName()
        val greeting = getGreeting()
        welcomeText.text = "$greeting, $userName!"

        val dateFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
        dateText.text = dateFormat.format(Date())
    }

    private fun getGreeting(): String {
        val calendar = Calendar.getInstance()
        return when (calendar.get(Calendar.HOUR_OF_DAY)) {
            in 0..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    private fun setupStatistics(view: View) {
        val habitsCount = view.findViewById<TextView>(R.id.habitsCountText)
        val moodsCount = view.findViewById<TextView>(R.id.moodsCountText)
        val streakCount = view.findViewById<TextView>(R.id.streakCountText)

        val habits = preferenceManager.getHabits()
        val moods = preferenceManager.getMoodEntries()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val completedToday = habits.count { it.completedDates.contains(today) }
        habitsCount.text = "$completedToday/${habits.size}"

        moodsCount.text = moods.size.toString()

        // Calculate streak
        var streak = 0
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        while (true) {
            val date = dateFormat.format(calendar.time)
            val hasCompletedHabits = habits.any { it.completedDates.contains(date) }
            if (hasCompletedHabits) {
                streak++
                calendar.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }

        streakCount.text = "$streak days"
    }

    private fun setupQuickActions(view: View) {
        val habitsCard = view.findViewById<CardView>(R.id.quickHabitsCard)
        val moodCard = view.findViewById<CardView>(R.id.quickMoodCard)
        val analyticsCard = view.findViewById<CardView>(R.id.quickAnalyticsCard)
        val settingsCard = view.findViewById<CardView>(R.id.quickSettingsCard)

        habitsCard.setOnClickListener { navigateToFragment(HabitsFragment(), R.id.nav_habits) }
        moodCard.setOnClickListener { navigateToFragment(MoodFragment(), R.id.nav_mood) }
        analyticsCard.setOnClickListener { navigateToFragment(AnalyticsFragment(), R.id.nav_analytics) }
        settingsCard.setOnClickListener { navigateToFragment(SettingsFragment(), R.id.nav_settings) }
    }

    private fun navigateToFragment(fragment: Fragment, navId: Int) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()

        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = navId
    }
}