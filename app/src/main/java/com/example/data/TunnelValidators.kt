package com.example.data

import java.util.Locale

sealed class ValidationResult {
    data object Valid : ValidationResult()
    data class Error(val message: String) : ValidationResult()
}

data class ValidatedServerInput(
    val code: String,
    val name: String,
    val protocol: String,
    val host: String,
    val port: Int,
)

sealed class ServerValidationResult {
    data class Valid(val value: ValidatedServerInput) : ServerValidationResult()
    data class Error(val message: String) : ServerValidationResult()
}

object TunnelValidators {
    private val domainLabelRegex = Regex("^[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?$")
    private val tldRegex = Regex("^[a-zA-Z]{2,63}$")
    private val ipv4Regex = Regex("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$")
    private val hostCharRegex = Regex("^[a-zA-Z0-9.\\-:]+$")

    fun validateRulePattern(raw: String): ValidationResult {
        val input = raw.trim()
        if (input.isEmpty()) {
            return ValidationResult.Error("กรุณากรอกโดเมนหรือ CIDR IP")
        }
        if (input.any { it.isWhitespace() }) {
            return ValidationResult.Error("ห้ามมีช่องว่างในโดเมนหรือ CIDR")
        }

        if (input.contains('/')) {
            val parts = input.split('/')
            if (parts.size != 2) {
                return ValidationResult.Error("รูปแบบ CIDR ไม่ถูกต้อง (เช่น 10.0.0.0/8)")
            }
            val addr = parts[0]
            val prefix = parts[1].toIntOrNull()
                ?: return ValidationResult.Error("รูปแบบ CIDR ไม่ถูกต้อง (เช่น 10.0.0.0/8)")

            return if (addr.contains(':')) {
                if (isValidIpv6(addr) && prefix in 0..128) {
                    ValidationResult.Valid
                } else {
                    ValidationResult.Error("รูปแบบ IPv6 CIDR ไม่ถูกต้อง (เช่น fc00::/7)")
                }
            } else {
                if (isValidIpv4(addr) && prefix in 0..32) {
                    ValidationResult.Valid
                } else {
                    ValidationResult.Error("รูปแบบ IPv4 CIDR ไม่ถูกต้อง (เช่น 10.0.0.0/8)")
                }
            }
        }

        if (input.contains(':')) {
            return if (isValidIpv6(input)) {
                ValidationResult.Valid
            } else {
                ValidationResult.Error("รูปแบบ IPv6 ไม่ถูกต้อง")
            }
        }

        if (input.all { it.isDigit() || it == '.' }) {
            return if (isValidIpv4(input)) {
                ValidationResult.Valid
            } else {
                ValidationResult.Error("รูปแบบ IPv4 ไม่ถูกต้อง (เช่น 192.168.1.1)")
            }
        }

        return if (isValidDomain(input)) {
            ValidationResult.Valid
        } else {
            ValidationResult.Error("รูปแบบโดเมนไม่ถูกต้อง (เช่น example.com)")
        }
    }

    fun validateServerInput(
        code: String,
        name: String,
        protocol: String,
        host: String,
        portText: String,
    ): ServerValidationResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return ServerValidationResult.Error("กรุณากรอกชื่อเซิร์ฟเวอร์")
        }

        val cleanHost = host.trim()
        if (cleanHost.isEmpty()) {
            return ServerValidationResult.Error("กรุณากรอกโฮสต์หรือ IP ของเซิร์ฟเวอร์")
        }
        if (cleanHost.any { it.isWhitespace() } || !isValidHost(cleanHost)) {
            return ServerValidationResult.Error("รูปแบบโฮสต์หรือ IP ไม่ถูกต้อง")
        }

        val port = portText.trim().toIntOrNull()
        if (port == null || port !in 1..65535) {
            return ServerValidationResult.Error("พอร์ตต้องอยู่ระหว่าง 1–65535")
        }

        val cleanCode = code.trim().uppercase(Locale.US).take(3).ifBlank { "NV" }
        val cleanProtocol = protocol.trim().ifBlank { "VLESS · Reality" }

        return ServerValidationResult.Valid(
            ValidatedServerInput(
                code = cleanCode,
                name = cleanName,
                protocol = cleanProtocol,
                host = cleanHost,
                port = port,
            ),
        )
    }

    private fun isValidHost(host: String): Boolean {
        if (host.length > 253 || !hostCharRegex.matches(host)) return false
        if (host.contains(':')) return isValidIpv6(host)
        if (host.all { it.isDigit() || it == '.' }) return isValidIpv4(host)
        return isValidDomain(host) || domainLabelRegex.matches(host)
    }

    private fun isValidDomain(rawDomain: String): Boolean {
        val domain = rawDomain.removePrefix("*.")
        if (domain.length > 253 || !domain.contains('.')) return false
        if (domain.startsWith('.') || domain.endsWith('.')) return false
        val labels = domain.split('.')
        if (labels.size < 2) return false
        val tld = labels.last()
        if (!tldRegex.matches(tld)) return false
        return labels.all { domainLabelRegex.matches(it) }
    }

    private fun isValidIpv4(ip: String): Boolean {
        val match = ipv4Regex.matchEntire(ip) ?: return false
        return (1..4).all { idx ->
            val octet = match.groupValues[idx].toIntOrNull() ?: return false
            octet in 0..255
        }
    }

    private fun isValidIpv6(ip: String): Boolean {
        if (!ip.contains(':') || ip.contains(":::")) return false
        val doubleColonCount = ip.split("::").size - 1
        if (doubleColonCount > 1) return false
        val groups = ip.split(':')
        if (doubleColonCount == 0 && groups.size != 8) return false
        if (groups.size > 8) return false
        val hexGroupRegex = Regex("^[0-9a-fA-F]{1,4}$")
        return groups.all { it.isEmpty() || hexGroupRegex.matches(it) }
    }
}
