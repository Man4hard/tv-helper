package pk.lockbizz.helper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TvSetupTest {
    private val pm = "package:/data/app/pk.lockbizz.tv/base.apk"
    private val feat = "feature:android.software.device_admin\nfeature:android.software.leanback"
    private val hex = "a07d5d9d18a921fcb057d6ad0f92a66a3bda9a027c09a5de894a5ce65fa50f5a"

    @Test fun successMeansActivated() =
        assertEquals(TvResult.ACTIVATED, TvSetup.classify(pm, feat, "Success: Device owner set to package pk.lockbizz.tv", ""))

    @Test fun missingAppIsReportedFirst() =
        assertEquals(TvResult.APP_MISSING, TvSetup.classify("", feat, "Success", ""))

    @Test fun alreadyOwnedByLockbizz() = assertEquals(
        TvResult.ALREADY_ACTIVE,
        TvSetup.classify(pm, feat, "java.lang.IllegalStateException: Trying to set the device owner, but device owner is already set.",
            "Device Owner:\n  admin=ComponentInfo{pk.lockbizz.tv/pk.lockbizz.app.LockbizzAdminReceiver}"))

    @Test fun googleAccountBlocks() = assertEquals(
        TvResult.ACCOUNTS,
        TvSetup.classify(pm, feat, "Not allowed to set the device owner because there are already some accounts on the device", ""))

    @Test fun extraUsersBlock() = assertEquals(
        TvResult.USERS,
        TvSetup.classify(pm, feat, "Not allowed to set the device owner because there are already several users on the device", ""))

    @Test fun anotherManagerBlocks() = assertEquals(
        TvResult.OTHER_OWNER,
        TvSetup.classify(pm, feat, "Trying to set the device owner, but device owner is already set.", "Device Owner:\n admin=ComponentInfo{com.other/x}"))

    @Test fun tvWithoutProtectionSupport() =
        assertEquals(TvResult.UNSUPPORTED, TvSetup.classify(pm, "feature:android.software.leanback", "Error: something", ""))

    @Test fun unknownRefusalIsFailure() = assertEquals(TvResult.FAILED, TvSetup.classify(pm, feat, "Error: something", ""))

    @Test fun onlyActivatedStatesAreOk() {
        assertTrue(TvSetup.ok(TvResult.ACTIVATED)); assertTrue(TvSetup.ok(TvResult.ALREADY_ACTIVE))
        assertFalse(TvSetup.ok(TvResult.ACCOUNTS)); assertFalse(TvSetup.ok(TvResult.FAILED))
    }

    @Test fun checksumAcceptsBothSavedForms() {
        assertTrue(TvSetup.checksumMatches(hex, hex.uppercase()))
        assertTrue(TvSetup.checksumMatches(hex, "oH1dnRipIfywV9atD5KmajvamgJ8CaXeiUpc5l-lD1o"))
        assertTrue(TvSetup.checksumMatches(hex, null))
        assertFalse(TvSetup.checksumMatches(hex, hex.replace('a', 'b')))
        assertFalse(TvSetup.checksumMatches("not-a-hash", hex))
    }

    @Test fun apkStartsWithPk() {
        assertTrue(TvSetup.looksLikeApk(byteArrayOf(0x50, 0x4b, 3, 4)))
        assertFalse(TvSetup.looksLikeApk("<htm".toByteArray()))
    }

    @Test fun typedAddresses() {
        assertEquals("192.168.1.25", TvSetup.cleanIp(" 192.168.1.25 "))
        assertEquals("192.168.1.25", TvSetup.cleanIp("۱۹۲.۱۶۸.۱.۲۵"))
        assertNull(TvSetup.cleanIp("192.168.1")); assertNull(TvSetup.cleanIp("192.168.1.256")); assertNull(TvSetup.cleanIp("tv"))
    }

    @Test fun scanCoversTheNetworkButNotThisPhone() {
        val n = TvSetup.neighbours("192.168.43.1")
        assertEquals(253, n.size); assertFalse(n.contains("192.168.43.1")); assertTrue(n.contains("192.168.43.254"))
    }
}
