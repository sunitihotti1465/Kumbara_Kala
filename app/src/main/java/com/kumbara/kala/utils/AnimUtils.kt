package com.kumbara.kala.utils

import android.app.Activity
import android.view.View
import android.view.animation.AnimationUtils
import com.kumbara.kala.R

/**
 * AnimUtils provides convenience functions for applying animations.
 * Centralising here means all activities use the same animation style
 * — consistency across the app without repeating code.
 */
object AnimUtils {

    /**
     * Applies the forward navigation transition to an Activity.
     * Call this immediately after startActivity() — not before.
     *
     * @param activity  The CALLING activity (the one sliding out to the left)
     *
     * Usage:
     *   startActivity(intent)
     *   AnimUtils.slideForward(this)
     */
    fun slideForward(activity: Activity) {
        /*
         * overridePendingTransition() replaces Android's default
         * Activity transition (the fade or scale from the theme).
         * Parameters:
         * enterAnim — animation for the ENTERING Activity
         * exitAnim  — animation for the EXITING Activity (the current one)
         *
         * Note: on Android 14+ use overrideActivityTransition() instead
         * (overridePendingTransition is deprecated). We use the older API
         * here for broader compatibility (API 24+).
         */
        activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    /**
     * Applies the back navigation transition.
     * Call inside Activity.finish() or onBackPressed().
     */
    fun slideBack(activity: Activity) {
        activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }

    /**
     * Plays the pulse animation on any View (typically a button).
     * Creates tactile feedback on tap — the button "breathes" once.
     *
     * @param view  The button or card to animate
     */
    fun pulse(view: View) {
        val anim = AnimationUtils.loadAnimation(view.context, R.anim.scale_pulse)
        view.startAnimation(anim)
    }

    /**
     * Fades a view from invisible to visible.
     * Useful for showing the generated card preview smoothly.
     *
     * @param view      The view to show
     * @param duration  How long the fade takes in milliseconds
     */
    fun fadeIn(view: View, duration: Long = 400) {
        view.apply {
            alpha = 0f
            visibility = View.VISIBLE
            animate()
                .alpha(1f)
                .setDuration(duration)
                .setInterpolator(android.view.animation.DecelerateInterpolator())
                .start()
        }
    }
}