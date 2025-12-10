package com.example.mindcareapp.ui

import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.NotificationCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mindcareapp.R
import com.example.mindcareapp.adapters.ReminderAdapter
import com.example.mindcareapp.models.Reminder
import com.example.mindcareapp.utils.ReminderStorage
import java.text.SimpleDateFormat
import java.util.*

class ReminderFragment : Fragment() {

    private lateinit var rvReminders: RecyclerView
    private lateinit var reminderAdapter: ReminderAdapter
    private lateinit var storage: ReminderStorage
    private var reminderList = mutableListOf<Reminder>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_reminder, container, false)

        storage = ReminderStorage(requireContext())
        reminderList = storage.loadReminders()

        if (reminderList.isEmpty()) {
            reminderList.add(Reminder(1, "Take 2 mins to breathe", "10:00 AM", true, R.drawable.ic_reminders))
            reminderList.add(Reminder(2, "Go for a short walk", "12:00 PM", true, R.drawable.ic_walk))
            reminderList.add(Reminder(3, "Drink a glass of water", "02:00 PM", false, R.drawable.ic_water))
            reminderList.add(Reminder(4, "Stretch for 5 mins", "04:00 PM", false, R.drawable.ic_stretch))
            storage.saveReminders(reminderList)
        }

        rvReminders = view.findViewById(R.id.rvReminders)
        rvReminders.layoutManager = LinearLayoutManager(requireContext())

        // 🔔 Request exact alarm + notification permission before setting alarms
        requestExactAlarmPermission()
        requestNotificationPermission()

        reminderAdapter = ReminderAdapter(
            reminders = reminderList,
            onToggle = { reminder, _ ->
                storage.saveReminders(reminderList)
                Toast.makeText(requireContext(), "Toggled: ${reminder.title}", Toast.LENGTH_SHORT).show()

                try {
                    if (reminder.isEnabled) {
                        setAlarm(reminder)
                        Toast.makeText(requireContext(), "Alarm set for ${reminder.time}", Toast.LENGTH_SHORT).show()
                    } else {
                        cancelAlarm(reminder)
                        Toast.makeText(requireContext(), "Alarm canceled for ${reminder.title}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            onDelete = { reminder, position ->
                cancelAlarm(reminder)
                reminderAdapter.deleteItem(position)
                storage.saveReminders(reminderList)
                Toast.makeText(requireContext(), "Deleted ${reminder.title}", Toast.LENGTH_SHORT).show()
            }
        )

        rvReminders.adapter = reminderAdapter

        view.findViewById<View>(R.id.btnAddReminder).setOnClickListener {
            showAddReminderDialog()
        }

        return view
    }

    // 🔹 Ask user to allow exact alarms (Android 12+)
    private fun requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = requireContext().getSystemService(AlarmManager::class.java)
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
            }
        }
    }

    // 🔹 Ask for POST_NOTIFICATIONS permission (Android 13+)
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (requireContext().checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
    }

    private fun showAddReminderDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_reminder, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etReminderTitle)
        val etTime = dialogView.findViewById<EditText>(R.id.etReminderTime)

        etTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(requireContext(), { _, selectedHour, selectedMinute ->
                val amPm = if (selectedHour >= 12) "PM" else "AM"
                val hour12 = if (selectedHour % 12 == 0) 12 else selectedHour % 12
                etTime.setText(String.format("%02d:%02d %s", hour12, selectedMinute, amPm))
            }, hour, minute, false).show()
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Add Reminder")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val title = etTitle.text.toString().trim()
                val time = etTime.text.toString().trim()

                if (title.isEmpty() || time.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter both title and time", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val newReminder = Reminder(
                    id = reminderList.size + 1,
                    title = title,
                    time = time,
                    isEnabled = false,
                    iconResId = R.drawable.ic_reminders
                )
                reminderList.add(newReminder)
                reminderAdapter.updateData(reminderList)
                storage.saveReminders(reminderList)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ✅ Set alarm safely
    private fun setAlarm(reminder: Reminder) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java)
        intent.putExtra("title", reminder.title)

        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timeInMillis = getTimeInMillis(reminder.time)
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
    }

    private fun cancelAlarm(reminder: Reminder) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun getTimeInMillis(time: String): Long {
        return try {
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val date = sdf.parse(time)
            val calendar = Calendar.getInstance()
            if (date != null) {
                val temp = Calendar.getInstance()
                temp.time = date
                calendar.set(Calendar.HOUR_OF_DAY, temp.get(Calendar.HOUR_OF_DAY))
                calendar.set(Calendar.MINUTE, temp.get(Calendar.MINUTE))
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
            }
            if (calendar.timeInMillis < System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            calendar.timeInMillis
        } catch (e: Exception) {
            e.printStackTrace()
            System.currentTimeMillis() + 60000
        }
    }

    // ✅ Receiver for showing notification
    class AlarmReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val title = intent.getStringExtra("title") ?: "MindCare Reminder"
            val channelId = "reminder_channel"
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(channelId, "Reminders", NotificationManager.IMPORTANCE_HIGH)
                manager.createNotificationChannel(channel)
            }

            val notification = NotificationCompat.Builder(context, channelId)
                .setContentTitle("MindCare Reminder")
                .setContentText(title)
                .setSmallIcon(R.drawable.ic_reminders)
                .setAutoCancel(true)
                .build()

            manager.notify(System.currentTimeMillis().toInt(), notification)
        }
    }
}
