package com.dinilmusick.ultrstarmada.floks

import com.dinilmusick.ultrstarmada.frnl.ComponentState
import com.dinilmusick.ultrstarmada.frnl.FrnlThemeTokens
import com.dinilmusick.ultrstarmada.gut.GutResult
import com.dinilmusick.ultrstarmada.krnl.TelemetryController
import com.dinilmusick.ultrstarmada.krnl.TelemetryLevel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FloksTest {
    @Test
    fun `RichMessageSanitizer strips scripts iframes and event handlers`() {
        val dirty = """<div onclick="alert(1)"><script>steal()</script><a href="javascript:evil()">hi</a></div>"""
        val clean = RichMessageSanitizer.sanitizeHtml(dirty)
        assertFalse(clean.contains("<script", ignoreCase = true))
        assertFalse(clean.contains("onclick", ignoreCase = true))
        assertFalse(clean.contains("javascript:", ignoreCase = true))
        assertTrue(clean.contains("blocked:evil()"))

        val emptyRes = RichMessageSanitizer.toSafeHtmlBlockResult("<script>only()</script>")
        assertTrue(emptyRes is GutResult.Err)
    }

    @Test
    fun `UI models preserve defaults`() {
        val badge = FloksStatusBadgeModel("Online", FloksStatusTone.SUCCESS, pulse = true)
        val gate = LuthAuthGateModel("Sign in", "Connect your account", isAuthenticated = false)
        assertEquals(FloksStatusTone.SUCCESS, badge.tone)
        assertFalse(gate.isAuthenticated)
    }

    @Test
    fun `AppUpdateBannerModel validates semver and https url via GutKT`() {
        val valid = AppUpdateBannerModel.fromRelease(
            currentVersion = "1.0.0",
            latestVersion = "1.2.0",
            downloadUrl = "https://releases.dinilmusick.com/app/1.2.0"
        )
        assertTrue(valid is GutResult.Ok)

        val invalidUrl = AppUpdateBannerModel.fromRelease(
            currentVersion = "1.0.0",
            latestVersion = "1.2.0",
            downloadUrl = "http://insecure.example.com"
        )
        assertTrue(invalidUrl is GutResult.Err)
    }

    @Test
    fun `FloksUiCoordinator builds Frnl surface and records Krnl telemetry`() {
        val telemetry = TelemetryController(initialLevel = TelemetryLevel.STANDARD)
        val coordinator = FloksUiCoordinator(telemetry)
        val badge = FloksStatusBadgeModel("Connected", FloksStatusTone.INFO)
        val gate = LuthAuthGateModel("Account", "Signed in", isAuthenticated = true, accountLabel = "dinil")
        val banner = (AppUpdateBannerModel.fromRelease("1.0.0", "2.0.0", "https://example.com/app") as GutResult.Ok).value

        val res = coordinator.buildSurface(
            scopeId = "home",
            tokens = FrnlThemeTokens.DefaultLight,
            statusBadge = badge,
            authGate = gate,
            updateBannerState = ComponentState.Ready(banner)
        )
        assertTrue(res is GutResult.Ok)
        coordinator.recordButtonAction(FloksButtonModel("upgrade", "Upgrade"))
        assertEquals(2, telemetry.records().size)
    }
}
