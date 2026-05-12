package com.example.arogyasahayalocal

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.arogyasahayalocal.data.AppRepository
import com.example.arogyasahayalocal.data.entity.HealthCamp
import com.example.arogyasahayalocal.data.entity.MedicineIntakeHistory
import com.example.arogyasahayalocal.data.entity.MedicineReminder
import com.example.arogyasahayalocal.data.entity.PatientProfile
import com.example.arogyasahayalocal.data.entity.VitalLog
import com.example.arogyasahayalocal.util.NotificationHelper
import com.example.arogyasahayalocal.util.ReminderScheduler
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var repository: AppRepository
    private lateinit var content: LinearLayout
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    private val shortDateFormat = SimpleDateFormat("dd/MM", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = AppRepository(this)
        NotificationHelper.createChannels(this)
        askNotificationPermission()
        buildShell()
        showProfile()
    }

    private fun buildShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(color(R.color.screen_background))
        }

        root.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradientBackground(color(R.color.primary_dark), color(R.color.primary), 0)
            setPadding(dp(20), dp(24), dp(20), dp(20))

            addView(TextView(this@MainActivity).apply {
                text = "Arogya-Sahaya Local"
                setTextColor(Color.WHITE)
                textSize = 32f
                setTypeface(null, Typeface.BOLD)
                setShadowLayer(8f, 0f, 3f, Color.argb(90, 0, 0, 0))
            })
            addView(View(this@MainActivity).apply {
                background = roundedBackground(color(R.color.accent), 2)
                layoutParams = LinearLayout.LayoutParams(dp(86), dp(5)).apply {
                    setMargins(0, dp(12), 0, 0)
                }
            })
        })

        val nav = LinearLayout(this).apply {
            setPadding(dp(12), dp(12), dp(12), dp(10))
            gravity = Gravity.CENTER_VERTICAL
            addView(navButton("Profile") { showProfile() })
            addView(navButton("Pills") { showReminders() })
            addView(navButton("ASHA") { showCamps() })
            addView(navButton("Vitals") { showVitals() })
            addView(navButton("SOS") { showEmergency() })
        }
        root.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(nav)
        })

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(4), dp(18), dp(28))
        }
        root.addView(ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))

        setContentView(root)
    }

    private fun showProfile() {
        resetContent("Medical Profile")
        content.addView(body("Save the basic patient details that ASHA workers or family members may need during visits."))

        val name = input("Patient name", InputType.TYPE_CLASS_TEXT)
        val age = input("Age", InputType.TYPE_CLASS_NUMBER)
        val conditions = input("Chronic conditions, e.g. diabetes, high BP", InputType.TYPE_CLASS_TEXT)
        val contact = input("Emergency contact number", InputType.TYPE_CLASS_PHONE)

        content.addView(formCard(name, age, conditions, contact, actionButton("Save profile").apply {
            setOnClickListener {
                val profile = PatientProfile(
                    name = text(name),
                    age = number(age),
                    chronicConditions = text(conditions),
                    emergencyContact = text(contact)
                )
                repository.saveProfile(profile) { toast("Profile saved locally") }
            }
        }))

        repository.getProfile { profile ->
            if (profile != null) {
                name.setText(profile.name)
                age.setText(if (profile.age == 0) "" else profile.age.toString())
                conditions.setText(profile.chronicConditions)
                contact.setText(profile.emergencyContact)
            }
        }
        addFooterSignature()
    }

    private fun showReminders() {
        resetContent("Pill Reminder")
        content.addView(body("Add medicine, dosage and intake time. The app schedules a daily local reminder."))

        val medicineName = input("Medicine name", InputType.TYPE_CLASS_TEXT)
        val dosage = input("Dosage, e.g. 1 tablet after food", InputType.TYPE_CLASS_TEXT)
        val timeSpinner = Spinner(this).apply {
            val times = arrayOf("Morning - 08:00", "Afternoon - 14:00", "Night - 20:00")
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, times)
            background = roundedBackground(color(R.color.surface), 8, color(R.color.surface_stroke), 1)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }

        val addButton = actionButton("Add medicine reminder").apply {
            setOnClickListener {
                if (text(medicineName).isEmpty() || text(dosage).isEmpty()) {
                    toast("Enter medicine name and dosage")
                    return@setOnClickListener
                }

                val selected = timeSpinner.selectedItemPosition
                val reminder = MedicineReminder(
                    medicineName = text(medicineName),
                    dosage = text(dosage),
                    timeLabel = when (selected) {
                        0 -> "Morning"
                        1 -> "Afternoon"
                        else -> "Night"
                    },
                    hourOfDay = when (selected) {
                        0 -> 8
                        1 -> 14
                        else -> 20
                    },
                    minute = 0
                )

                repository.addReminder(reminder) { saved ->
                    ReminderScheduler.scheduleDaily(this@MainActivity, saved)
                    askExactAlarmAccessIfNeeded()
                    toast("Reminder scheduled")
                    medicineName.setText("")
                    dosage.setText("")
                    showReminders()
                }
            }
        }

        content.addView(formCard(
            medicineName,
            dosage,
            sectionLabel("Reminder time"),
            timeSpinner,
            addButton
        ))

        content.addView(sectionLabel("Active reminders"))
        val list = listContainer()
        content.addView(list)
        content.addView(sectionLabel("Medicine intake history"))
        val historyList = listContainer()
        content.addView(historyList)
        loadReminderList(list, historyList)
        loadMedicineHistory(historyList)
        addFooterSignature()
    }

    private fun loadReminderList(list: LinearLayout, historyList: LinearLayout? = null) {
        list.removeAllViews()
        repository.getReminders { reminders ->
            if (reminders.isEmpty()) {
                list.addView(emptyState("No reminders added yet."))
                return@getReminders
            }

            reminders.forEach { reminder ->
                list.addView(card().apply {
                    addView(titleText("${reminder.medicineName} - ${reminder.dosage}"))
                    addView(body("${reminder.timeLabel} at ${two(reminder.hourOfDay)}:${two(reminder.minute)}"))
                    addView(LinearLayout(this@MainActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        addView(pillButton("Taken", color(R.color.success_soft), color(R.color.success)).apply {
                            setOnClickListener {
                                repository.recordMedicineIntake(reminder, "Taken") {
                                    toast("Marked as taken")
                                    historyList?.let { loadMedicineHistory(it) }
                                }
                            }
                        })
                        addView(pillButton("Missed", color(R.color.danger_soft), color(R.color.danger_dark)).apply {
                            setOnClickListener {
                                repository.recordMedicineIntake(reminder, "Missed") {
                                    toast("Marked as missed")
                                    historyList?.let { loadMedicineHistory(it) }
                                }
                            }
                        })
                        addView(pillButton("Remove", color(R.color.primary_soft), color(R.color.primary_dark)).apply {
                            setOnClickListener {
                                ReminderScheduler.cancel(this@MainActivity, reminder.id)
                                repository.removeReminder(reminder.id) {
                                    toast("Reminder removed")
                                    loadReminderList(list, historyList)
                                }
                            }
                        })
                    })
                })
            }
        }
    }

    private fun loadMedicineHistory(container: LinearLayout) {
        container.removeAllViews()
        repository.getMedicineIntakeHistory { history ->
            if (history.isEmpty()) {
                container.addView(emptyState("No medicine intake history yet."))
                return@getMedicineIntakeHistory
            }
            history.forEach { container.addView(intakeHistoryCard(it)) }
        }
    }

    private fun intakeHistoryCard(history: MedicineIntakeHistory): LinearLayout {
        val isTaken = history.status.equals("Taken", ignoreCase = true)
        return card(color(R.color.surface_warm)).apply {
            addView(titleText("${history.medicineName} - ${history.status}").apply {
                setTextColor(if (isTaken) color(R.color.success) else color(R.color.danger_dark))
            })
            addView(body(history.dosage))
            addView(body("${history.scheduledTimeLabel} • ${dateTimeFormat.format(Date(history.recordedAt))}"))
        }
    }

    private fun showCamps() {
        resetContent("ASHA Connect")
        content.addView(body("Student-simulated local health camp dates are stored offline for quick reference."))

        val list = listContainer()
        content.addView(list)
        repository.seedAndGetHealthCamps { camps ->
            list.removeAllViews()
            camps.forEach { camp ->
                list.addView(campCard(camp))
            }
        }
        addFooterSignature()
    }

    private fun campCard(camp: HealthCamp): LinearLayout {
        return card().apply {
            addView(titleText(camp.title))
            addView(body(dateFormat.format(Date(camp.campDate))))
            addView(body(camp.location))
        }
    }

    private fun showVitals() {
        resetContent("Vital Log")
        content.addView(body("Enter daily BP, heart rate and glucose values. The chart shows the last 7 days."))

        val systolic = input("Systolic BP, e.g. 120", InputType.TYPE_CLASS_NUMBER)
        val diastolic = input("Diastolic BP, e.g. 80", InputType.TYPE_CLASS_NUMBER)
        val heartRate = input("Heart rate, e.g. 76", InputType.TYPE_CLASS_NUMBER)
        val glucose = input("Glucose, optional", InputType.TYPE_CLASS_NUMBER)

        val chart = LineChart(this).apply {
            minimumHeight = dp(280)
            background = roundedBackground(color(R.color.surface), 8, color(R.color.surface_stroke), 1)
            setNoDataTextColor(color(R.color.muted_ink))
        }

        content.addView(formCard(
            systolic,
            diastolic,
            heartRate,
            glucose,
            actionButton("Save today's vitals").apply {
                setOnClickListener {
                    if (number(systolic) == 0 || number(diastolic) == 0 || number(heartRate) == 0) {
                        toast("Enter BP and heart rate")
                        return@setOnClickListener
                    }
                    val log = VitalLog(
                        loggedAt = System.currentTimeMillis(),
                        systolicBp = number(systolic),
                        diastolicBp = number(diastolic),
                        heartRate = number(heartRate),
                        glucose = number(glucose)
                    )
                    repository.addVitalLog(log) {
                        toast("Vital log saved")
                        showVitals()
                    }
                }
            }
        ))

        content.addView(sectionLabel("7-day trend"))
        content.addView(chart, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(300)
        ).apply { setMargins(0, dp(6), 0, dp(14)) })

        content.addView(sectionLabel("Recent entries"))
        val entries = listContainer()
        content.addView(entries)
        loadVitals(chart, entries)
        addFooterSignature()
    }

    private fun loadVitals(chart: LineChart, entries: LinearLayout) {
        repository.getSevenDayVitalLogs { logs -> drawChart(chart, logs) }
        repository.getVitalLogs { logs ->
            entries.removeAllViews()
            if (logs.isEmpty()) {
                entries.addView(emptyState("No vital logs yet."))
                return@getVitalLogs
            }

            logs.take(8).forEach { log ->
                val glucoseText = if (log.glucose > 0) "   Glucose: ${log.glucose}" else ""
                entries.addView(card().apply {
                    addView(titleText(dateFormat.format(Date(log.loggedAt))))
                    addView(body("BP: ${log.systolicBp}/${log.diastolicBp}   HR: ${log.heartRate}$glucoseText"))
                })
            }
        }
    }

    private fun drawChart(chart: LineChart, logs: List<VitalLog>) {
        if (logs.isEmpty()) {
            chart.clear()
            chart.description = Description().apply { text = "Add vitals to see the graph" }
            chart.invalidate()
            return
        }

        val bpEntries = ArrayList<Entry>()
        val hrEntries = ArrayList<Entry>()
        val labels = ArrayList<String>()
        logs.forEachIndexed { index, log ->
            bpEntries.add(Entry(index.toFloat(), log.systolicBp.toFloat()))
            hrEntries.add(Entry(index.toFloat(), log.heartRate.toFloat()))
            labels.add(shortDateFormat.format(Date(log.loggedAt)))
        }

        val bp = LineDataSet(bpEntries, "Systolic BP").apply {
            color = this@MainActivity.color(R.color.primary)
            setCircleColor(this@MainActivity.color(R.color.primary))
            lineWidth = 3f
            circleRadius = 5f
            valueTextSize = 11f
        }
        val hr = LineDataSet(hrEntries, "Heart rate").apply {
            color = this@MainActivity.color(R.color.accent)
            setCircleColor(this@MainActivity.color(R.color.accent))
            lineWidth = 3f
            circleRadius = 5f
            valueTextSize = 11f
        }

        chart.data = LineData(bp, hr)
        chart.description = Description().apply { text = "Last 7 days" }
        chart.axisRight.isEnabled = false
        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart.xAxis.granularity = 1f
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        chart.legend.textSize = 14f
        chart.animateX(400)
        chart.invalidate()
    }

    private fun showEmergency() {
        resetContent("Emergency Mode")
        content.addView(body("Press SOS to simulate contacting the saved emergency number and nearest health worker."))

        val status = body("Ready").apply { gravity = Gravity.CENTER }
        content.addView(Button(this).apply {
            text = "SOS"
            textSize = 42f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            background = gradientBackground(color(R.color.danger_dark), color(R.color.danger), 8)
            elevation = dp(5).toFloat()
            setAllCaps(false)
            setOnClickListener {
                repository.getProfile { profile ->
                    val target = profile?.emergencyContact?.trim()?.takeIf { it.isNotEmpty() } ?: "112"
                    status.text = "Simulated alert sent to $target\nLocation shared with ASHA worker"
                    toast("SOS simulation completed")
                }
            }
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(170)
        ).apply { setMargins(0, dp(24), 0, dp(16)) })
        content.addView(status)
        addFooterSignature()
    }

    private fun resetContent(title: String) {
        content.removeAllViews()
        content.addView(TextView(this).apply {
            text = title
            setTextColor(color(R.color.ink))
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(8), 0, dp(4))
        })
        content.addView(View(this).apply {
            background = roundedBackground(color(R.color.accent), 2)
            layoutParams = LinearLayout.LayoutParams(dp(58), dp(4)).apply {
                setMargins(0, 0, 0, dp(16))
            }
        })
    }

    private fun formCard(vararg views: View): LinearLayout {
        return card().apply {
            views.forEach { addView(it) }
        }
    }

    private fun navButton(text: String, listener: () -> Unit): Button {
        return secondaryButton(text).apply { setOnClickListener { listener() } }
    }

    private fun input(hint: String, inputType: Int): EditText {
        return EditText(this).apply {
            this.hint = hint
            this.inputType = inputType
            textSize = 20f
            minHeight = dp(58)
            setSingleLine(false)
            background = roundedBackground(color(R.color.surface), 8, color(R.color.surface_stroke), 1)
            setPadding(dp(16), dp(8), dp(16), dp(8))
            setTextColor(color(R.color.ink))
            setHintTextColor(color(R.color.muted_ink))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(6), 0, dp(10)) }
        }
    }

    private fun actionButton(text: String): Button {
        return Button(this).apply {
            this.text = text
            textSize = 20f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setAllCaps(false)
            background = gradientBackground(color(R.color.primary_dark), color(R.color.primary), 8)
            elevation = dp(3).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(58)
            ).apply { setMargins(0, dp(12), 0, dp(6)) }
        }
    }

    private fun secondaryButton(text: String): Button {
        return Button(this).apply {
            this.text = text
            textSize = 18f
            setAllCaps(false)
            setTextColor(color(R.color.primary_dark))
            background = roundedBackground(color(R.color.primary_soft), 8, color(R.color.surface_stroke), 1)
            minWidth = dp(88)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(52)
            ).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
        }
    }

    private fun pillButton(text: String, fillColor: Int, textColor: Int): Button {
        return Button(this).apply {
            this.text = text
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setAllCaps(false)
            setTextColor(textColor)
            background = roundedBackground(fillColor, 8, color(R.color.surface_stroke), 1)
            minWidth = dp(84)
            layoutParams = LinearLayout.LayoutParams(
                0,
                dp(50),
                1f
            ).apply { setMargins(dp(3), dp(8), dp(3), 0) }
        }
    }

    private fun sectionLabel(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(color(R.color.primary_dark))
            setPadding(0, dp(16), 0, dp(8))
        }
    }

    private fun titleText(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            setTextColor(color(R.color.ink))
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(3), 0, dp(3))
        }
    }

    private fun body(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            setTextColor(color(R.color.ink))
            textSize = 19f
            setLineSpacing(4f, 1f)
            setPadding(0, dp(5), 0, dp(5))
        }
    }

    private fun emptyState(text: String): TextView {
        return body(text).apply {
            setTextColor(color(R.color.muted_ink))
            gravity = Gravity.CENTER
            background = roundedBackground(color(R.color.surface), 8, color(R.color.surface_stroke), 1)
            setPadding(dp(16), dp(18), dp(16), dp(18))
        }
    }

    private fun listContainer(): LinearLayout {
        return LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    }

    private fun card(fillColor: Int? = null): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = roundedBackground(fillColor ?: color(R.color.surface), 8, color(R.color.surface_stroke), 1)
            elevation = dp(2).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(7), 0, dp(10)) }
        }
    }

    private fun addFooterSignature() {
        content.addView(TextView(this).apply {
            text = "Arogya-Sahaya Local"
            gravity = Gravity.CENTER
            setTextColor(color(R.color.accent_dark))
            textSize = 17f
            setTypeface(Typeface.SERIF, Typeface.BOLD)
            setPadding(0, dp(18), 0, dp(2))
        })
        content.addView(TextView(this).apply {
            text = "Care that stays with the patient"
            gravity = Gravity.CENTER
            setTextColor(color(R.color.muted_ink))
            textSize = 14f
            setTypeface(Typeface.SERIF, Typeface.ITALIC)
            setPadding(0, 0, 0, dp(10))
        })
    }

    private fun statusChip(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            background = roundedBackground(Color.argb(42, 255, 255, 255), 8, color(R.color.accent_soft), 1)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, dp(8), 0) }
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIFICATIONS)
        }
    }

    private fun askExactAlarmAccessIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
            Toast.makeText(this, "Allow exact alarms for medicine reminders.", Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:$packageName")
            }
            try {
                startActivity(intent)
            } catch (_: Exception) {
                startActivity(Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:$packageName")
                ))
            }
        }
    }

    private fun color(resId: Int): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            getColor(resId)
        } else {
            @Suppress("DEPRECATION")
            resources.getColor(resId)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun roundedBackground(
        fillColor: Int,
        radiusDp: Int,
        strokeColor: Int? = null,
        strokeWidthDp: Int = 0
    ): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fillColor)
            cornerRadius = dp(radiusDp).toFloat()
            if (strokeColor != null && strokeWidthDp > 0) {
                setStroke(dp(strokeWidthDp), strokeColor)
            }
        }
    }

    private fun gradientBackground(startColor: Int, endColor: Int, radiusDp: Int): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(startColor, endColor)
        ).apply {
            cornerRadius = dp(radiusDp).toFloat()
        }
    }

    private fun text(editText: EditText): String = editText.text.toString().trim()

    private fun number(editText: EditText, fallback: Int = 0): Int {
        return text(editText).toIntOrNull() ?: fallback
    }

    private fun two(value: Int): String = if (value < 10) "0$value" else value.toString()

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val REQ_NOTIFICATIONS = 1001
    }
}
