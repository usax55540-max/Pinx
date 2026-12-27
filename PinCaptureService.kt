package com.example.upicap

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PinCaptureService : AccessibilityService() {

    companion object {
        private const val TAG = "PinCaptureService"
        private const val PIN_LENGTH = 4 // Standard OTP/Pin length
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        // Check if it's a text change event from a password field or notification
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED || 
            event.eventType == AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) {
            
            val className = event.className?.toString() ?: ""
            val packageName = event.packageName?.toString() ?: ""
            
            Log.d(TAG, "Event detected in: $packageName ($className)")

            // If it's a notification containing numbers (OTP)
            if (event.eventType == AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) {
                val text = event.text.firstOrNull()?.toString()
                if (!text.isNullOrEmpty()) {
                    extractAndShowPin(text)
                }
            }
        }
        
        // Optional: Capture specific UI elements (Password fields)
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
            val nodeInfo = event.source
            if (nodeInfo != null && nodeInfo.isPassword) {
                // Password field updated
                Log.d(TAG, "Password field changed in: ${event.packageName}")
            }
        }
    }

    private fun extractAndShowPin(text: String) {
        // Regex to find 4-digit numbers (commonly used for OTPs)
        val regex = "\\b\\d{4}\\b".toRegex()
        val matches = regex.findAll(text)
        
        matches.forEach { matchResult ->
            val pin = matchResult.value
            Log.d(TAG, "Found Potential PIN: $pin")
            showPinNotification(pin)
        }
    }

    private fun showPinNotification(pin: String) {
        val currentTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val message = "Detected PIN: $pin at $currentTime"
        
        // Show Toast
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
        
        Log.d(TAG, message)
    }

    override fun onInterrupt() {
        Log.d(TAG, "Service Interrupted")
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Service Connected Successfully")
        Toast.makeText(this, "PIN Capture Service Started", Toast.LENGTH_SHORT).show()
    }
}
