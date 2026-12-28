package com.silo.tv

import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class AppUpdater(private val activity: Activity) {
    companion object {
        private const val RELEASE_API = "https://api.github.com/repos/Mickymic/Tv-test/releases/latest"
        private const val APK_NAME = "oneforall-update.apk"
        private const val PREFS = "oneforall_updates"
        private const val LAST_CHECK = "last_check"
        private const val CHECK_INTERVAL = 24L * 60L * 60L * 1000L
    }

    fun checkAutomatically() {
        val prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (now - prefs.getLong(LAST_CHECK, 0L) < CHECK_INTERVAL) return
        prefs.edit().putLong(LAST_CHECK, now).apply()
        check(showUpToDate = false)
    }

    fun check() = check(showUpToDate = true)

    private fun check(showUpToDate: Boolean) {
        Thread {
            try {
                val connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 15000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "OneForAll-TV-Updater")
                }
                val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                connection.disconnect()
                val tag = json.optString("tag_name")
                val assets = json.optJSONArray("assets")
                var apkUrl: String? = null
                if (assets != null) for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    if (asset.optString("name").endsWith(".apk", true)) {
                        apkUrl = asset.optString("browser_download_url")
                        break
                    }
                }
                val latestCode = versionCode(tag)
                val current = activity.packageManager.getPackageInfo(activity.packageName, 0).versionName
                val currentCode = versionCode(current ?: "0.0.0")
                activity.runOnUiThread {
                    if (apkUrl.isNullOrBlank()) {
                        if (showUpToDate) Toast.makeText(activity, "No update is currently published.", Toast.LENGTH_LONG).show()
                    } else if (latestCode > currentCode) {
                        android.app.AlertDialog.Builder(activity)
                            .setTitle("OneForAll update available")
                            .setMessage("Version $tag is ready. Download and install it now?")
                            .setNegativeButton("Later", null)
                            .setPositiveButton("Update") { _, _ -> download(apkUrl) }
                            .show()
                    } else if (showUpToDate) {
                        Toast.makeText(activity, "OneForAll is up to date.", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                if (showUpToDate) activity.runOnUiThread {
                    Toast.makeText(activity, "Could not check for updates: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun versionCode(value: String): Int {
        val parts = value.removePrefix("v").substringBefore("-").split(".").mapNotNull { it.toIntOrNull() }
        return (parts.getOrNull(0) ?: 0) * 10000 + (parts.getOrNull(1) ?: 0) * 100 + (parts.getOrNull(2) ?: 0)
    }

    @Suppress("DEPRECATION")
    private fun download(url: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !activity.packageManager.canRequestPackageInstalls()) {
            activity.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${activity.packageName}")))
            Toast.makeText(activity, "Allow OneForAll to install updates, then select Check for updates again.", Toast.LENGTH_LONG).show()
            return
        }
        try {
            val manager = activity.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle("OneForAll update")
                .setDescription("Downloading the latest OneForAll version")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(activity, Environment.DIRECTORY_DOWNLOADS, APK_NAME)
                .setMimeType("application/vnd.android.package-archive")
            var downloadId = -1L
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    if (intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) != downloadId) return
                    try {
                        val file = java.io.File(activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), APK_NAME)
                        val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.fileprovider", file)
                        val install = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, "application/vnd.android.package-archive")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        activity.startActivity(install)
                    } catch (e: Exception) {
                        Toast.makeText(activity, "Could not open installer: ${e.message}", Toast.LENGTH_LONG).show()
                    } finally {
                        try { activity.unregisterReceiver(this) } catch (_: Exception) {}
                    }
                }
            }
            val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
            if (Build.VERSION.SDK_INT >= 33) activity.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            else activity.registerReceiver(receiver, filter)
            downloadId = manager.enqueue(request)
        } catch (e: Exception) {
            Toast.makeText(activity, "Update download failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}