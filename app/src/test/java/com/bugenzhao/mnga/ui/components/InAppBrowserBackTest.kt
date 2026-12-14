package com.bugenzhao.mnga.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InAppBrowserBackTest {

    @Test
    fun unwindsWebViewHistoryBeforeDismissingSheet() {
        val history = mutableListOf("https://example.com/a", "https://example.com/b")
        var dismissed = false

        // First back pops inner WebView history without dismissing the sheet.
        handleInAppBrowserBack(
            canGoBack = { history.size > 1 },
            goBack = { history.removeAt(history.lastIndex) },
            onDismiss = { dismissed = true },
        )
        assertEquals(listOf("https://example.com/a"), history)
        assertFalse(dismissed)

        // Second back is at the WebView root page, so it dismisses the sheet.
        handleInAppBrowserBack(
            canGoBack = { history.size > 1 },
            goBack = { history.removeAt(history.lastIndex) },
            onDismiss = { dismissed = true },
        )
        assertEquals(listOf("https://example.com/a"), history)
        assertTrue(dismissed)
    }
}
