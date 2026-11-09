package com.example.utils

object UrlUtils {
    /**
     * Normalizes a server URL:
     * - Trims whitespace
     * - Prepends http:// if missing protocol
     * - Removes trailing slashes
     * - Preserves base paths like /sonarr or /radarr
     */
    fun normalizeUrl(rawUrl: String): String {
        var url = rawUrl.trim()
        if (url.isEmpty()) return ""

        if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) {
            url = "http://$url"
        }

        while (url.endsWith("/")) {
            url = url.substring(0, url.length - 1)
        }
        return url
    }

    /**
     * Ensure the base URL has a trailing slash for Retrofit baseUrl requirement.
     */
    fun ensureTrailingSlash(url: String): String {
        val normalized = normalizeUrl(url)
        return if (normalized.endsWith("/")) normalized else "$normalized/"
    }
}
