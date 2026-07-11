package compose.xray

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform