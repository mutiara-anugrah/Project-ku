package id.kasku.app.util

import id.kasku.app.data.model.Period
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Dates {
    private val dayFmt = SimpleDateFormat("EEE, dd MMM yyyy", Locale("in", "ID"))
    private val timeFmt = SimpleDateFormat("HH:mm", Locale("in", "ID"))

    fun dayLabel(ms: Long): String = dayFmt.format(Date(ms))
    fun timeLabel(ms: Long): String = timeFmt.format(Date(ms))

    /** Batas [mulai, selesai] untuk periode; null berarti tanpa batas. */
    fun range(period: Period, now: Long = System.currentTimeMillis()): Pair<Long?, Long?> {
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        return when (period) {
            Period.ALL -> null to null
            Period.DAY -> {
                cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.DAY_OF_YEAR, 1)
                start to cal.timeInMillis
            }
            Period.WEEK -> {
                cal.firstDayOfWeek = Calendar.MONDAY
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                val start = cal.timeInMillis
                start to now + 1
            }
            Period.MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1); cal.set(Calendar.HOUR_OF_DAY, 0)
                val start = cal.timeInMillis
                start to now + 1
            }
            Period.YEAR -> {
                cal.set(Calendar.MONTH, Calendar.JANUARY); cal.set(Calendar.DAY_OF_MONTH, 1); cal.set(Calendar.HOUR_OF_DAY, 0)
                val start = cal.timeInMillis
                start to now + 1
            }
        }
    }
}
