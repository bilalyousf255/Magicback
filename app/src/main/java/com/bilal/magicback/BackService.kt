package com.bilal.magicback

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class BackService : AccessibilityService() {

    companion object {
        var instance: BackService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    fun performBack(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_BACK)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }
}
