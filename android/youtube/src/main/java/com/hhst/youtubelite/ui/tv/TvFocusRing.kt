package com.hhst.youtubelite.ui.tv

import android.app.Activity
import android.app.Application
import android.app.UiModeManager
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.inspector.WindowInspector

internal fun isTelevision(context: Context): Boolean =
    context.getSystemService(UiModeManager::class.java)?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)

/**
 * Outlines the focused control on every YouTube screen while a remote or keyboard is in use.
 * The screens were designed for touch and barely mark focus, which leaves a TV viewer lost.
 */
internal class TvFocusRing private constructor(private val decor: ViewGroup) :
    ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnWindowFocusChangeListener {
    private val density = decor.resources.displayMetrics.density
    private val focused = Rect()
    private val location = IntArray(2)
    private val origin = IntArray(2)

    private val ring = object : Drawable() {
        val target = RectF()
        private val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 3 * density; color = 0xFFFCBF1D.toInt()
        }
        // A dark line outside the gold keeps the ring visible on light artwork.
        private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 5 * density; color = 0x99000000.toInt()
        }

        override fun draw(canvas: Canvas) {
            if (target.isEmpty) return
            val radius = 10 * density
            canvas.drawRoundRect(target, radius, radius, edge)
            canvas.drawRoundRect(target, radius, radius, gold)
        }
        override fun setAlpha(alpha: Int) = Unit
        override fun setColorFilter(filter: android.graphics.ColorFilter?) = Unit
        @Deprecated("Deprecated in Java") override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }

    private fun attach() {
        decor.overlay.add(ring)
        decor.viewTreeObserver.addOnPreDrawListener(this)
        decor.viewTreeObserver.addOnWindowFocusChangeListener(this)
    }

    /** Dialogs, sheets and menus open in windows of their own, which take focus from this one. */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        if (!hasFocus) decor.post { outlineFocusedWindow() }
    }

    override fun onPreDraw(): Boolean {
        val next = target()
        if (next != ring.target) {
            ring.target.set(next)
            ring.setBounds(0, 0, decor.width, decor.height)
            ring.invalidateSelf()
        }
        return true
    }

    private fun target(): RectF {
        val view = decor.findFocus() ?: return RectF()
        if (view.isInTouchMode) return RectF()
        view.getFocusedRect(focused)
        if (focused.isEmpty) return RectF()
        view.getLocationInWindow(location)
        decor.getLocationInWindow(origin)
        // A page-sized target is a container, not a control worth outlining.
        if (focused.width() >= decor.width * 0.95f && focused.height() >= decor.height * 0.8f) return RectF()
        val inset = 2 * density
        return RectF(focused).apply {
            offset((location[0] - origin[0]).toFloat(), (location[1] - origin[1]).toFloat())
            left = left.coerceAtLeast(0f) + inset
            top = top.coerceAtLeast(0f) + inset
            right = right.coerceAtMost(decor.width.toFloat()) - inset
            bottom = bottom.coerceAtMost(decor.height.toFloat()) - inset
            if (left >= right || top >= bottom) setEmpty()
        }
    }

    companion object {
        /** Weak keys: a closed window takes its ring, listeners included, with it. */
        private val outlined = java.util.WeakHashMap<View, Boolean>()

        private fun outline(root: View) {
            if (root is ViewGroup && outlined.put(root, true) == null) TvFocusRing(root).attach()
        }

        private fun outlineFocusedWindow() {
            // Finding other windows needs API 29. Older devices keep the ring on whole screens only.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
            WindowInspector.getGlobalWindowViews().filter { root ->
                root.hasWindowFocus() && activityOf(root.context).let { it == null || isYouTubeScreen(it) }
            }.forEach(::outline)
        }

        private fun activityOf(context: Context): Activity? =
            generateSequence(context) { (it as? ContextWrapper)?.baseContext }.filterIsInstance<Activity>().firstOrNull()

        fun register(app: Application) {
            app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
                override fun onActivityResumed(activity: Activity) {
                    if (isYouTubeScreen(activity)) outline(activity.window.decorView)
                }
                override fun onActivityDestroyed(activity: Activity) = Unit
                override fun onActivityCreated(activity: Activity, state: Bundle?) = Unit
                override fun onActivityStarted(activity: Activity) = Unit
                override fun onActivityPaused(activity: Activity) = Unit
                override fun onActivityStopped(activity: Activity) = Unit
                override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
            })
        }
    }
}

/** Activity callbacks see every screen in CineK; this module only manages its own. */
internal fun isYouTubeScreen(activity: Activity): Boolean = activity.javaClass.name.startsWith("com.hhst.youtubelite.")
