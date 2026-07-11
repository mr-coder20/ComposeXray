package compose.xray.model

import kotlinx.serialization.Serializable

@Serializable
enum class RiskLevel {
    SAFE, CAUTION, DANGEROUS, CRITICAL, LEGACY
}

@Serializable
data class Technology(
    val name: String,
    val category: String,
    val version: String? = null,
    val description: String? = null,
    val riskLevel: RiskLevel = RiskLevel.SAFE,
    val vulnerableVersions: String? = null,
    val cveId: String? = null
)

@Serializable
data class ScanResult(
    val domain: String,
    val ip: String? = null,
    val serverLocation: String? = null,
    val technologies: List<Technology> = emptyList(),
    val securityHeaders: List<SecurityHeader> = emptyList(),
    val dnsRecords: Map<String, List<String>> = emptyMap()
)

@Serializable
data class SecurityHeader(
    val name: String,
    val value: String,
    val status: HeaderStatus,
    val description: String
)

enum class HeaderStatus {
    SECURE, WARNING, MISSING
}
