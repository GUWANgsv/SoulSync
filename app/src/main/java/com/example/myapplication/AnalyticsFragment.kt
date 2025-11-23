package com.example.myapplication

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.*
class AnalyticsFragment : Fragment() {

    private lateinit var preferenceManager: PreferenceManager
    private lateinit var lineChart: LineChart

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_analytics, container, false)

        preferenceManager = PreferenceManager(requireContext())
        lineChart = view.findViewById(R.id.moodChart)

        setupChart()
        loadMoodData()

        return view
    }

    private fun setupChart() {
        lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setDrawGridBackground(false)
            legend.isEnabled = true

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.DKGRAY
            }

            axisLeft.apply {
                setDrawGridLines(true)
                textColor = Color.DKGRAY
                axisMinimum = 0f
                axisMaximum = 8f
            }

            axisRight.isEnabled = false
        }
    }

    private fun loadMoodData() {
        val moodEntries = preferenceManager.getMoodEntries()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()

        val last7Days = mutableListOf<String>()
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            last7Days.add(dateFormat.format(calendar.time))
        }

        val moodScores = mapOf(
            "Happy" to 7f, "Confident" to 6f, "Grateful" to 7f, "Calm" to 5f,
            "Tired" to 3f, "Anxious" to 2f, "Sad" to 1f, "Angry" to 1f
        )

        val entries = mutableListOf<Entry>()
        last7Days.forEachIndexed { index, date ->
            val dayMoods = moodEntries.filter { it.date == date }
            val avgScore = if (dayMoods.isNotEmpty()) {
                dayMoods.mapNotNull { moodScores[it.moodName] }.average().toFloat()
            } else {
                4f
            }
            entries.add(Entry(index.toFloat(), avgScore))
        }

        val dataSet = LineDataSet(entries, "Mood Trend").apply {
            color = Color.parseColor("#6366F1")
            setCircleColor(Color.parseColor("#EC4899"))
            circleRadius = 5f
            lineWidth = 3f
            setDrawValues(false)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillColor = Color.parseColor("#6366F1")
            fillAlpha = 50
        }

        lineChart.data = LineData(dataSet)
        lineChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val df = SimpleDateFormat("MMM dd", Locale.getDefault())
                val cal = Calendar.getInstance()
                cal.time = Date()
                cal.add(Calendar.DAY_OF_YEAR, -(6 - value.toInt()))
                return df.format(cal.time)
            }
        }
        lineChart.invalidate()
    }
}