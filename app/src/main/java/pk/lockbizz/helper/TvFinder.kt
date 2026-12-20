package pk.lockbizz.helper

import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.util.Collections
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Finds TVs on the same Wi-Fi (or this phone's hotspot) that have network debugging switched on. */
object TvFinder {
    /** This phone's own addresses on Wi-Fi and hotspot. Mobile-data addresses are not private, so they drop out. */
    fun ownAddresses(): List<String> = try {
        Collections.list(NetworkInterface.getNetworkInterfaces())
            .filter { it.isUp && !it.isLoopback }
            .flatMap { Collections.list(it.inetAddresses) }
            .filterIsInstance<Inet4Address>()
            .filter { it.isSiteLocalAddress }
            .mapNotNull { it.hostAddress }
            .distinct()
    } catch (e: Exception) {
        emptyList()
    }

    private fun open(host: String, timeoutMs: Int): Boolean = try {
        Socket().use { it.connect(InetSocketAddress(host, Config.TV_PORT), timeoutMs); true }
    } catch (e: Exception) {
        false
    }

    /** Addresses that answer on the TV debugging port. Takes a few seconds. */
    fun scan(): List<String> {
        val targets = ownAddresses().flatMap { TvSetup.neighbours(it) }.distinct()
        if (targets.isEmpty()) return emptyList()
        val found = Collections.synchronizedList(mutableListOf<String>())
        val pool = Executors.newFixedThreadPool(48)
        targets.forEach { host -> pool.execute { if (open(host, 700)) found.add(host) } }
        pool.shutdown()
        pool.awaitTermination(25, TimeUnit.SECONDS)
        pool.shutdownNow()
        return found.sorted()
    }
}
