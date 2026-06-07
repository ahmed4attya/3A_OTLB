package com.nebrasapps.otlb.components

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.animation.DecelerateInterpolator
import android.widget.Scroller
import androidx.viewpager.widget.ViewPager
import java.lang.reflect.Field

class CustomViewPager(context: Context, attrs: AttributeSet?) : ViewPager(context, attrs) {
    private var enabled = true

    init {
        setMyScroller()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return if (enabled) super.onTouchEvent(event) else false
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        return if (enabled) super.onInterceptTouchEvent(event) else false
    }

    fun setPagingEnabled(isEnabled: Boolean) {
        this.enabled = isEnabled
    }

    fun isPagingEnabled(): Boolean = enabled

    private fun setMyScroller() {
        try {
            val viewpagerClass = ViewPager::class.java
            val scrollerField = viewpagerClass.getDeclaredField("mScroller")
            scrollerField.isAccessible = true
            scrollerField.set(this, MyScroller(context))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    inner class MyScroller(context: Context) : Scroller(context, DecelerateInterpolator()) {
        override fun startScroll(startX: Int, startY: Int, dx: Int, dy: Int, duration: Int) {
            super.startScroll(startX, startY, dx, dy, 350)
        }
    }
}
