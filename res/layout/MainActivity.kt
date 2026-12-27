package com.example.upicap

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnCheck = findViewById<Button>(R.id.btnCheckAccess)
        val tvStatus = findViewById<TextView>(R.tvStatus)

        btnCheck.setOnClickListener {
            checkAccessibilityEnabled()
        }
    }

    private fun checkAccessibilityEnabled() {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )

        val myService = "${this.packageName}/com.example.upicap.PinCaptureService"
        
        if (enabledServices?.contains(myService) == true) {
            tvStatus.text = "Status: Enabled ✅"
            tvStatus.setTextColor(0xFF4CAF50.toInt()) // Green
            Toast.makeText(this, "Accessibility Already On!", Toast.LENGTH_SHORT).show()
        } else {
            tvStatus.text = "Status: Disabled ❌"
            tvStatus.setTextColor(0xFFF44336.toInt()) // Red
            
            // Open Accessibility Settings
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
            Toast.makeText(this, "Please enable the service manually.", Toast.LENGTH_LONG).show()
        }
    }
}
