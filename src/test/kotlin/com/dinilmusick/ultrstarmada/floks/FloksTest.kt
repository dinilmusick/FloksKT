package com.dinilmusick.ultrstarmada.floks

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
    }

    @Test
    fun `UI models preserve defaults`() {
        val badge = FloksStatusBadgeModel("Online", FloksStatusTone.SUCCESS, pulse = true)
        val gate = LuthAuthGateModel("Sign in", "Connect your account", isAuthenticated = false)
        assertEquals(FloksStatusTone.SUCCESS, badge.tone)
        assertFalse(gate.isAuthenticated)
    }
}
