package com.dinilmusick.ultrstarmada.floks

enum class FloksStatusTone {
    NEUTRAL,
    INFO,
    SUCCESS,
    WARNING,
    DANGER
}

data class FloksStatusBadgeModel(
    val label: String,
    val tone: FloksStatusTone,
    val pulse: Boolean = false
)

enum class FloksButtonVariant {
    PRIMARY,
    SECONDARY,
    GHOST,
    DESTRUCTIVE
}

data class FloksButtonModel(
    val id: String,
    val label: String,
    val variant: FloksButtonVariant = FloksButtonVariant.PRIMARY,
    val enabled: Boolean = true,
    val loading: Boolean = false
)

data class LuthAuthGateModel(
    val title: String,
    val subtitle: String,
    val isAuthenticated: Boolean,
    val accountLabel: String? = null,
    val primaryActionLabel: String = "Sign In"
)

sealed class RichMessageBlock {
    data class Text(val content: String) : RichMessageBlock()
    data class Code(val language: String, val code: String) : RichMessageBlock()
    data class Html(val sanitizedHtml: String) : RichMessageBlock()
}

object RichMessageSanitizer {
    private val SCRIPT_TAG_REGEX = Regex("(?is)<script\\b[^>]*>.*?</script>")
    private val IFRAME_TAG_REGEX = Regex("(?is)<iframe\\b[^>]*>.*?</iframe>")
    private val EVENT_HANDLER_REGEX = Regex("(?is)\\son[a-z]+\\s*=\\s*(?:\"[^\"]*\"|'[^']*'|[^\\s>]+)")
    private val JS_URI_REGEX = Regex("(?is)(javascript|vbscript)\\s*:")

    fun sanitizeHtml(rawHtml: String): String {
        return rawHtml
            .replace(SCRIPT_TAG_REGEX, "")
            .replace(IFRAME_TAG_REGEX, "")
            .replace(EVENT_HANDLER_REGEX, "")
            .replace(JS_URI_REGEX, "blocked:")
            .trim()
    }

    fun toSafeHtmlBlock(rawHtml: String): RichMessageBlock.Html =
        RichMessageBlock.Html(sanitizeHtml(rawHtml))
}

data class AppUpdateBannerModel(
    val currentVersion: String,
    val latestVersion: String,
    val downloadUrl: String,
    val mandatory: Boolean,
    val ctaLabel: String = "Update Now"
)
