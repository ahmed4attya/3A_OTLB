package com.nebrasapps.otlb.dialogs

import android.app.Activity
import android.content.DialogInterface
import android.graphics.Color
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog

class DialogList(private val baseActivity: Activity) {
    private val builder = AlertDialog.Builder(baseActivity)
    private var strings: List<String>? = null
    private val listView = ListView(baseActivity)
    private var colorID = Color.BLACK
    private var dialog: AlertDialog? = null

    init {
        val simpleListAdapter = SimpleListAdapter()
        listView.adapter = simpleListAdapter
        builder.setView(listView)
    }

    fun setList(modelList: List<String>) {
        strings = modelList
    }

    fun show() {
        dialog = builder.create()
        dialog?.show()

        dialog?.getButton(AlertDialog.BUTTON_POSITIVE)?.let { positiveButton ->
            val positiveButtonLL = positiveButton.layoutParams as LinearLayout.LayoutParams
            positiveButtonLL.gravity = Gravity.CENTER_VERTICAL
            positiveButtonLL.width = ViewGroup.LayoutParams.MATCH_PARENT
            positiveButton.layoutParams = positiveButtonLL
        }
    }

    fun dismiss() {
        dialog?.dismiss()
    }

    fun setPositiveButton(text: CharSequence, listener: DialogInterface.OnClickListener?) {
        val spannableString = SpannableString(text)
        spannableString.setSpan(ForegroundColorSpan(Color.BLUE), 0, text.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

        val actualListener = listener ?: DialogInterface.OnClickListener { dialogInterface, _ ->
            dialogInterface.cancel()
        }

        builder.setPositiveButton(spannableString, actualListener)
    }

    fun setListItemColor(color: Int) {
        colorID = color
    }

    fun setOnItemClickListener(listener: AdapterView.OnItemClickListener) {
        listView.setOnItemClickListener(listener)
    }

    inner class SimpleListAdapter : BaseAdapter() {
        override fun getCount(): Int = strings?.size ?: 0

        override fun getItem(i: Int): String = strings?.get(i) ?: ""

        override fun getItemId(i: Int): Long = 0

        override fun getView(i: Int, view: View?, viewGroup: ViewGroup?): View {
            return TextView(baseActivity).apply {
                setPadding(10, 10, 10, 10)
                setTextColor(colorID)
                text = strings?.get(i)
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }
    }
}
