package compose.xray.scanner

import compose.xray.model.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.statement.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.coroutines.*
import kotlin.time.Duration.Companion.milliseconds

@Serializable
private data class AllOriginsResponse(val contents: String, val status: Map<String, String>? = null)

@Serializable
private data class ScanResponse(val body: String, val headers: Map<String, String> = emptyMap())

@Serializable
private data class IpApiResponse(
    val ip: String? = null,
    val query: String? = null,
    val country: String? = null,
    val country_name: String? = null,
    val city: String? = null,
    val isp: String? = null,
    val org: String? = null
)

@Serializable
private data class DnsResponse(val Answer: List<DnsAnswer>? = null)

@Serializable
private data class DnsAnswer(val name: String, val type: Int, val data: String)

class AnalyzerService {
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
    private val client = HttpClient {
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) { 
            requestTimeoutMillis = 20000 
            connectTimeoutMillis = 15000 
            socketTimeoutMillis = 20000
        }
        defaultRequest {
            header(HttpHeaders.UserAgent, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
        }
    }
    
    private val detector = TechnologyDetector()

    fun close() {
        client.close()
    }

    suspend fun analyzeUrl(userInput: String): Result<ScanResult> = withContext(Dispatchers.Default) {
        val input = userInput.trim()
        
        // 1. Extract Domain for Infrastructure (DNS/IP)
        val domain = extractPureDomain(input)
        if (domain.isEmpty() || domain == "http" || domain == "https") {
            return@withContext Result.failure(Exception("INVALID_SIGNATURE\n\nREQUIRED: domain.com"))
        }

        // 2. Generate Deep Variations Matrix
        val variations = generateUrlMatrix(input)
        
        // --- ASYNC EXECUTION PIPELINE ---
        val dnsJob = async { fetchDnsRecords(domain) }
        val scanJob = async { executeCompetitiveScan(variations) }

        val dnsRecords = dnsJob.await()
        val scanResponse = scanJob.await()
        
        // Use detected IP from DNS if available for more accurate GEO lookup
        val targetForGeo = dnsRecords["A"]?.firstOrNull() ?: domain
        val ipInfo = fetchIpInfo(targetForGeo)

        val html = scanResponse.body
        val technologies = if (html.isNotEmpty()) detector.analyze(html).toMutableList() else mutableListOf()
        
        // Add WAF Markers if detected in blocked responses
        if (html.contains("Cloudflare", true) && (html.contains("Ray ID", true) || html.contains("__cf_bm"))) {
            technologies.add(0, Technology("Cloudflare WAF", "Security", description = "Target node is shielded by Cloudflare."))
        } else if (html.contains("Access Denied", true) || html.contains("captcha", true)) {
            technologies.add(0, Technology("DDoS Protection", "Security", description = "Target site is filtering automated probes."))
        }

        if (html.isEmpty() && dnsRecords.isEmpty() && ipInfo == null) {
            return@withContext Result.failure(Exception("TARGET_UNREACHABLE"))
        }

        // --- SECURITY HEADER AUDIT (META + PROXY HEADERS) ---
        val headers = mutableListOf<SecurityHeader>()
        val checkHeader = { name: String, desc: String ->
            // Check in HTTP headers (if proxy relayed them) OR in Meta tags
            val inHeaders = scanResponse.headers.keys.any { it.equals(name, ignoreCase = true) }
            val inMeta = html.contains("http-equiv=\"$name\"", ignoreCase = true) || 
                         html.contains("http-equiv='$name'", ignoreCase = true)
            
            val found = inHeaders || inMeta
            headers.add(SecurityHeader(
                name = name,
                value = if (found) "PROTECTION_ACTIVE" else "NOT_DETECTED",
                status = if (found) HeaderStatus.SECURE else HeaderStatus.MISSING,
                description = desc
            ))
        }

        checkHeader("Content-Security-Policy", "Defends against XSS and injection attacks.")
        checkHeader("Strict-Transport-Security", "Forces HTTPS connections for all users.")
        checkHeader("X-Frame-Options", "Prevents clickjacking by disabling site embedding.")
        checkHeader("X-Content-Type-Options", "Blocks MIME-type sniffing vulnerabilities.")

        Result.success(ScanResult(
            domain = domain,
            ip = ipInfo?.ip ?: ipInfo?.query,
            serverLocation = ipInfo?.let { 
                val city = it.city ?: "UNKNOWN"
                val country = it.country_name ?: it.country ?: "UNKNOWN"
                val isp = it.org ?: it.isp ?: "UNKNOWN"
                "$city, $country ($isp)"
            },
            technologies = technologies.distinctBy { it.name },
            securityHeaders = headers,
            dnsRecords = dnsRecords
        ))
    }

