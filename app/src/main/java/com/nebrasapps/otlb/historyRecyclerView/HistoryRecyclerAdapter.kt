package com.nebrasapps.otlb.historyRecyclerView

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.nebrasapps.otlb.R
import com.nebrasapps.otlb.pojo.DateItem
import com.nebrasapps.otlb.pojo.GeneralItem
import com.nebrasapps.otlb.pojo.ListItem
import com.nebrasapps.otlb.utils.DateTimeUtil

class HistoryRecyclerAdapter(private val context: Activity, private val consolidatedList: List<ListItem>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun getItemViewType(position: Int): Int {
        return consolidatedList[position].getType()
    }

    override fun getItemCount(): Int = consolidatedList.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            ListItem.TYPE_GENERAL -> GeneralViewHolder(inflater.inflate(R.layout.item_history, parent, false))
            ListItem.TYPE_DATE -> DateViewHolder(inflater.inflate(R.layout.date_layout, parent, false))
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(viewHolder: RecyclerView.ViewHolder, position: Int) {
        when (viewHolder) {
            is GeneralViewHolder -> {
                val generalItem = consolidatedList[position] as GeneralItem
                val item = generalItem.pojoOfJsonArray

                viewHolder.dropTxt.text = item.drop
                viewHolder.pickup.text = item.pickup

                if (item.status.equals("Rejected", ignoreCase = true)) {
                    viewHolder.statusTxt.text = context.getString(R.string.rejected)
                    viewHolder.statusTxt.setTextColor(ContextCompat.getColor(context, R.color.error_clr))
                } else if (item.status.equals("Cancelled", ignoreCase = true)) {
                    viewHolder.statusTxt.text = context.getString(R.string.cancelled)
                    viewHolder.statusTxt.setTextColor(ContextCompat.getColor(context, R.color.cancelled_clr))
                } else {
                    viewHolder.statusTxt.text = context.getString(R.string.accepted)
                    viewHolder.statusTxt.setTextColor(ContextCompat.getColor(context, R.color.accept_clr))
                }

                if (item.time != null) {
                    viewHolder.time.text = item.datetime
                }

                viewHolder.dropLay.visibility = if (item.drop.isEmpty()) View.GONE else View.VISIBLE

                val serviceImg = when (item.service.lowercase()) {
                    "1" -> R.drawable.taxi
                    "4" -> R.drawable.power
                    "5" -> R.drawable.plumbing
                    "8" -> R.drawable.wheel
                    "maintenance" -> R.drawable.home_maintenance
                    "7" -> R.drawable.petrol
                    "2" -> R.drawable.delivery
                    "14" -> R.drawable.water_trucks
                    "3" -> R.drawable.two_trucks
                    "11" -> R.drawable.car_battery
                    "13" -> R.drawable.car_repair
                    "10" -> R.drawable.car_cleaning
                    "12" -> R.drawable.car_unlock
                    "6" -> R.drawable.housekeeper
                    "9" -> R.drawable.oil_change
                    else -> R.drawable.taxi
                }
                viewHolder.service.setImageResource(serviceImg)
            }
            is DateViewHolder -> {
                val dateItem = consolidatedList[position] as DateItem
                viewHolder.title.text = DateTimeUtil.getFormattedDate(dateItem.date)
            }
        }
    }

    class DateViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.section_text)
    }

    class GeneralViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val mainLay: LinearLayout = v.findViewById(R.id.main_lay)
        val pickup: TextView = v.findViewById(R.id.pickup)
        val dropTxt: TextView = v.findViewById(R.id.drop)
        val statusTxt: TextView = v.findViewById(R.id.status)
        val service: ImageView = v.findViewById(R.id.service)
        val time: TextView = v.findViewById(R.id.time)
        val dropLay: RelativeLayout = v.findViewById(R.id.droplay)
    }
}
