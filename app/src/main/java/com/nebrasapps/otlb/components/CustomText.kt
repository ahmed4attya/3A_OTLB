package com.nebrasapps.otlb.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import android.widget.TextView
import com.nebrasapps.otlb.R

@SuppressLint("AppCompatCustomView")
class CustomText(context: Context, attrs: AttributeSet?) : TextView(context, attrs) {
    init {
        try {
            setTypeface(Typeface.createFromAsset(context.assets, context.resources.getString(R.string.fontStyle)))
        } catch (e: Exception) {
            // Handle font loading error
        }
    }
}
