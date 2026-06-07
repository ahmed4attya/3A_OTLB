package com.nebrasapps.otlb.utils

import android.text.format.DateFormat
import java.text.DateFormatSymbols
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

object DateTimeUtil {
    private const val SECOND_MILLIS = 1000
    private const val MINUTE_MILLIS = 60 * SECOND_MILLIS
    private const val HOUR_MILLIS = 60 * MINUTE_MILLIS
    private const val DAY_MILLIS = 24 * HOUR_MILLIS

    fun getMonthName(num: Int): String {
        val months = DateFormatSymbols(Locale.getDefault()).shortMonths
        return if (num !in 0..11) {
            ""
        } else {
            months[num]
        }
    }

    fun convertDateToMonthName(date: String): String {
        val splits = date.split("-")
        return if (splits.size == 3) {
            val day = splits[2]
            val monthNum = splits[1].toInt() - 1
            val year = splits[0]
            "${getMonthName(monthNum)} $day $year"
        } else {
            ""
        }
    }

    fun getDayName(year: Int, month: Int, day: Int): String {
        return try {
            val d = SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH).parse("$day/$month/$year")
            SimpleDateFormat("EEEE", Locale.ENGLISH).format(d ?: Date())
        } catch (e: Exception) {
            ""
        }
    }

    fun getDayDiff(startdate: String, enddate: String): Int {
        return try {
            val dfDate = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
            val d = dfDate.parse(enddate)
            val d1 = dfDate.parse(startdate)
            if (d != null && d1 != null) {
                ((d.time - d1.time) / (1000 * 60 * 60 * 24)).toInt()
            } else 0
        } catch (e: Exception) {
            0
        }
    }

    fun getTimeDiff(startdate: String, enddate: String): Int {
        return try {
            val dfDate = SimpleDateFormat("hh:mm:ss", Locale.ENGLISH)
            val d = dfDate.parse(enddate)
            val d1 = dfDate.parse(startdate)
            if (d != null && d1 != null) {
                ((d.time - d1.time) / (1000 * 60 * 60)).toInt()
            } else 0
        } catch (e: Exception) {
            0
        }
    }

    fun getHourDiff(startdate: String, enddate: String): Int {
        return try {
            val dfDate = SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.ENGLISH)
            val d = dfDate.parse(enddate)
            val d1 = dfDate.parse(startdate)
            if (d != null && d1 != null) {
                ((d.time - d1.time) / (1000 * 60 * 60)).toInt()
            } else 0
        } catch (e: Exception) {
            0
        }
    }

    fun checkDates(startdate: String, enddate: String): Boolean {
        return try {
            val dfDate = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
            val d = dfDate.parse(enddate)
            val d1 = dfDate.parse(startdate)
            d == d1
        } catch (e: Exception) {
            false
        }
    }

    fun parseTime(time: String): String {
        return try {
            val sdf = SimpleDateFormat("hh:mm:ss", Locale.ENGLISH)
            val sdfs = SimpleDateFormat("hh:mm", Locale.ENGLISH)
            val dt = sdf.parse(time)
            if (dt != null) sdfs.format(dt) else ""
        } catch (e: ParseException) {
            ""
        }
    }

    fun parseNotificationTime(time: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.ENGLISH)
            val sdfs = SimpleDateFormat("hh:mm aa", Locale.ENGLISH)
            val dt = sdf.parse(time)
            if (dt != null) sdfs.format(dt) else ""
        } catch (e: ParseException) {
            ""
        }
    }

    fun validEndDate(startDate: String, endDate: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
            val start = sdf.parse(startDate)
            val end = sdf.parse(endDate)
            if (start != null && end != null) {
                end.after(start) || start == end
            } else false
        } catch (e: ParseException) {
            false
        }
    }

    fun validStartDate(startDate: String, endDate: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
            val start = sdf.parse(startDate)
            val end = sdf.parse(endDate)
            if (start != null && end != null) {
                start.before(end) || start == end
            } else false
        } catch (e: ParseException) {
            false
        }
    }

    fun validateTime(starttime: String, endtime: String): Boolean {
        return try {
            val dfDate = SimpleDateFormat("hh:mm:ss", Locale.ENGLISH)
            val time1 = dfDate.parse(endtime)
            val time2 = dfDate.parse(starttime)
            if (time1 != null && time2 != null) {
                time2 <= time1
            } else false
        } catch (e: ParseException) {
            false
        }
    }

    fun checkDateTime(startdate: String): Boolean {
        return try {
            val dfDate = SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.ENGLISH)
            val d = dfDate.parse(startdate)
            val today = dfDate.format(Calendar.getInstance(Locale.ENGLISH).time)
            val d1 = dfDate.parse(today)
            if (d != null && d1 != null) {
                d1.before(d) || d == d1
            } else false
        } catch (e: Exception) {
            false
        }
    }

    fun parseStringtoDate(startdate: String): Date? {
        return try {
            SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse(startdate)
        } catch (e: Exception) {
            null
        }
    }

    fun checkTimestamp(startdate: String, enddate: String): Boolean {
        return try {
            val dfDate = SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.ENGLISH)
            val d = dfDate.parse(enddate)
            val d1 = dfDate.parse(startdate)
            if (d != null && d1 != null) {
                d1.before(d)
            } else false
        } catch (e: Exception) {
            false
        }
    }

    fun getFormattedDate(date: String): String {
        return try {
            val dateval = date.split("-")
            val timeval = dateval[2].split(" ")
            val smsTime = Calendar.getInstance().apply {
                set(Integer.parseInt(dateval[0]), Integer.parseInt(dateval[1]) - 1, Integer.parseInt(timeval[0]), 0, 0, 0)
            }
            val now = Calendar.getInstance()
            val dateTimeFormatString = "EE, MMMM d"
            if (now.get(Calendar.DATE) == smsTime.get(Calendar.DATE)) {
                "اليوم "
            } else if (now.get(Calendar.DATE) - smsTime.get(Calendar.DATE) == 1) {
                "أمس "
            } else if (now.get(Calendar.YEAR) == smsTime.get(Calendar.YEAR)) {
                DateFormat.format(dateTimeFormatString, smsTime).toString()
            } else {
                DateFormat.format("MMMM dd yyyy", smsTime).toString()
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getFormattedDateTime(date: String): String {
        return try {
            val dateval = date.split("-")
            val timeval = dateval[2].split(" ")
            val smsTime = Calendar.getInstance().apply {
                set(Integer.parseInt(dateval[0]), Integer.parseInt(dateval[1]) - 1, Integer.parseInt(timeval[0]), 0, 0, 0)
            }
            val now = Calendar.getInstance()
            val dateTimeFormatString = "EE, MMMM d"
            if (now.get(Calendar.DATE) == smsTime.get(Calendar.DATE)) {
                "Today "
            } else if (now.get(Calendar.DATE) - smsTime.get(Calendar.DATE) == 1) {
                "Yesterday "
            } else if (now.get(Calendar.YEAR) == smsTime.get(Calendar.YEAR)) {
                DateFormat.format(dateTimeFormatString, smsTime).toString()
            } else {
                DateFormat.format("MMMM dd yyyy", smsTime).toString()
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getDateInMillis(srcDate: String): Long {
        return try {
            val date = SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.ENGLISH).parse(srcDate)
            date?.time ?: 0L
        } catch (e: ParseException) {
            0L
        }
    }

    fun getDateCurrentTimeZone(date: String): String {
        return try {
            val sourceFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss").apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = sourceFormat.parse(date)
            if (parsed != null) {
                val destFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss").apply {
                    timeZone = TimeZone.getDefault()
                }
                destFormat.format(parsed)
            } else ""
        } catch (e: Exception) {
            ""
        }
    }
}
