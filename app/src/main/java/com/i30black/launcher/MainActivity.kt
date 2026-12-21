package com.i30black.launcher

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.ToneGenerator
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Base64
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import kotlin.concurrent.thread
import kotlin.math.roundToInt

class MainActivity : Activity(), LocationListener {

    private lateinit var webView: WebView
    private lateinit var locationManager: LocationManager
    private lateinit var obd2Manager: Obd2Manager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var toneGenerator: ToneGenerator? = null
    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null
    private val FILE_CHOOSER_REQ = 2001

    // GPS Trip Computer
    private var lastValidLocation: Location? = null
    private var tripMeters = 0.0
    private var maxSpeedKmh = 0

    // MediaSession + Broadcast fallback
    private var mediaSessionManager: MediaSessionManager? = null
    private var activeController: MediaController? = null
    private var sessionsListener: MediaSessionManager.OnActiveSessionsChangedListener? = null
    private var pageLoaded = false

    private var bcTitle: String = ""
    private var bcArtist: String = ""
    private var bcIsPlaying: Boolean = false

    private val mediaBroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            val track = intent.getStringExtra("track")
                ?: intent.getStringExtra("title")
                ?: intent.getStringExtra("song")
            val artist = intent.getStringExtra("artist")
                ?: intent.getStringExtra("album")
                ?: ""
            if (!track.isNullOrBlank()) {
                bcTitle = track.trim()
                bcArtist = artist.trim()
            }
            if (intent.hasExtra("playing")) {
                bcIsPlaying = intent.getBooleanExtra("playing", bcIsPlaying)
            } else if (intent.hasExtra("isplaying")) {
                bcIsPlaying = intent.getBooleanExtra("isplaying", bcIsPlaying)
            }
            if (pageLoaded && activeController == null) {
                pushMediaState()
            }
        }
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) { pushMediaState() }
        override fun onPlaybackStateChanged(state: PlaybackState?) { pushMediaState() }
    }

    private val progressUpdater = object : Runnable {
        override fun run() {
            if (pageLoaded && activeController != null) {
                pushMediaState()
            }
            mainHandler.postDelayed(this, 1000L)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        hideSystemUI()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 95)
        } catch (_: Exception) {
            toneGenerator = null
        }

        obd2Manager = Obd2Manager(
            context = this,
            onStatus = { connected, msg ->
                val payload = JSONObject.quote(msg)
                runOnUiThread {
                    if (pageLoaded) {
                        webView.evaluateJavascript("if (window.onObdStatus) window.onObdStatus($connected, $payload);", null)
                    }
                }
            },
            onData = { jsonStr ->
                val payload = JSONObject.quote(jsonStr)
                runOnUiThread {
                    if (pageLoaded) {
                        webView.evaluateJavascript("if (window.onObdData) window.onObdData($payload);", null)
                    }
                }
            },
            onDtcResult = { codesJson, msg ->
                val pCodes = JSONObject.quote(codesJson)
                val pMsg = JSONObject.quote(msg)
                runOnUiThread {
                    if (pageLoaded) {
                        webView.evaluateJavascript("if (window.onObdDtc) window.onObdDtc($pCodes, $pMsg);", null)
                    }
                }
            }
        )

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.userAgentString = "AngeloI30Monster/12.0 (Linux; Android) AppleWebKit/537.36"
            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    fileUploadCallback?.onReceiveValue(null)
                    fileUploadCallback = filePathCallback
                    return try {
                        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "image/*"
                        }
                        startActivityForResult(Intent.createChooser(intent, "Escolher foto do carro"), FILE_CHOOSER_REQ)
                        true
                    } catch (_: Exception) {
                        fileUploadCallback = null
                        false
                    }
                }
            }
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    pageLoaded = true
                    loadInstalledAppsAsync()
                    setupMediaSession()
                }
            }
            addJavascriptInterface(AndroidBridge(this@MainActivity), "AndroidBridge")
            loadUrl("file:///android_asset/index.html")
        }

        setContentView(webView)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        mediaSessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        registerMediaBroadcasts()
        initGps()
        mainHandler.postDelayed(progressUpdater, 1500L)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_CHOOSER_REQ) {
            val cb = fileUploadCallback
            fileUploadCallback = null
            if (cb != null) {
                val uri = if (resultCode == RESULT_OK) data?.data else null
                cb.onReceiveValue(if (uri != null) arrayOf(uri) else null)
            }
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private fun registerMediaBroadcasts() {
        val filter = IntentFilter().apply {
            addAction("com.android.music.metachanged")
            addAction("com.android.music.playstatechanged")
            addAction("com.spotify.music.metadatachanged")
            addAction("com.spotify.music.playbackstatechanged")
            addAction("com.htc.music.metachanged")
            addAction("com.miui.player.metachanged")
            addAction("com.sec.android.app.music.metachanged")
            addAction("com.amazon.mp3.metachanged")
            addAction("com.syu.music.metachanged")
            addAction("com.android.bluetooth.avrcpcontroller.intent.action.TRACK_EVENT")
        }
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(mediaBroadcastReceiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                registerReceiver(mediaBroadcastReceiver, filter)
            }
        } catch (_: Exception) {
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemUI()
        if (pageLoaded) setupMediaSession()
    }

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacks(progressUpdater)
        obd2Manager.disconnect()
        try { toneGenerator?.release() } catch (_: Exception) {}
        try { unregisterReceiver(mediaBroadcastReceiver) } catch (_: Exception) {}
        detachMediaController()
        sessionsListener?.let {
            try { mediaSessionManager?.removeOnActiveSessionsChangedListener(it) } catch (_: Exception) {}
        }
    }

    private fun hideSystemUI() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUI()
    }

    private fun isNotificationAccessGranted(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        return enabled != null && enabled.contains(packageName)
    }

    private fun detachMediaController() {
        try { activeController?.unregisterCallback(controllerCallback) } catch (_: Exception) {}
        activeController = null
    }

    private fun setupMediaSession() {
        if (!isNotificationAccessGranted()) {
            pushMediaState()
            return
        }
        val msm = mediaSessionManager ?: return
        val component = ComponentName(this, MediaListenerService::class.java)
        try {
            sessionsListener?.let {
                try { msm.removeOnActiveSessionsChangedListener(it) } catch (_: Exception) {}
            }
            val listener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
                selectActiveController(controllers)
            }
            sessionsListener = listener
            msm.addOnActiveSessionsChangedListener(listener, component, mainHandler)
            selectActiveController(msm.getActiveSessions(component))
        } catch (_: Exception) {
            pushMediaState()
        }
    }

    private fun selectActiveController(controllers: List<MediaController>?) {
        detachMediaController()
        if (controllers.isNullOrEmpty()) {
            pushMediaState()
            return
        }
        val playing = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.first()
        activeController = playing
        try { playing.registerCallback(controllerCallback, mainHandler) } catch (_: Exception) {}
        pushMediaState()
    }

    private fun bitmapToBase64(bmp: Bitmap): String {
        val scaled = Bitmap.createScaledBitmap(bmp, 96, 96, true)
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    private fun pushMediaState() {
        val hasPerm = isNotificationAccessGranted()
        val ctrl = activeController
        val meta = ctrl?.metadata
        val state = ctrl?.playbackState

        val title: String
        val artist: String
        val isPlaying: Boolean
        val progressPct: Int
        var artB64 = ""

        if (ctrl != null && meta != null) {
            title = meta.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                ?: if (bcTitle.isNotEmpty()) bcTitle else "Mídia Conectada"
            artist = meta.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                ?: if (bcArtist.isNotEmpty()) bcArtist else "Spotify / Bluetooth"

            val duration = meta.getLong(MediaMetadata.METADATA_KEY_DURATION)
            val pos = state?.position ?: 0L
            progressPct = if (duration > 0L) ((pos * 100L) / duration).toInt().coerceIn(0, 100) else 0
            isPlaying = state?.state == PlaybackState.STATE_PLAYING

            var artBmp = meta.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: meta.getBitmap(MediaMetadata.METADATA_KEY_ART)
                ?: meta.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
            if (artBmp == null) {
                val artUriStr = meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI)
                    ?: meta.getString(MediaMetadata.METADATA_KEY_ART_URI)
                if (!artUriStr.isNullOrEmpty() && (artUriStr.startsWith("content://") || artUriStr.startsWith("file://"))) {
                    try {
                        contentResolver.openInputStream(Uri.parse(artUriStr))?.use { stream ->
                            artBmp = BitmapFactory.decodeStream(stream)
                        }
                    } catch (_: Exception) {}
                }
            }
            if (artBmp != null) {
                artB64 = try { bitmapToBase64(artBmp!!) } catch (_: Exception) { "" }
            }
        } else if (bcTitle.isNotEmpty()) {
            title = bcTitle
            artist = if (bcArtist.isNotEmpty()) bcArtist else "Tocando agora"
            isPlaying = bcIsPlaying
            progressPct = 0
        } else if (!hasPerm) {
            title = "Mídia Conectada"
            artist = "Toque para ativar capa do álbum"
            isPlaying = false
            progressPct = 0
        } else {
            title = "Mídia Conectada"
            artist = "Dê play no Spotify ou Bluetooth"
            isPlaying = false
            progressPct = 0
        }

        val obj = JSONObject().apply {
            put("needsPermission", !hasPerm)
            put("title", title)
            put("artist", artist)
            put("isPlaying", isPlaying)
            put("progress", progressPct)
            put("art", artB64)
        }
        val payload = JSONObject.quote(obj.toString())
        runOnUiThread {
            webView.evaluateJavascript("if (window.updateMediaInfo) window.updateMediaInfo($payload);", null)
        }
    }

    @SuppressLint("MissingPermission")
    private fun initGps() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1001)
            return
        }
        try {
            val last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            if (last != null) {
                val latStr = String.format(java.util.Locale.US, "%.6f", last.latitude)
                val lngStr = String.format(java.util.Locale.US, "%.6f", last.longitude)
                mainHandler.postDelayed({
                    if (pageLoaded) {
                        webView.evaluateJavascript("if (window.updateMapPos) window.updateMapPos($latStr, $lngStr);", null)
                    }
                }, 900L)
            }
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 400L, 0f, this)
        } catch (_: Exception) {}
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            initGps()
        } else if (requestCode == 1002 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            obd2Manager.connect()
        }
    }

    override fun onLocationChanged(location: Location) {
        val rawKmh = (location.speed * 3.6f).roundToInt().coerceIn(0, 240)
        val speedKmh = if (rawKmh < 3 || location.accuracy > 35f) 0 else rawKmh

        if (speedKmh > maxSpeedKmh) maxSpeedKmh = speedKmh

        val prev = lastValidLocation
        var deltaKm = 0.0
        if (prev != null && location.accuracy < 35f && speedKmh >= 3) {
            val delta = prev.distanceTo(location)
            if (delta in 2f..500f) {
                tripMeters += delta
                deltaKm = delta / 1000.0
            }
        }
        if (location.accuracy < 35f) {
            lastValidLocation = location
        }

        val tripKmStr = String.format(java.util.Locale.US, "%.2f", tripMeters / 1000.0)
        val deltaKmStr = String.format(java.util.Locale.US, "%.5f", deltaKm)
        val latStr = String.format(java.util.Locale.US, "%.6f", location.latitude)
        val lngStr = String.format(java.util.Locale.US, "%.6f", location.longitude)
        runOnUiThread {
            webView.evaluateJavascript(
                "if (window.updateGps) window.updateGps($speedKmh, $maxSpeedKmh, $tripKmStr, $deltaKmStr, $latStr, $lngStr);",
                null
            )
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        runOnUiThread {
            webView.evaluateJavascript("if (window.goToHome) window.goToHome();", null)
        }
    }

    private fun drawableToBase64(drawable: Drawable): String {
        val size = 72
        val bitmap = if (drawable is BitmapDrawable && drawable.bitmap != null) {
            Bitmap.createScaledBitmap(drawable.bitmap, size, size, true)
        } else {
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, size, size)
            drawable.draw(canvas)
            bmp
        }
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 85, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    private fun loadInstalledAppsAsync() {
        thread {
            try {
                val pm = packageManager
                val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                }
                val resolveInfos = pm.queryIntentActivities(mainIntent, 0)
                val list = mutableListOf<Triple<String, String, String>>()
                val seen = HashSet<String>()

                for (ri in resolveInfos) {
                    val pkg = ri.activityInfo.packageName ?: continue
                    if (pkg == packageName || !seen.add(pkg)) continue
                    val label = ri.loadLabel(pm)?.toString()?.trim() ?: pkg
                    val iconB64 = try { drawableToBase64(ri.loadIcon(pm)) } catch (_: Exception) { "" }
                    list.add(Triple(label, pkg, iconB64))
                }
                list.sortBy { it.first.lowercase() }

                val jsonArr = JSONArray()
                for ((label, pkg, icon) in list) {
                    val obj = JSONObject()
                    obj.put("label", label)
                    obj.put("pkg", pkg)
                    obj.put("icon", icon)
                    jsonArr.put(obj)
                }

                val payload = JSONObject.quote(jsonArr.toString())
                runOnUiThread {
                    webView.evaluateJavascript("if (window.renderInstalledApps) window.renderInstalledApps($payload);", null)
                }
            } catch (_: Exception) {}
        }
    }

    inner class AndroidBridge(private val context: Context) {

        @JavascriptInterface
        fun launchApp(packageNamesCsv: String) {
            launchAppForSlot(packageNamesCsv, -1, "")
        }

        @JavascriptInterface
        fun launchAppForSlot(packageNamesCsv: String, slotIndex: Int, fallbackAction: String) {
            val candidates = packageNamesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            for (pkg in candidates) {
                val intent = context.packageManager.getLaunchIntentForPackage(pkg)
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    return
                }
            }
            if (fallbackAction == "bluetooth") {
                try {
                    val btIntent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(btIntent)
                    return
                } catch (_: Exception) {}
            }
            runOnUiThread {
                if (slotIndex >= 0) {
                    Toast.makeText(context, "App não instalado neste aparelho — escolha um substituto", Toast.LENGTH_SHORT).show()
                    webView.evaluateJavascript("if (window.openPickerForSlot) window.openPickerForSlot($slotIndex);", null)
                } else {
                    Toast.makeText(context, "App não instalado neste aparelho", Toast.LENGTH_SHORT).show()
                }
            }
        }

        @JavascriptInterface
        fun playSpeedAlertBeep() {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)
            } catch (_: Exception) {}
        }

        @JavascriptInterface
        fun showToast(msg: String) {
            runOnUiThread {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }

        @JavascriptInterface
        fun mediaControl(action: String) {
            val ctrl = activeController
            if (ctrl != null) {
                try {
                    when (action) {
                        "play_pause" -> {
                            if (ctrl.playbackState?.state == PlaybackState.STATE_PLAYING) ctrl.transportControls.pause()
                            else ctrl.transportControls.play()
                        }
                        "next" -> ctrl.transportControls.skipToNext()
                        "prev" -> ctrl.transportControls.skipToPrevious()
                    }
                    return
                } catch (_: Exception) {}
            }
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val keyCode = when (action) {
                "play_pause" -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
                "next" -> KeyEvent.KEYCODE_MEDIA_NEXT
                "prev" -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
                else -> return
            }
            audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        }

        @JavascriptInterface
        fun openNotificationAccess() {
            runOnUiThread {
                Toast.makeText(context, "Ative 'Angelo i30 Monster Midia' em Acesso a Notificações", Toast.LENGTH_LONG).show()
            }
            try {
                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) { openSettings() }
        }

        @JavascriptInterface
        fun connectObd2() {
            runOnUiThread {
                if (Build.VERSION.SDK_INT >= 31 &&
                    checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
                ) {
                    requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT), 1002)
                } else {
                    obd2Manager.connect()
                }
            }
        }

        @JavascriptInterface
        fun disconnectObd2() {
            obd2Manager.disconnect()
        }

        @JavascriptInterface
        fun readObd2Dtc() {
            obd2Manager.readDtcs()
        }

        @JavascriptInterface
        fun clearObd2Dtc() {
            obd2Manager.clearDtcs()
        }

        @JavascriptInterface
        fun setKeepScreenOn(enabled: Boolean) {
            runOnUiThread {
                if (enabled) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }

        @JavascriptInterface
        fun resetTrip() {
            tripMeters = 0.0
            maxSpeedKmh = 0
            lastValidLocation = null
            runOnUiThread {
                Toast.makeText(context, "Viagem zerada", Toast.LENGTH_SHORT).show()
            }
        }

        @JavascriptInterface
        fun openSettings() {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }

        @JavascriptInterface
        fun reloadApps() {
            loadInstalledAppsAsync()
        }

        @JavascriptInterface
        fun exitApp() {
            runOnUiThread {
                finish()
                moveTaskToBack(true)
            }
        }
    }
}
