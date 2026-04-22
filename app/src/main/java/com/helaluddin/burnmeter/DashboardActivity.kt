package com.helaluddin.burnmeter

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.helaluddin.burnmeter.databinding.ActivityDashboardBinding

@Suppress("DEPRECATION")
class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding
    private val activities = mapOf(
        "Running (8 km/h)" to 8.3,
        "Cycling (Moderate)" to 7.5,
        "Swimming (Laps)" to 8.0,
        "Walking (Fast)" to 4.5,
        "Yoga" to 3.0,
        "Gym (General)" to 5.5
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupActivitySpinner()
        initListeners()
    }

    private fun setupActivitySpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            activities.keys.toList()
        )
        binding.spinnerActivity.adapter = adapter
    }

    private fun initListeners() {
        binding.apply {

            btnSettings.setOnClickListener {
                startActivity(Intent(this@DashboardActivity, SettingsActivity::class.java))
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }

            // Calculate Button
            btnCalculate.setOnClickListener {
                val weightStr = etWeight.text.toString()
                val timeStr = etTime.text.toString()

                if (weightStr.isNotEmpty() && timeStr.isNotEmpty()) {
                    calculateCalories(
                        weightStr.toDouble(),
                        timeStr.toDouble(),
                        spinnerActivity.selectedItem.toString()
                    )
                } else {
                    Toast.makeText(this@DashboardActivity, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            }

            btnReset.setOnClickListener {
                resetFields()
            }
        }
    }

    @SuppressLint("DefaultLocale", "SetTextI18n")
    private fun calculateCalories(weight: Double, time: Double, activityName: String) {
        val met = activities[activityName] ?: 1.0

        val caloriesBurned = (met * weight * time) / 60

        showResults(caloriesBurned.toInt())
    }

    @SuppressLint("SetTextI18n")
    private fun showResults(calories: Int) {
        binding.apply {
            layoutResult.visibility = View.VISIBLE
            layoutResult.alpha = 0f
            layoutResult.translationY = 100f
            layoutResult.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(600)
                .start()

            tvCalorieValue.text = calories.toString()

            tvMotivation.text = when {
                calories > 500 -> "Incredible work! You are a beast."
                calories > 200 -> "Great job! Keep pushing."
                else -> "Every bit counts! Stay active."
            }
        }
    }

    private fun resetFields() {
        binding.apply {
            etWeight.text?.clear()
            etTime.text?.clear()
            layoutResult.visibility = View.GONE
            spinnerActivity.setSelection(0)
            Toast.makeText(this@DashboardActivity, "Cleared", Toast.LENGTH_SHORT).show()
        }
    }
}