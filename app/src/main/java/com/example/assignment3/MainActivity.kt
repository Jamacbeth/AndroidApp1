package com.example.assignment3

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.TextView
import android.widget.TimePicker
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var timePicker: TimePicker
    private lateinit var setButton: Button
    private lateinit var cancelButton: Button
    private lateinit var statusText: TextView

    private var alarmTimer: CountDownTimer? = null
    private var alarmSound: MediaPlayer? = null

    companion object {
        private const val PREFS_NAME = "SimpleAlarmPrefs"
        private const val ALARM_HOUR_KEY = "AlarmHour"
        private const val ALARM_MIN_KEY = "AlarmMinute"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timePicker = findViewById(R.id.timePicker)
        setButton = findViewById(R.id.setButton)
        cancelButton = findViewById(R.id.cancelButton)
        statusText = findViewById(R.id.statusText)

        // Temporarily safe version – won’t crash if sound is missing
        try {
            alarmSound = MediaPlayer.create(this, R.raw.alarm_sound)
        } catch (e: Exception) {
            alarmSound = null
        }

        loadSavedAlarm()

        setButton.setOnClickListener {
            setAlarm()
        }

        cancelButton.setOnClickListener {
            cancelAlarm()
        }
    }

    private fun setAlarm() {
        val hour = timePicker.hour
        val minute = timePicker.minute

        saveAlarm(hour, minute)

        val now = System.currentTimeMillis()

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }

        var alarmTime = calendar.timeInMillis

        if (alarmTime <= now) {
            alarmTime += 24 * 60 * 60 * 1000
        }

        val timeUntilAlarm = alarmTime - now

        statusText.text = getString(R.string.alarm_set_for, hour, "%02d".format(minute))

        alarmTimer?.cancel()

        alarmTimer = object : CountDownTimer(timeUntilAlarm, 1000) {
            override fun onTick(millisUntilFinished: Long) {}

            override fun onFinish() {
                statusText.text = getString(R.string.alarm_ringing)
                alarmSound?.start()
            }
        }.start()
    }

    private fun cancelAlarm() {
        alarmTimer?.cancel()
        statusText.text = getString(R.string.alarm_canceled)
    }

    private fun saveAlarm(hour: Int, minute: Int) {
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putInt(ALARM_HOUR_KEY, hour)
            putInt(ALARM_MIN_KEY, minute)
        }
    }

    private fun loadSavedAlarm() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hour = prefs.getInt(ALARM_HOUR_KEY, -1)
        val minute = prefs.getInt(ALARM_MIN_KEY, -1)

        if (hour != -1 && minute != -1) {
            timePicker.hour = hour
            timePicker.minute = minute
            statusText.text = getString(R.string.last_alarm_was, hour, "%02d".format(minute))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        alarmTimer?.cancel()
        alarmSound?.release()
        alarmSound = null
    }
}