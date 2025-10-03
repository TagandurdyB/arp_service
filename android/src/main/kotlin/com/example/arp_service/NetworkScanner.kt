package com.example.arp_service


import android.content.Context
import android.net.wifi.WifiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.FileReader
import java.net.InetSocketAddress
import java.net.Socket

class NetworkScanner(private val context: Context) {
    private fun readArp(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        try {
        BufferedReader(FileReader("/proc/net/arp")).use { br ->
        br.forEachLine { line ->
        val parts = line.trim().split(Regex("\\s+"))
        if (parts.size >= 4 && parts[0] != "IP" && parts[3] != "00:00:00:00:00:00") {
        map[parts[0]] = parts[3]
        }
        }
        }
        } catch (_: Exception) {}
        return map
    }

    private fun getLocalIpAndPrefix(): Pair<String, Int>? {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return null
        val info = wm.connectionInfo ?: return null
        val ipInt = info.ipAddress
        val ip = listOf(
        ipInt and 0xff,
        (ipInt shr 8) and 0xff,
        (ipInt shr 16) and 0xff,
        (ipInt shr 24) and 0xff
        ).joinToString(".")
        val netmaskInt = wm.dhcpInfo?.netmask ?: 0xFFFFFF00.toInt()
        val prefix = Integer.bitCount(netmaskInt)
        return ip to (if (prefix == 0) 24 else prefix)
    }

    private fun ipToInt(ip: String): Int = ip.split(".").map { it.toInt() }
    .fold(0) { acc, octet -> (acc shl 8) or (octet and 0xff) }
            
            
    private fun intToIp(i: Int): String = listOf(
        (i shr 24) and 0xff,
        (i shr 16) and 0xff,
        (i shr 8) and 0xff,
        i and 0xff
        ).joinToString(".")
        
        
    private fun isTcpOpen(ip: String, port: Int = 80, timeoutMs: Int = 200): Boolean {
        return try {
        Socket().use { socket ->
        socket.connect(InetSocketAddress(ip, port), timeoutMs)
        true
        }
        } catch (_: Exception) {
        false
        }
    }


    suspend fun scan(timeoutMs: Int = 200, maxConcurrency: Int = 64): List<Map<String, Any?>> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Map<String, Any?>>()
        
        
        val arp = readArp()
        val local = getLocalIpAndPrefix() ?: return@withContext emptyList()
        val (localIp, prefix) = local
        val ipInt = ipToInt(localIp)
        val mask = if (prefix == 32) -1 else (0xffffffff.toInt() shl (32 - prefix))
        val network = ipInt and mask
        val broadcast = network or mask.inv()
        
        
        val start = network + 1
        val end = broadcast - 1
        
        
        val ips = mutableListOf<String>()
        for (i in start..end) ips.add(intToIp(i))
        
        
        // Add ARP-known hosts first
        for ((ip, mac) in arp) {
        results.add(mapOf(
        "ip" to ip,
        "mac" to mac,
        "detection" to listOf("arp"),
        "open_ports" to listOf<Int>(),
        "rtt_ms" to null
        ))
        }
        
        
        val toScan = ips.filter { !arp.containsKey(it) }
        val chunked = toScan.chunked(maxConcurrency)
        
        
        for (chunk in chunked) {
        val deferred = chunk.map { ip ->
        async {
        val portsToTry = listOf(80, 443, 22)
        val open = portsToTry.filter { p -> isTcpOpen(ip, p, timeoutMs) }
        if (open.isNotEmpty()) {
        mapOf(
        "ip" to ip,
        "mac" to null,
        "detection" to listOf("tcp"),
        "open_ports" to open,
        "rtt_ms" to null
        )
        } else null
        }
        }
        val chunkResults = deferred.awaitAll().filterNotNull()
        results.addAll(chunkResults)
        }
        
        
        results
    }
 
}