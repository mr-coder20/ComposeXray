package compose.xray

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.window

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val params = window.location.search
    val initialUrl = if (params.startsWith("?target=")) {
        params.substringAfter("?target=")
    } else if (params.startsWith("?url=")) {
        params.substringAfter("?url=")
    } else {
        null
    }

    ComposeViewport {
        App(initialUrl = initialUrl)
    }
}
