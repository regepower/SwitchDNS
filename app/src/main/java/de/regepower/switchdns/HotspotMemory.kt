package de.regepower.switchdns

/**
 * Remembers which Wi-Fi connections are login hotspots, until they are left.
 * A real hotspot asks for the login before it ever had internet. Android also reports a login
 * page for a moment on normal Wi-Fi (router hiccup, blocked check); remembering that kept the
 * DNS paused at home until SwitchDNS was switched off and on.
 * [N] is android.net.Network (generic so the logic can be checked without Android).
 */
class HotspotMemory<N> {
    private val hotspots = HashSet<N>()
    private val hadInternet = HashSet<N>()

    fun update(network: N, captive: Boolean, validated: Boolean) {
        if (captive && network !in hadInternet) hotspots.add(network)
        if (validated && !captive) hadInternet.add(network)
    }

    fun lost(network: N) {
        hotspots.remove(network)
        hadInternet.remove(network)
    }

    /** "Weiter": use SwitchDNS on the current hotspot after all. */
    fun release() {
        hotspots.clear()
    }

    fun clear() {
        hotspots.clear()
        hadInternet.clear()
    }

    fun any(): Boolean = hotspots.isNotEmpty()
}
