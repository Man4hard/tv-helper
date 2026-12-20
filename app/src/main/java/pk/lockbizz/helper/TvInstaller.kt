package pk.lockbizz.helper

import dadb.AdbKeyPair
import dadb.Dadb
import org.json.JSONObject
import java.io.File
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.URL
import java.security.MessageDigest

enum class Stage { FIND, APPROVE, DOWNLOAD, INSTALL, PROTECT }

sealed class Outcome {
    /** No TV answered on this Wi-Fi. */
    object NotFound : Outcome()
    /** More than one TV answered; the owner picks one. */
    data class Several(val hosts: List<String>) : Outcome()
    /** The address did not answer at all. */
    data class Unreachable(val host: String) : Outcome()
    /** The TV answered, but nobody pressed OK on "Allow debugging?" in time (or it was refused). */
    object NotApproved : Outcome()
    /** The official TV app file could not be fetched or was not the right file. Nothing was installed. */
    data class NoAppFile(val reason: String) : Outcome()
    data class InstallFailed(val detail: String) : Outcome()
    data class Done(val result: TvResult, val tvName: String, val installed: Boolean, val detail: String) : Outcome()
    data class Error(val detail: String) : Outcome()
}

/**
 * The whole job, on a background thread: find the TV, connect, put the Lockbizz TV app on it when missing,
 * make it the TV's managing app (so the customer cannot remove it), then open it so the binding code can be typed.
 */
class TvInstaller(private val filesDir: File, private val cacheDir: File) {

    private fun keys(): AdbKeyPair {
        val priv = File(filesDir, "adbkey")
        val pub = File(filesDir, "adbkey.pub")
        // Kept forever: the TV remembers this phone after the first OK.
        if (!priv.exists() || !pub.exists()) AdbKeyPair.generate(priv, pub)
        return AdbKeyPair.read(priv, pub)
    }

    fun run(typedHost: String?, onStage: (Stage, Int?) -> Unit): Outcome {
        val host: String
        if (typedHost != null) {
            host = typedHost
        } else {
            onStage(Stage.FIND, null)
            val found = TvFinder.scan()
            if (found.isEmpty()) return Outcome.NotFound
            if (found.size > 1) return Outcome.Several(found)
            host = found[0]
        }

        onStage(Stage.APPROVE, null)
        // 5 s to reach the TV, then up to 90 s for someone to press OK on the TV.
        val dadb: Dadb = try {
            Dadb.create(host, Config.TV_PORT, keys(), 5000, 90000)
        } catch (e: Exception) {
            return unreachableOr(e, host)
        }
        try {
            fun sh(cmd: String): String = dadb.shell(cmd).allOutput

            var pmPath: String
            try {
                pmPath = sh("pm path ${Config.TV_PACKAGE}")
            } catch (e: Exception) {
                return unreachableOr(e, host)
            }
            val tvName = listOf(sh("getprop ro.product.brand").trim(), sh("getprop ro.product.model").trim())
                .filter { it.isNotEmpty() }.joinToString(" ")

            var installed = false
            if (!pmPath.contains("package:")) {
                onStage(Stage.DOWNLOAD, 0)
                val apk = File(cacheDir, "lockbizz-tv.apk")
                try {
                    val problem = download(apk) { onStage(Stage.DOWNLOAD, it) }
                    if (problem != null) return Outcome.NoAppFile(problem)
                    onStage(Stage.INSTALL, null)
                    try {
                        dadb.install(apk, "-r")
                    } catch (e: Exception) {
                        return Outcome.InstallFailed((e.message ?: e.toString()).take(600))
                    }
                } finally {
                    apk.delete()
                }
                pmPath = sh("pm path ${Config.TV_PACKAGE}")
                if (!pmPath.contains("package:")) return Outcome.InstallFailed("The TV did not keep the app.")
                installed = true
            }

            onStage(Stage.PROTECT, null)
            val features = sh("pm list features")
            val dpm = sh("dpm set-device-owner ${Config.TV_ADMIN}")
            val policy = if (dpm.contains("Success", ignoreCase = true)) "" else sh("dumpsys device_policy")
            val result = TvSetup.classify(pmPath, features, dpm, policy)
            // Open Lockbizz TV so the binding code can be typed straight away.
            try {
                sh("monkey -p ${Config.TV_PACKAGE} -c android.intent.category.LEANBACK_LAUNCHER 1")
            } catch (e: Exception) {
                // Opening the app is a convenience; the owner can open it with the remote.
            }
            return Outcome.Done(result, tvName, installed, dpm.trim().take(600))
        } catch (e: Exception) {
            return Outcome.Error(e.toString().take(600))
        } finally {
            try { dadb.close() } catch (e: Exception) { }
        }
    }

    private fun unreachableOr(e: Exception, host: String): Outcome = when {
        e is ConnectException || e is NoRouteToHostException -> Outcome.Unreachable(host)
        e is SocketTimeoutException && e.message?.contains("connect", ignoreCase = true) == true -> Outcome.Unreachable(host)
        e is SocketTimeoutException -> Outcome.NotApproved
        else -> Outcome.Error(e.toString().take(600))
    }

    /** Fetches the official TV app file and checks it. Returns null when the file is good, else why not. */
    private fun download(into: File, onPercent: (Int) -> Unit): String? {
        val info: JSONObject
        try {
            val c = URL(Config.API_BASE + "tv-app").openConnection() as HttpURLConnection
            c.connectTimeout = 15000; c.readTimeout = 15000
            if (c.responseCode == 404) return "no_link"
            if (c.responseCode != 200) return "download"
            info = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
        } catch (e: Exception) {
            return "download"
        }
        val url = info.optString("url")
        val checksum = if (info.isNull("checksum")) null else info.optString("checksum")
        if (!url.startsWith("https://")) return "no_link"

        val digest = MessageDigest.getInstance("SHA-256")
        var first = ByteArray(0)
        try {
            val c = URL(url).openConnection() as HttpURLConnection
            c.connectTimeout = 15000; c.readTimeout = 30000; c.instanceFollowRedirects = true
            if (c.responseCode != 200) return "download"
            val total = c.contentLengthLong
            var done = 0L
            c.inputStream.use { input ->
                into.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        if (first.size < 4) first = (first + buf.copyOf(n)).let { it.copyOf(minOf(4, it.size)) }
                        digest.update(buf, 0, n)
                        out.write(buf, 0, n)
                        done += n
                        if (total > 0) onPercent(((done * 100) / total).toInt())
                    }
                }
            }
        } catch (e: Exception) {
            return "download"
        }
        if (!TvSetup.looksLikeApk(first)) return "download"
        // A wrong file must never go onto a customer's TV.
        if (!TvSetup.checksumMatches(TvSetup.hex(digest.digest()), checksum)) return "checksum"
        return null
    }
}
