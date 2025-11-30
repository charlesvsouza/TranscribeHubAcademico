package com.murphi.transcribehub

import android.app.Activity
import android.content.Intent

object NavigationManager {

    /**
     * Navega para MainActivity com animação
     */
    fun navigateToMain(activity: Activity) {
        val intent = Intent(activity, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        activity.startActivity(intent)
        activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    /**
     * Navega para WelcomeActivity com animação
     */
    fun navigateToWelcome(activity: Activity) {
        val intent = Intent(activity, WelcomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        activity.startActivity(intent)
        activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    /**
     * Fecha a activity com animação
     */
    fun closeActivity(activity: Activity) {
        activity.finish()
        activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    /**
     * Fecha todas as activities e sai do app
     */
    fun exitApp(activity: Activity) {
        activity.finishAffinity()
    }
}