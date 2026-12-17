package com.example.data

import com.example.ui.theme.ThemePreference
import com.squareup.moshi.JsonClass

enum class TunnelDestination(val route: String) {
    HOME("home"),
    SERVERS("servers"),
    RULES("rules"),
    SETTINGS("settings"),
}

enum class ServerFilter(val label: String) {
    ALL("ทั้งหมด"),
    FAST("เร็ว"),
    REALITY("Reality"),
}

enum class SelectionMode(val label: String) {
    AUTO("อัตโนมัติ"),
    MANUAL("เลือกเอง"),
}

enum class RoutingMode(val label: String, val description: String) {
    DIRECT("ตรง", "ทุกการเชื่อมต่อผ่านทางตรง ไม่ใช้พร็อกซี"),
    RULE("ตามกฎ", "กฎจะตัดสินว่าแต่ละการเชื่อมต่อไปทางไหน"),
    GLOBAL("ทั้งหมด", "ทุกการเชื่อมต่อผ่านเซิร์ฟเวอร์ที่เลือก"),
}

enum class RuleAction(val label: String) {
    DIRECT("ตรง"),
    PROXY("พร็อกซี"),
    BLOCK("บล็อก"),
}

enum class DnsPreset(val label: String, val address: String) {
    CLOUDFLARE("Cloudflare", "1.1.1.1"),
    GOOGLE("Google", "8.8.8.8"),
    ADGUARD("AdGuard", "94.140.14.14"),
    QUAD9("Quad9", "9.9.9.9"),
}

@JsonClass(generateAdapter = true)
data class ServerNode(
    val id: String,
    val code: String,
    val name: String,
    val protocol: String,
    val subDetail: String? = null,
    val host: String = "",
    val port: Int = 443,
    val pingMs: Int? = null,
    val lastProbeFailed: Boolean = false,
    val isFast: Boolean = false,
    val isReality: Boolean = false,
    val isCustom: Boolean = false,
) {
    val fullSubtitle: String
        get() = if (subDetail.isNullOrBlank()) protocol else "$protocol · $subDetail"

    val pingLabel: String
        get() = when {
            host.isBlank() -> "ไม่ได้ตั้งค่า"
            pingMs != null -> "$pingMs ms"
            lastProbeFailed -> "timeout"
            else -> "ยังไม่ได้วัด"
        }

    val isGoodPing: Boolean
        get() = host.isNotBlank() && pingMs != null && pingMs <= 60
}

@JsonClass(generateAdapter = true)
data class TunnelRule(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val action: RuleAction,
    val enabled: Boolean,
    val isCustom: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class TunnelSettings(
    val autoConnect: Boolean = false,
    val tunMode: Boolean = true,
    val bypassLan: Boolean = true,
    val ipv6Enabled: Boolean = false,
    val muxEnabled: Boolean = true,
    val dnsPreset: DnsPreset = DnsPreset.CLOUDFLARE,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val reduceMotion: Boolean = false,
)

object DefaultTunnelData {
    val servers: List<ServerNode> = listOf(
        ServerNode(
            id = "hk-01",
            code = "HK",
            name = "Hong Kong 01",
            protocol = "VLESS · Reality",
            subDetail = "2 วัน",
            pingMs = null,
            isFast = true,
            isReality = true,
        ),
        ServerNode(
            id = "sg-02",
            code = "SG",
            name = "Singapore 02",
            protocol = "Hysteria2",
            pingMs = null,
            isFast = true,
            isReality = false,
        ),
        ServerNode(
            id = "jp-03",
            code = "JP",
            name = "Tokyo 03",
            protocol = "Trojan",
            pingMs = null,
            isFast = false,
            isReality = false,
        ),
        ServerNode(
            id = "us-04",
            code = "US",
            name = "Los Angeles 04",
            protocol = "Shadowsocks",
            pingMs = null,
            isFast = false,
            isReality = false,
        ),
    )

    val rules: List<TunnelRule> = listOf(
        TunnelRule(
            id = "rule-th-direct",
            badge = "D",
            title = "โดเมนในประเทศ",
            subtitle = ".th · ผ่านทางตรง",
            action = RuleAction.DIRECT,
            enabled = true,
        ),
        TunnelRule(
            id = "rule-lan-ip",
            badge = "IP",
            title = "IP ภายในเครื่อง",
            subtitle = "192.168.0.0/16 · ผ่านทางตรง",
            action = RuleAction.DIRECT,
            enabled = true,
        ),
        TunnelRule(
            id = "rule-adblock",
            badge = "AD",
            title = "บล็อกโฆษณา",
            subtitle = "ปฏิเสธการเชื่อมต่อ",
            action = RuleAction.BLOCK,
            enabled = true,
        ),
        TunnelRule(
            id = "rule-ai",
            badge = "AI",
            title = "บริการ AI",
            subtitle = "ผ่านเซิร์ฟเวอร์ Singapore 02",
            action = RuleAction.PROXY,
            enabled = false,
        ),
    )
}
