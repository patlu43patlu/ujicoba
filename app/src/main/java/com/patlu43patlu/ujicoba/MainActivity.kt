package com.patlu43patlu.ujicoba

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import live.hms.roomkit.ui.HMSPrebuiltOptions
import live.hms.roomkit.ui.HMSRoomKit

class MainActivity : AppCompatActivity() {
    private lateinit var roomCodeInput: EditText
    private lateinit var nameInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val padding = (24 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(padding, padding, padding, padding)
            setBackgroundColor(0xFFF5F8FC.toInt())
        }

        val title = TextView(this).apply {
            text = "Uji Coba RTC — ${BuildConfig.APP_ROLE}"
            textSize = 24f
            setTextColor(0xFF172B4D.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = if (BuildConfig.APP_ROLE == "Child") {
                "Kirim kamera ke aplikasi Parent"
            } else {
                "Terima video dari aplikasi Child"
            }
            textSize = 15f
            setTextColor(0xFF52647A.toInt())
            gravity = Gravity.CENTER
        }

        roomCodeInput = EditText(this).apply {
            hint = "Room Code untuk role ${BuildConfig.APP_ROLE}"
            singleLine = true
        }
        nameInput = EditText(this).apply {
            hint = "Nama perangkat"
            singleLine = true
            setText(BuildConfig.APP_ROLE)
        }
        val joinButton = Button(this).apply {
            text = "Hubungkan"
            setOnClickListener { joinRoom() }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(roomCodeInput, matchWidth())
        root.addView(nameInput, matchWidth())
        root.addView(joinButton, matchWidth())
        setContentView(root)
    }

    private fun matchWidth(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = (12 * resources.displayMetrics.density).toInt()
        }

    private fun joinRoom() {
        val roomCode = roomCodeInput.text.toString().trim()
        val userName = nameInput.text.toString().trim().ifBlank { BuildConfig.APP_ROLE }

        if (roomCode.isBlank()) {
            roomCodeInput.error = "Masukkan Room Code dari dashboard 100ms"
            return
        }

        val permissions = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), REQUEST_MEDIA_PERMISSIONS)
            Toast.makeText(this, "Izinkan kamera dan mikrofon, lalu tekan Hubungkan lagi.", Toast.LENGTH_LONG).show()
            return
        }

        try {
            HMSRoomKit.launchPrebuilt(roomCode, this, HMSPrebuiltOptions(userName))
        } catch (error: Exception) {
            Toast.makeText(this, "Gagal membuka ruang: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        private const val REQUEST_MEDIA_PERMISSIONS = 1001
    }
}
