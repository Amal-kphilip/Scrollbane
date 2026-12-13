package com.amalkphilip.scrollbane.blocker.engine

object WebsiteBlocker {
    val browserUrlBarIds: Map<String, String> =
        mapOf(
            "com.android.chrome" to "com.android.chrome:id/url_bar",
            "com.brave.browser" to "com.brave.browser:id/url_bar",
            "org.mozilla.firefox" to "org.mozilla.firefox:id/mozac_browser_toolbar_url_view",
            "com.microsoft.emmx" to "com.microsoft.emmx:id/url_bar",
            "com.sec.android.app.sbrowser" to "com.sec.android.app.sbrowser:id/location_bar_edit_text",
        )

    fun extractHost(rawUrl: String): String {
        val cleaned =
            rawUrl
                .trim()
                .lowercase()
                .removePrefix("https://")
                .removePrefix("http://")
                .substringBefore('/')
                .substringBefore('?')
                .substringBefore('#')
                .substringBefore(':')
                .removePrefix("www.")
        return cleaned
    }

    fun findBlockedDomain(
        rawUrl: String,
        blockedDomains: Set<String>,
    ): String? {
        if (blockedDomains.isEmpty()) return null
        val host = extractHost(rawUrl)
        if (host.isBlank() || !host.contains('.')) return null
        return blockedDomains.firstOrNull { domain ->
            val normalized = domain.trim().lowercase().removePrefix("www.")
            host == normalized || host.endsWith(".$normalized")
        }
    }
}