    internal fun extractPureDomain(input: String): String {
        var low = input.lowercase().trim()
        if (low.startsWith("https://")) low = low.substring(8)
        if (low.startsWith("http://")) low = low.substring(7)
        if (low.startsWith("www.")) low = low.substring(4)
        return low.split("/")[0].split(":")[0]
    }

    /**
     * Exhaustive URL variant generator.
     * Ensures all combinations of http/https and www/non-www are tried while preserving path.
     */
    internal fun generateUrlMatrix(input: String): List<String> {
        val protocols = listOf("https://", "http://")
        
        val trimmed = input.trim()
        val hasProto = trimmed.contains("://", ignoreCase = true)
        val afterProto = if (hasProto) trimmed.substringAfter("://") else trimmed
        val domainWithPrefix = afterProto.substringBefore("/")
        
        val lowDomain = domainWithPrefix.lowercase()
        val pureDomain = if (lowDomain.startsWith("www.")) domainWithPrefix.substring(4) else domainWithPrefix
        
        // Don't add www to IP addresses
        val isIp = pureDomain.split(".").all { it.toIntOrNull() != null } && pureDomain.split(".").size == 4
        val prefixes = if (isIp) listOf("") else listOf("www.", "")
        
        val path = if (afterProto.contains("/")) "/" + afterProto.substringAfter("/") else ""

        val matrix = mutableListOf<String>()
        for (proto in protocols) {
            for (pre in prefixes) {
                matrix.add("$proto$pre$pureDomain$path")
            }
        }
        return matrix.distinct()
    }

    private suspend fun executeCompetitiveScan(urls: List<String>): ScanResponse = supervisorScope {
        val proxies = listOf(
            "https://api.allorigins.win/get?url=",
            "https://api.codetabs.com/v1/proxy?quest=",
            "https://corsproxy.io/?"
        )

        val resultDeferred = CompletableDeferred<ScanResponse>()
        
        for (target in urls) {
            for (proxy in proxies) {
                launch {
                    try {
                        val finalUrl = if (proxy.contains("codetabs")) proxy + target else proxy + target.encodeURLParameter()
                        
                        val response = withTimeout(12000.milliseconds) {
                            client.get(finalUrl)
                        }
                        
                        if (response.status.isSuccess() && !resultDeferred.isCompleted) {
                            val raw = response.bodyAsText()
                            val cleanBody: String = if (proxy.contains("allorigins")) {
                                try {
                                    val decoded = json.decodeFromString<AllOriginsResponse>(raw)
                                    decoded.contents
                                } catch (e: Exception) { "" }
                            } else {
                                raw
                            }

                            var headers = emptyMap<String, String>()
                            if (!proxy.contains("allorigins")) {
                                headers = response.headers.entries().associate { it.key to it.value.joinToString(", ") }
                            }
                            
                            if (cleanBody.length > 50 && (cleanBody.contains("<html", true) || cleanBody.contains("<body", true) || cleanBody.contains("<script", true))) {
                                if (!resultDeferred.isCompleted) {
                                    resultDeferred.complete(ScanResponse(cleanBody, headers))
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // Silent catch to prevent AbortError popups
                    }
                }
            }
        }

        val winner = withTimeoutOrNull(22000.milliseconds) {
            resultDeferred.await()
        } ?: ScanResponse("")
        
        // IMPORTANT: We do NOT manually cancel the individual jobs here.
        // Let them finish or timeout on their own to avoid the browser's AbortError overlay.
        
        winner
    }

    private suspend fun fetchIpInfo(target: String): IpApiResponse? {
        // Try multiple providers for redundancy
        val providers = listOf(
            "https://ipapi.co/$target/json/",
            "https://ip-api.com/json/$target",
            "https://freeipapi.com/api/json/$target"
        )

        for (url in providers) {
            try {
                val response = client.get(url)
                if (response.status.isSuccess()) {
                    val raw = response.bodyAsText()
                    val decoded = json.decodeFromString<IpApiResponse>(raw)
                    // Ensure we got actual data
                    if (decoded.country != null || decoded.country_name != null) return decoded
                }
            } catch (e: Exception) {
                // Continue to next provider
            }
        }
        return null
    }

    private suspend fun fetchDnsRecords(domain: String): Map<String, List<String>> = coroutineScope {
        val types = mapOf("A" to 1, "MX" to 15, "TXT" to 16)
        types.map { (name, type) ->
            async {
                try {
                    val resp = client.get("https://dns.google/resolve?name=$domain&type=$type").body<DnsResponse>()
                    resp.Answer?.let { name to it.map { a -> a.data.trim('"') } }
                } catch (e: Exception) { null }
            }
        }.awaitAll().filterNotNull().toMap()
    }
}
