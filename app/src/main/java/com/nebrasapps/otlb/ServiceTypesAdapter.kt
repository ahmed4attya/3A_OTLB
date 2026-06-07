package com.nebrasapps.otlb

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nebrasapps.otlb.pojo.Services

class ServiceTypesAdapter(private val context: Context, private val serviceTypesList: List<Services>) :
    RecyclerView.Adapter<ServiceTypesAdapter.ViewHolder>() {

    var selectedItem = -1
    var selected = false
    private var mAdapterListener: OnItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.service_row_item, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = serviceTypesList[position]
        holder.type.text = item.typeName

        if (selectedItem == position) {
            holder.typeImg.setImageResource(item.selectedImg)
            holder.typeImg.alpha = 1f
        } else {
            holder.typeImg.setImageResource(item.image)
            holder.typeImg.alpha = 0.4f
        }

        holder.mainLay.setOnClickListener {
            if (!selected) {
                selectedItem = if (selectedItem == position) -1 else position
                notifyDataSetChanged()
                mAdapterListener?.OnSelecetd(selectedItem, item.typeName)
            }
        }
    }

    override fun getItemCount(): Int = serviceTypesList.size

    class ViewHolder(rowView: View) : RecyclerView.ViewHolder(rowView) {
        val type: TextView = rowView.findViewById(R.id.type)
        val typeImg: ImageView = rowView.findViewById(R.id.type_img)
        val mainLay: View = rowView.findViewById(R.id.main_lay)
    }

    fun setOnItemClickListener(listener: OnItemClickListener) {
        mAdapterListener = listener
    }

    interface OnItemClickListener {
        fun OnSelecetd(pos: Int, type: String)
    }
}
