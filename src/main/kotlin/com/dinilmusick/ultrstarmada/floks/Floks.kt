package com.dinilmusick.ultrstarmada.floks

import com.dinilmusick.ultrstarmada.frnl.ComponentState
import com.dinilmusick.ultrstarmada.frnl.FrnlScope
import com.dinilmusick.ultrstarmada.frnl.FrnlThemeTokens
import com.dinilmusick.ultrstarmada.gut.GutError
import com.dinilmusick.ultrstarmada.gut.GutResult
import com.dinilmusick.ultrstarmada.gut.GutStrings
import com.dinilmusick.ultrstarmada.gut.Semver
import com.dinilmusick.ultrstarmada.gut.UrlValidator
import com.dinilmusick.ultrstarmada.krnl.TelemetryController
import com.dinilmusick.ultrstarmada.krnl.TelemetryLevel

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

    fun toSafeHtmlBlockResult(rawHtml: String): GutResult<RichMessageBlock.Html> {
        val cleaned = sanitizeHtml(rawHtml)
        if (GutStrings.isBlankOrEmpty(cleaned)) {
            return GutResult.Err(GutError("EMPTY_HTML", "Sanitized HTML content is empty"))
        }
        return GutResult.Ok(RichMessageBlock.Html(cleaned))
    }
}

data class AppUpdateBannerModel(
    val currentVersion: String,
    val latestVersion: String,
    val downloadUrl: String,
    val mandatory: Boolean,
    val ctaLabel: String = "Update Now"
) {
    companion object {
        fun fromRelease(
            currentVersion: String,
            latestVersion: String,
            downloadUrl: String,
            mandatory: Boolean = false,
            ctaLabel: String = "Update Now"
        ): GutResult<AppUpdateBannerModel> {
            val current = when (val res = Semver.parse(currentVersion)) {
                is GutResult.Err -> return res
                is GutResult.Ok -> res.value
            }
            val latest = when (val res = Semver.parse(latestVersion)) {
                is GutResult.Err -> return res
                is GutResult.Ok -> res.value
            }
            val safeUrl = when (val res = UrlValidator.validateHttps(downloadUrl)) {
                is GutResult.Err -> return res
                is GutResult.Ok -> res.value
            }
            if (GutStrings.isBlankOrEmpty(ctaLabel)) {
                return GutResult.Err(GutError("EMPTY_CTA_LABEL", "ctaLabel must not be blank"))
            }

            return GutResult.Ok(
                AppUpdateBannerModel(
                    currentVersion = current.toString(),
                    latestVersion = latest.toString(),
                    downloadUrl = safeUrl,
                    mandatory = mandatory,
                    ctaLabel = ctaLabel.trim()
                )
            )
        }
    }
}

data class FloksSurfaceModel(
    val scope: FrnlScope,
    val statusBadge: FloksStatusBadgeModel,
    val authGate: LuthAuthGateModel,
    val updateBannerState: ComponentState<AppUpdateBannerModel> = ComponentState.Idle
)

class FloksUiCoordinator(
    private val telemetry: TelemetryController? = null
) {
    fun buildSurface(
        scopeId: String,
        tokens: FrnlThemeTokens = FrnlThemeTokens.DefaultDark,
        statusBadge: FloksStatusBadgeModel,
        authGate: LuthAuthGateModel,
        updateBannerState: ComponentState<AppUpdateBannerModel> = ComponentState.Idle
    ): GutResult<FloksSurfaceModel> {
        if (GutStrings.isBlankOrEmpty(scopeId)) {
            return GutResult.Err(GutError("INVALID_SCOPE_ID", "Surface scope ID must not be blank"))
        }
        val surface = FloksSurfaceModel(
            scope = FrnlScope(id = scopeId, tokens = tokens),
            statusBadge = statusBadge,
            authGate = authGate,
            updateBannerState = updateBannerState
        )
        telemetry?.record(
            event = "floks.surface.rendered",
            requiredLevel = TelemetryLevel.STANDARD,
            attributes = mapOf(
                "scopeId" to scopeId,
                "authenticated" to authGate.isAuthenticated.toString()
            )
        )
        return GutResult.Ok(surface)
    }

    fun recordButtonAction(button: FloksButtonModel) {
        if (!button.enabled) return
        telemetry?.record(
            event = "floks.button.clicked",
            requiredLevel = TelemetryLevel.STANDARD,
            attributes = mapOf(
                "buttonId" to button.id,
                "variant" to button.variant.name.lowercase()
            )
        )
    }
}
