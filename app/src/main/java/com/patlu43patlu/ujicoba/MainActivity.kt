package com.patlu43patlu.ujicoba

import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.content.ClipboardManager
import android.content.ClipData
import android.os.Build
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.text.TextWatcher
import android.text.Editable
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import live.videosdk.rtc.android.MediaType
import live.videosdk.rtc.android.RTCStream
import live.videosdk.rtc.android.VideoSDK
import live.videosdk.rtc.android.VideoView
import live.videosdk.rtc.android.lib.LeaveReason
import live.videosdk.rtc.android.lib.Mode
import live.videosdk.rtc.android.lib.VideoSDKError
import live.videosdk.rtc.android.listeners.ParticipantEventListener
import live.videosdk.rtc.android.listeners.RoomEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import videosdk.org.webrtc.VideoTrack
import videosdk.org.webrtc.RendererCommon
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    private lateinit var roomIdInput: EditText
    private lateinit var tokenInput: EditText
    private lateinit var apiTokenInput: EditText
    private lateinit var nameInput: EditText
    private lateinit var statusText: TextView
    private lateinit var participantStatusText: TextView
    private lateinit var videoStatusText: TextView
    private lateinit var resolutionStatusText: TextView
    private lateinit var remoteVideo: VideoView
    private lateinit var connectButton: Button
    private lateinit var leaveButton: Button
    private lateinit var createRoomButton: Button
    private lateinit var copyRoomButton: Button
    private var room: live.videosdk.rtc.android.Room? = null
    private var joined = false
    private var joinInProgress = false
    private val attachedParticipantIds = mutableSetOf<String>()
    private val savedFields by lazy {
        getSharedPreferences("videosdk_fields_${BuildConfig.APP_ROLE.lowercase()}", MODE_PRIVATE)
    }

    private val isParent get() = BuildConfig.APP_ROLE == "Parent"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        VideoSDK.initialize(applicationContext)
        buildScreen()
    }

    private fun buildScreen() {
        val pad = (18 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(Color.rgb(245, 248, 252))
        }
        val title = TextView(this).apply {
            text = "Uji VideoSDK — ${BuildConfig.APP_ROLE}"
            textSize = 23f
            setTextColor(Color.rgb(25, 45, 72))
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = if (isParent) "Penerima video (RECV_ONLY)" else "Pengirim kamera (SEND_AND_RECV)"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
        }
        roomIdInput = EditText(this).apply {
            hint = "Room ID"
            setSingleLine(true)
        }
        apiTokenInput = EditText(this).apply {
            hint = "Token API Crawler (khusus membuat Room)"
            setSingleLine(false)
            minLines = 2
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            visibility = if (isParent) View.VISIBLE else View.GONE
        }
        createRoomButton = Button(this).apply {
            text = "Buat Room Baru"
            visibility = if (isParent) View.VISIBLE else View.GONE
            setOnClickListener { createRoom() }
        }
        copyRoomButton = Button(this).apply {
            text = "Salin Room ID"
            visibility = if (isParent) View.VISIBLE else View.GONE
            setOnClickListener { copyRoomId() }
        }
        tokenInput = EditText(this).apply {
            hint = "Tempel RTC Token (untuk bergabung)"
            setSingleLine(false)
            minLines = 2
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        }
        nameInput = EditText(this).apply {
            hint = "Nama perangkat"
            setSingleLine(true)
            setText(if (isParent) "Parent" else "Child")
        }
        statusText = TextView(this).apply {
            text = "Belum terhubung"
            textSize = 14f
            setTextColor(Color.rgb(70, 85, 105))
            gravity = Gravity.CENTER
            setPadding(0, pad / 2, 0, pad / 2)
        }
        participantStatusText = TextView(this).apply {
            text = "Peserta: belum ada"
            textSize = 13f
            setTextColor(Color.rgb(70, 85, 105))
            gravity = Gravity.CENTER
        }
        videoStatusText = TextView(this).apply {
            text = if (isParent) "Video: menunggu Child" else "Kamera: siap saat terhubung"
            textSize = 13f
            setTextColor(Color.rgb(70, 85, 105))
            gravity = Gravity.CENTER
        }
        resolutionStatusText = TextView(this).apply {
            text = if (isParent) "Resolusi: belum menerima video" else "Resolusi: —"
            textSize = 12f
            setTextColor(Color.rgb(90, 105, 125))
            gravity = Gravity.CENTER
        }
        remoteVideo = VideoView(this).apply {
            // Jangan beri latar pada VideoView: VideoView adalah SurfaceView, sehingga
            // latar buram digambar menutupi permukaan videonya sendiri.
            visibility = if (isParent) View.VISIBLE else View.GONE
        }
        connectButton = Button(this).apply {
            text = "Hubungkan"
            setOnClickListener { connect() }
        }
        leaveButton = Button(this).apply {
            text = "Akhiri sesi"
            isEnabled = false
            setOnClickListener { disconnect() }
        }

        root.addView(title, matchWidth())
        root.addView(subtitle, matchWidth())
        root.addView(roomIdInput, matchWidth())
        root.addView(apiTokenInput, matchWidth())
        root.addView(createRoomButton, matchWidth())
        root.addView(copyRoomButton, matchWidth())
        root.addView(tokenInput, matchWidth())
        root.addView(nameInput, matchWidth())
        root.addView(statusText, matchWidth())
        root.addView(participantStatusText, matchWidth())
        root.addView(videoStatusText, matchWidth())
        root.addView(resolutionStatusText, matchWidth())

        // SurfaceView milik VideoView ditempatkan di luar ScrollView.
        // Ini menghindari masalah komposisi SurfaceView saat menjadi anak
        // dari kontainer yang dapat digulir pada sejumlah perangkat Android.
        val controlsScroll = ScrollView(this).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = true
            addView(root)
        }
        // Tombol aksi diletakkan di luar area gulir agar selalu terlihat,
        // meskipun layar pendek dan area video sedang ditampilkan.
        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(pad / 2, pad / 4, pad / 2, pad / 4)
            setBackgroundColor(Color.rgb(245, 248, 252))
            addView(connectButton, LinearLayout.LayoutParams(0, (52 * resources.displayMetrics.density).toInt(), 1f).apply {
                marginEnd = pad / 2
            })
            addView(leaveButton, LinearLayout.LayoutParams(0, (52 * resources.displayMetrics.density).toInt(), 1f).apply {
                marginStart = pad / 2
            })
        }
        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            // Bagi ruang layar secara dinamis: formulir tetap dapat digulir,
            // sementara area video mendapat porsi lebih besar dan tidak lagi
            // terkunci pada tinggi 160dp.
            addView(controlsScroll, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                if (isParent) 0.85f else 1f
            ))
            if (isParent) {
                addView(remoteVideo, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1.4f
                ))
            }
            addView(actionRow, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }
        setContentView(screen)
        restoreSavedFields()
        attachFieldPersistence()
    }

    private fun restoreSavedFields() {
        roomIdInput.setText(savedFields.getString("room_id", "").orEmpty())
        // Hapus token lama yang mungkin tersimpan oleh versi sebelumnya.
        savedFields.edit().remove("crawler_token").remove("rtc_token").apply()
        apiTokenInput.setText("")
        tokenInput.setText("")
        nameInput.setText(savedFields.getString("device_name", if (isParent) "Parent" else "Child").orEmpty())
    }

    private fun attachFieldPersistence() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = saveFields()
            override fun afterTextChanged(s: Editable?) = Unit
        }
        roomIdInput.addTextChangedListener(watcher)
        nameInput.addTextChangedListener(watcher)
    }

    private fun saveFields() {
        if (!::roomIdInput.isInitialized) return
        savedFields.edit()
            .putString("room_id", roomIdInput.text.toString())
            .putString("device_name", nameInput.text.toString())
            .apply()
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = (8 * resources.displayMetrics.density).toInt() }

    private fun copyRoomId() {
        val value = roomIdInput.text.toString().trim()
        if (value.isBlank()) {
            Toast.makeText(this, "Room ID belum tersedia", Toast.LENGTH_SHORT).show()
            return
        }
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Room ID", value))
        Toast.makeText(this, "Room ID berhasil disalin", Toast.LENGTH_SHORT).show()
    }

    private fun createRoom() {
        val apiToken = apiTokenInput.text.toString().trim()
        if (apiToken.isBlank()) {
            apiTokenInput.error = "Token API Crawler wajib diisi"
            return
        }
        createRoomButton.isEnabled = false
        statusText.text = "Membuat Room..."
        lifecycleScope.launch {
            try {
                val newRoomId = withContext(Dispatchers.IO) {
                    val connection = (URL("https://api.videosdk.live/v2/rooms").openConnection() as HttpURLConnection)
                    try {
                        connection.requestMethod = "POST"
                        connection.connectTimeout = 15000
                        connection.readTimeout = 15000
                        connection.doOutput = true
                        connection.setRequestProperty("Authorization", apiToken)
                        connection.setRequestProperty("Content-Type", "application/json")
                        connection.outputStream.use { it.write("{}".toByteArray(Charsets.UTF_8)) }
                        val code = connection.responseCode
                        val body = (if (code in 200..299) connection.inputStream else connection.errorStream)
                            ?.bufferedReader()?.use { it.readText() }.orEmpty()
                        if (code !in 200..299) {
                            val message = runCatching { JSONObject(body).optString("message") }.getOrNull()
                            throw IllegalStateException("HTTP $code: ${message?.takeIf { it.isNotBlank() } ?: body.take(240)}")
                        }
                        JSONObject(body).optString("roomId").takeIf { it.isNotBlank() }
                            ?: throw IllegalStateException("Respons API tidak berisi roomId")
                    } finally {
                        connection.disconnect()
                    }
                }
                roomIdInput.setText(newRoomId)
                saveFields()
                statusText.text = "Room berhasil dibuat. Room ID siap dibagikan ke Child."
            } catch (error: Exception) {
                statusText.text = "Gagal membuat Room: ${error.message}"
            } finally {
                createRoomButton.isEnabled = true
            }
        }
    }

    private fun connect() {
        val roomId = roomIdInput.text.toString().trim()
        val token = tokenInput.text.toString().trim()
        val name = nameInput.text.toString().trim().ifBlank { BuildConfig.APP_ROLE }
        if (roomId.isBlank()) {
            roomIdInput.error = "Room ID wajib diisi atau buat Room baru"
            return
        }
        if (token.isBlank()) {
            tokenInput.error = "RTC Token wajib diisi"
            return
        }

        val required = if (isParent) emptyArray() else arrayOf(Manifest.permission.CAMERA)
        val missing = required.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), REQUEST_PERMISSIONS)
            Toast.makeText(this, "Izinkan kamera, lalu tekan Hubungkan lagi.", Toast.LENGTH_LONG).show()
            return
        }

        if (room != null || joinInProgress || joined) {
            statusText.text = "Room masih aktif atau sedang bergabung. Akhiri sesi terlebih dahulu."
            connectButton.isEnabled = false
            leaveButton.isEnabled = room != null
            return
        }
        connectButton.isEnabled = false
        leaveButton.isEnabled = true
        joinInProgress = true
        statusText.text = "Menghubungkan..."
        try {
            if (!isParent) startCameraForegroundService()
            val newRoom = VideoSDK.createRoom(
                roomId = roomId,
                token = token,
                participantName = name,
                micEnabled = false,
                camEnabled = !isParent,
                mode = if (isParent) Mode.RECV_ONLY else Mode.SEND_AND_RECV
            )
            room = newRoom
            newRoom.addEventListener(object : RoomEventListener() {
                override fun onRoomJoined(switchRoomId: String?) {
                    joined = true
                    joinInProgress = false
                    statusText.text = "Terhubung ke ruang: $roomId"
                    connectButton.isEnabled = false
                    leaveButton.isEnabled = true
                    if (isParent) newRoom.participants.values.forEach { attachParticipant(it) }
                }

                override fun onParticipantJoined(participant: live.videosdk.rtc.android.Participant) {
                    if (isParent) attachParticipant(participant)
                    runOnUiThread {
                        participantStatusText.text = "Peserta terhubung: ${participant.displayName}"
                    }
                }

                override fun onParticipantLeft(
                    participant: live.videosdk.rtc.android.Participant,
                    reason: LeaveReason
                ) {
                    if (isParent) {
                        attachedParticipantIds.remove(participant.id)
                        runOnUiThread {
                            if (newRoom.participants.isEmpty()) remoteVideo.removeTrack()
                            participantStatusText.text = "Peserta keluar: ${participant.displayName}"
                            if (newRoom.participants.isEmpty()) videoStatusText.text = "Video: menunggu Child"
                        }
                    }
                }

                override fun onRoomLeft(reason: LeaveReason) {
                    joined = false
                    joinInProgress = false
                    room = null
                    statusText.text = "Sesi berakhir"
                    participantStatusText.text = "Peserta: belum ada"
                    videoStatusText.text = if (isParent) "Video: menunggu Child" else "Kamera: tidak aktif"
                    resolutionStatusText.text = "Resolusi: —"
                    attachedParticipantIds.clear()
                    connectButton.isEnabled = true
                    leaveButton.isEnabled = false
                    if (isParent) remoteVideo.removeTrack() else stopCameraForegroundService()
                }

                override fun onError(error: VideoSDKError) {
                    runOnUiThread {
                        // Error tidak otomatis berarti Room sudah ditutup. Pertahankan
                        // referensi Room agar pengguna tetap bisa menekan Akhiri sesi.
                        joinInProgress = false
                        statusText.text = "Kesalahan VideoSDK: ${error.message}"
                        connectButton.isEnabled = room == null && !joined
                        leaveButton.isEnabled = room != null
                    }
                }
            })
            lifecycleScope.launch {
                try {
                    newRoom.join()
                } catch (error: Exception) {
                    statusText.text = "Gagal bergabung: ${error.message}"
                    if (room === newRoom) room = null
                    joined = false
                    joinInProgress = false
                    connectButton.isEnabled = true
                    leaveButton.isEnabled = false
                    if (!isParent) stopCameraForegroundService()
                }
            }
        } catch (error: Exception) {
            room = null
            joined = false
            joinInProgress = false
            statusText.text = "Gagal menyiapkan ruang: ${error.message}"
            connectButton.isEnabled = true
            if (!isParent) stopCameraForegroundService()
        }
    }

    private fun startCameraForegroundService() {
        val intent = Intent(this, CameraForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ContextCompat.startForegroundService(this, intent)
        } else {
            startService(intent)
        }
    }

    private fun stopCameraForegroundService() {
        stopService(Intent(this, CameraForegroundService::class.java))
    }

    private fun attachParticipant(participant: live.videosdk.rtc.android.Participant) {
        // onParticipantJoined dapat tiba ketika join() masih berjalan, lalu
        // peserta yang sama juga ditemukan saat onRoomJoined. Jangan pasang
        // listener dua kali untuk objek peserta yang sama.
        if (!attachedParticipantIds.add(participant.id)) return

        participant.addEventListener(object : ParticipantEventListener() {
            override fun onStreamEnabled(stream: RTCStream) {
                if (stream.kind == MediaType.VIDEO) {
                    runOnUiThread {
                        try {
                            val videoTrack = stream.track as? VideoTrack
                            if (videoTrack == null) {
                                videoStatusText.text = "Aliran video diterima, tetapi jenis track tidak sesuai."
                                return@runOnUiThread
                            }
                            remoteVideo.addTrack(videoTrack, object : RendererCommon.RendererEvents {
                                override fun onFirstFrameRendered() {
                                    runOnUiThread {
                                        videoStatusText.text =
                                            "Renderer menerima frame pertama; tampilan layar belum terverifikasi."
                                    }
                                }

                                override fun onFrameResolutionChanged(
                                    videoWidth: Int,
                                    videoHeight: Int,
                                    rotation: Int
                                ) {
                                    runOnUiThread {
                                        resolutionStatusText.text =
                                            "Resolusi video: ${videoWidth}x${videoHeight} (rotasi ${rotation}°)"
                                    }
                                }
                            })
                            videoStatusText.text = "Aliran video diterima; menunggu gambar pertama..."
                        } catch (error: Exception) {
                            videoStatusText.text = "Gagal menampilkan video: ${error.message}"
                        }
                    }
                }
            }

            override fun onStreamDisabled(stream: RTCStream) {
                if (stream.kind == MediaType.VIDEO) runOnUiThread {
                    remoteVideo.removeTrack()
                    videoStatusText.text = "Video Child dihentikan"
                }
            }
        })
    }

    private fun disconnect() {
        val current = room ?: run {
            statusText.text = "Tidak ada sesi Room aktif."
            leaveButton.isEnabled = false
            connectButton.isEnabled = true
            return
        }
        leaveButton.isEnabled = false
        connectButton.isEnabled = false
        lifecycleScope.launch {
            try {
                current.leave()
            } catch (error: Exception) {
                statusText.text = "Kesalahan saat keluar: ${error.message}"
                room = null
                joined = false
                joinInProgress = false
                leaveButton.isEnabled = false
                connectButton.isEnabled = true
            }
        }
    }

    override fun onPause() {
        saveFields()
        super.onPause()
    }

    override fun onDestroy() {
        if (isParent) remoteVideo.releaseSurfaceViewRenderer()
        super.onDestroy()
    }

    companion object {
        private const val REQUEST_PERMISSIONS = 1001
    }
}
