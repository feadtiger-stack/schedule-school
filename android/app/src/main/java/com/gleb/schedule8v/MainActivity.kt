package com.gleb.schedule8v

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Calendar

class MainActivity : Activity() {

    override fun onResume() {
        super.onResume()
        ScheduleWidgetProvider.updateAllWidgets(this)
        ScheduleWidgetProvider.scheduleNextMinuteTick(this)
        renderUi()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderUi()
    }

    private fun renderUi() {
        val config = ScheduleData.load(this)
        val state = ScheduleData.computeState(this)
        val dp = resources.displayMetrics.density
        fun Int.dp(): Int = (this * dp).toInt()

        val root = ScrollView(this).apply { setBackgroundColor(Color.parseColor("#0D1017")) }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16.dp(), 20.dp(), 16.dp(), 28.dp())
        }
        root.addView(container)

        container.addView(TextView(this).apply {
            text = "Расписание • ${config.className}"
            textSize = 24f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        })

        container.addView(TextView(this).apply {
            text = "${state.statusPill} • Следующий: ${state.nextSubject} (${state.nextTime})"
            textSize = 13f
            setTextColor(Color.parseColor("#8EA8DC"))
            setPadding(0, 4.dp(), 0, 14.dp())
        })

        // Two dedicated editor windows: Lessons & Bells
        val btnRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }

        val lessonsBtn = Button(this).apply {
            text = "Мои уроки"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#3B73F6"))
                cornerRadius = 14.dp().toFloat()
            }
            setOnClickListener { startActivity(Intent(this@MainActivity, LessonsEditorActivity::class.java)) }
        }
        val bellsBtn = Button(this).apply {
            text = "Звонки"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#242D42"))
                setStroke(1.dp(), Color.parseColor("#3B73F6"))
                cornerRadius = 14.dp().toFloat()
            }
            setOnClickListener { startActivity(Intent(this@MainActivity, BellsEditorActivity::class.java)) }
        }

        btnRow.addView(lessonsBtn, LinearLayout.LayoutParams(0, 46.dp(), 1f).apply { marginEnd = 6.dp() })
        btnRow.addView(bellsBtn, LinearLayout.LayoutParams(0, 46.dp(), 1f).apply { marginStart = 6.dp() })
        container.addView(btnRow, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = 16.dp() })

        val todayDow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        for (day in ScheduleData.weekDays) {
            val slots = ScheduleData.getLessonsForDay(config, day)
            if (day == Calendar.SUNDAY && slots.isEmpty()) continue
            val isToday = (day == todayDow)

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14.dp(), 12.dp(), 14.dp(), 12.dp())
                background = GradientDrawable().apply {
                    setColor(Color.parseColor(if (isToday) "#17243D" else "#151922"))
                    setStroke(1.dp(), Color.parseColor(if (isToday) "#3B73F6" else "#242B3A"))
                    cornerRadius = 18.dp().toFloat()
                }
            }

            card.addView(TextView(this).apply {
                text = if (isToday) "${ScheduleData.getDayName(day)} (Сегодня)" else ScheduleData.getDayName(day)
                textSize = 16f
                setTextColor(Color.parseColor(if (isToday) "#7DA6FF" else "#DCE4F2"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, 8.dp())
            })

            if (slots.isEmpty()) {
                card.addView(TextView(this).apply {
                    text = "Выходной / нет уроков"
                    textSize = 13f
                    setTextColor(Color.parseColor("#7D889E"))
                })
            } else {
                for (slot in slots) {
                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(0, 4.dp(), 0, 4.dp())
                    }
                    row.addView(TextView(this).apply {
                        text = "${slot.number}. ${slot.displayTitle()}"
                        textSize = 14f
                        setTextColor(Color.parseColor("#F0F4FA"))
                    }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

                    row.addView(TextView(this).apply {
                        text = "${slot.startFormatted()}–${slot.endFormatted()}"
                        textSize = 13f
                        setTextColor(Color.parseColor("#9BC0FF"))
                        setTypeface(null, Typeface.BOLD)
                    })
                    card.addView(row)
                }
            }

            container.addView(card, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 12.dp() })
        }

        setContentView(root)
    }
}
