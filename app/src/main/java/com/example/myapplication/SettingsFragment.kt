package com.example.myapplication
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textview.MaterialTextView
class SettingsFragment : Fragment() {

    private lateinit var preferenceManager: PreferenceManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        preferenceManager = PreferenceManager(requireContext())

        val userNameText = view.findViewById<MaterialTextView>(R.id.userNameText)
        val hydrationSwitch = view.findViewById<SwitchMaterial>(R.id.hydrationSwitch)
        val intervalSpinner = view.findViewById<Spinner>(R.id.intervalSpinner)
        val logoutButton = view.findViewById<MaterialButton>(R.id.logoutButton)

        userNameText.text = "Hello, ${preferenceManager.getUserName()}!"

        val intervals = arrayOf("1 minute", "5 minutes", "15 minutes", "30 minutes", "1 hour", "2 hours")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, intervals)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        intervalSpinner.adapter = adapter

        hydrationSwitch.isChecked = preferenceManager.isHydrationEnabled()
        val savedInterval = preferenceManager.getHydrationInterval()
        intervalSpinner.setSelection(when(savedInterval) {
            1 -> 0      // 1 minute
            5 -> 1      // 5 minutes
            15 -> 2     // 15 minutes
            30 -> 3     // 30 minutes
            60 -> 4     // 1 hour
            120 -> 5    // 2 hours
            else -> 0   // default 1 minute
        })

        // Add spinner listener to save interval when changed
        intervalSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val minutes = when(position) {
                    0 -> 1      // 1 minute
                    1 -> 5      // 5 minutes
                    2 -> 15     // 15 minutes
                    3 -> 30     // 30 minutes
                    4 -> 60     // 1 hour
                    5 -> 120    // 2 hours
                    else -> 1   // default 1 minute
                }
                preferenceManager.setHydrationInterval(minutes)

                // If reminders are enabled, reschedule with new interval
                if (preferenceManager.isHydrationEnabled()) {
                    cancelHydrationReminder()
                    scheduleHydrationReminder(minutes)
                    Toast.makeText(requireContext(), "Updated to every $minutes min", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {
                // Do nothing
            }
        }

        hydrationSwitch.setOnCheckedChangeListener { _, isChecked ->
            preferenceManager.setHydrationEnabled(isChecked)
            if (isChecked) {
                val minutes = when(intervalSpinner.selectedItemPosition) {
                    0 -> 1      // 1 minute
                    1 -> 5      // 5 minutes
                    2 -> 15     // 15 minutes
                    3 -> 30     // 30 minutes
                    4 -> 60     // 1 hour
                    5 -> 120    // 2 hours
                    else -> 1   // default 1 minute
                }
                scheduleHydrationReminder(minutes)
                Toast.makeText(requireContext(), "Hydration reminders enabled - Every $minutes min", Toast.LENGTH_SHORT).show()
            } else {
                cancelHydrationReminder()
                Toast.makeText(requireContext(), "Hydration reminders disabled", Toast.LENGTH_SHORT).show()
            }
        }

        logoutButton.setOnClickListener { showLogoutDialog() }

        return view
    }

    private fun scheduleHydrationReminder(intervalMinutes: Int) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = System.currentTimeMillis() + (intervalMinutes * 60 * 1000L)

        alarmManager.cancel(pendingIntent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }

        preferenceManager.setHydrationInterval(intervalMinutes)
    }

    private fun cancelHydrationReminder() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ -> performLogout() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performLogout() {
        cancelHydrationReminder()
        preferenceManager.setLoggedIn(false)
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }
}