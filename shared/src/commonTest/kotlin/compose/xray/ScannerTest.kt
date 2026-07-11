package compose.xray

import compose.xray.scanner.AnalyzerService
import compose.xray.scanner.TechnologyDetector
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertEquals

class ScannerTest {
    private val detector = TechnologyDetector()
    private val service = AnalyzerService()

    @Test
    fun testUrlMatrixGeneration() {
        val domainMatrix = service.generateUrlMatrix("example.com")
        assertTrue(domainMatrix.contains("https://www.example.com"))
        assertTrue(domainMatrix.contains("https://example.com"))
        assertTrue(domainMatrix.contains("http://www.example.com"))
        assertTrue(domainMatrix.contains("http://example.com"))

        val ipMatrix = service.generateUrlMatrix("1.1.1.1")
        assertTrue(ipMatrix.contains("https://1.1.1.1"))
        assertTrue(ipMatrix.contains("http://1.1.1.1"))
        assertTrue(!ipMatrix.contains("https://www.1.1.1.1"))

        val pathMatrix = service.generateUrlMatrix("https://github.com/user/repo")
        assertTrue(pathMatrix.contains("https://github.com/user/repo"))
        assertTrue(pathMatrix.contains("https://www.github.com/user/repo"))
    }

    @Test
    fun testDomainExtraction() {
        assertEquals("example.com", service.extractPureDomain("https://www.example.com/path"))
        assertEquals("example.com", service.extractPureDomain("http://example.com:8080/"))
        assertEquals("example.com", service.extractPureDomain("HTTPS://WWW.EXAMPLE.COM"))
        assertEquals("1.1.1.1", service.extractPureDomain("1.1.1.1"))
    }

    @Test
    fun testWordPressDetection() {
        println("Running testWordPressDetection")
        val html = "<html><head><meta name=\"generator\" content=\"WordPress 6.0\"></head><body></body></html>"
        val detected = detector.analyze(html)
        assertTrue(detected.any { it.name == "WordPress" }, "Should detect WordPress. Detected: ${detected.map { it.name }}")
    }

    @Test
    fun testReactDetection() {
        val html = "<div id=\"root\" data-reactroot=\"\"></div>"
        val detected = detector.analyze(html)
        assertTrue(detected.any { it.name == "React" }, "Should detect React")
    }

    @Test
    fun testMultipleDetection() {
        val html = """
            <html>
                <script src="jquery.min.js"></script>
                <link rel="stylesheet" href="bootstrap.min.css">
            </html>
        """.trimIndent()
        val detected = detector.analyze(html)
        assertTrue(detected.any { it.name == "jQuery" }, "Should detect jQuery")
        assertTrue(detected.any { it.name == "Bootstrap" }, "Should detect Bootstrap")
    }
}
