package pk.lockbizz.helper

import java.util.Base64

/** What happened on the TV, in terms the shop owner can act on. */
enum class TvResult { ACTIVATED, ALREADY_ACTIVE, APP_MISSING, ACCOUNTS, USERS, OTHER_OWNER, UNSUPPORTED, FAILED }

/** Rules that decide the result from the TV's own answers. No Android code here, so they are unit-tested. */
object TvSetup {
    private val HEX64 = Regex("^[0-9a-f]{64}$")

    /**
     * @param pmPath output of `pm path <package>`; empty when the TV app is not installed
     * @param features output of `pm list features`
     * @param dpm output of `dpm set-device-owner`
     * @param policy output of `dumpsys device_policy`, read after a refusal
     */
    fun classify(pmPath: String, features: String, dpm: String, policy: String): TvResult {
        if (!pmPath.contains("package:")) return TvResult.APP_MISSING
        if (dpm.contains("Success", ignoreCase = true)) return TvResult.ACTIVATED
        if (ownsTv(policy)) return TvResult.ALREADY_ACTIVE
        if (dpm.contains("account", ignoreCase = true)) return TvResult.ACCOUNTS
        if (Regex("several users|already.*users", RegexOption.IGNORE_CASE).containsMatchIn(dpm)) return TvResult.USERS
        if (Regex("already (set|has)|owner is already", RegexOption.IGNORE_CASE).containsMatchIn(dpm)) return TvResult.OTHER_OWNER
        if (!features.contains("android.software.device_admin")) return TvResult.UNSUPPORTED
        return TvResult.FAILED
    }

    private fun ownsTv(policy: String): Boolean =
        Regex("Device Owner[\\s\\S]{0,400}" + Regex.escape(Config.TV_PACKAGE) + "/", RegexOption.IGNORE_CASE).containsMatchIn(policy)

    fun ok(r: TvResult): Boolean = r == TvResult.ACTIVATED || r == TvResult.ALREADY_ACTIVE

    /** An Android app file is a zip archive, which always starts with "PK". */
    fun looksLikeApk(firstBytes: ByteArray): Boolean =
        firstBytes.size >= 4 && firstBytes[0] == 0x50.toByte() && firstBytes[1] == 0x4b.toByte()

    /**
     * True when the file's SHA-256 is the one saved in Super Admin. The saved value may be the 64-character
     * form a computer prints or the 43-character form used in phone setup codes. With nothing saved, any file passes.
     */
    fun checksumMatches(sha256Hex: String, saved: String?): Boolean {
        val want = saved?.trim().orEmpty()
        if (want.isEmpty()) return true
        val hex = sha256Hex.trim().lowercase()
        if (!HEX64.matches(hex)) return false
        if (HEX64.matches(want.lowercase())) return want.lowercase() == hex
        val bytes = ByteArray(32) { i -> hex.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
        val b64 = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        return want.replace('+', '-').replace('/', '_').trimEnd('=') == b64
    }

    fun hex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

    /** A typed TV address such as 192.168.1.25; Urdu digits are accepted. Returns null when it is not an address. */
    fun cleanIp(typed: String): String? {
        val s = typed.trim().map { c ->
            when (c) {
                in '\u0660'..'\u0669' -> '0' + (c - '\u0660')
                in '\u06F0'..'\u06F9' -> '0' + (c - '\u06F0')
                else -> c
            }
        }.joinToString("")
        val parts = s.split(".")
        if (parts.size != 4) return null
        val nums = parts.map { p -> if (p.isEmpty() || p.length > 3 || !p.all { it in '0'..'9' }) return null else p.toInt() }
        if (nums.any { it > 255 } || nums[0] == 0) return null
        return nums.joinToString(".")
    }

    /** Every other address on the same home/shop network as [ownIp] (the usual 254). */
    fun neighbours(ownIp: String): List<String> {
        val ip = cleanIp(ownIp) ?: return emptyList()
        val prefix = ip.substringBeforeLast(".")
        return (1..254).map { "$prefix.$it" }.filter { it != ip }
    }
}
