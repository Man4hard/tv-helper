package pk.lockbizz.helper

/** The few fixed values this app needs. Change API_BASE if the Lockbizz website moves. */
object Config {
    /** Same address the Lockbizz TV app uses; must end with /api/public/ */
    const val API_BASE = "https://lockbizz.tayyabali796.workers.dev/api/public/"
    const val TV_PACKAGE = "pk.lockbizz.tv"
    const val TV_ADMIN = "pk.lockbizz.tv/pk.lockbizz.app.LockbizzAdminReceiver"
    /** The port a TV listens on when debugging over the network is switched on. */
    const val TV_PORT = 5555
}
