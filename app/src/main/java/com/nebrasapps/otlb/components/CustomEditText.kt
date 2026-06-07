package com.nebrasapps.otlb.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import android.widget.EditText
import com.nebrasapps.otlb.R

@SuppressLint("AppCompatCustomView")
class CustomEditText(context: Context, attrs: AttributeSet?) : EditText(context, attrs) {
    init {
        try {
            setTypeface(Typeface.createFromAsset(context.assets, context.resources.getString(R.string.fontStyle)))
        } catch (e: Exception) {
            // Handle font loading error
        }
    }
}
