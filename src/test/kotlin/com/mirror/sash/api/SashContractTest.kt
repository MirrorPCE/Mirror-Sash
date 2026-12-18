// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.sash.api

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SashContractTest {

    @Test
    fun `Sash security invariants and canonical JSON schema ID are enforced`() {
        assertEquals("1.0.0", SashSecurityInvariantSpec.SPEC_VERSION)
        assertEquals("webview_summary", SashSecurityInvariantSpec.SPEAKER_WEBVIEW_SUMMARY)
        assertEquals(0x00000008, SashSecurityInvariantSpec.bubbleOverlayWindowFlags(urlInputExpanded = false))
        assertEquals(0, SashSecurityInvariantSpec.bubbleOverlayWindowFlags(urlInputExpanded = true))
        assertEquals(0x00002000, SashSecurityInvariantSpec.hostActivitySecureFlagMask(blindfoldActive = true))
        assertEquals(0, SashSecurityInvariantSpec.hostActivitySecureFlagMask(blindfoldActive = false))
        assertEquals(40, SashSecurityInvariantSpec.MAX_VIEWPORT_INTERACTIVE_ITEMS)

        val schemaFile = File("schemas/sash_session_v1.schema.json")
        assertTrue(schemaFile.isFile, "Expected Sash schema at schemas/sash_session_v1.schema.json")
        val text = schemaFile.readText()
        assertTrue(text.contains("\"\$id\": \"https://mirrorpce.com/schemas/sash_session_v1.schema.json\""))
    }

    @Test
    fun `SystemBrowserFallbackSashController fails closed on PORT_4, pseudo-schemes, and SSRF while handing off valid HTTPS`() {
        val handedOffUrls = mutableListOf<String>()
        val fallback = SystemBrowserFallbackSashController(
            SashHostConfig(
                initialPort4Enabled = false,
                externalLauncher = { _, uri ->
                    handedOffUrls += uri
                    true
                },
            ),
        )

        val closed = fallback.openCleanWindow("t1", "https://mirrorpce.com")
        assertTrue(closed is SashOpenOutcome.Blocked)
        assertEquals("PORT_4_CLOSED", closed.reasonCode)
        assertTrue(handedOffUrls.isEmpty())

        fallback.setPort4Enabled(true)

        for (unsafe in listOf(
            "javascript:alert(1)",
            "file:///etc/passwd",
            "content://sms/inbox",
            "http://127.0.0.1:8080/admin",
        )) {
            val blocked = fallback.openCleanWindow("t2", unsafe, allowExplicitLocalAddress = false)
            assertTrue(blocked is SashOpenOutcome.Blocked, "Expected Blocked for $unsafe")
        }
        assertTrue(handedOffUrls.isEmpty())

        val ok = fallback.openCleanWindow("t3", "https://mirrorpce.com/pce")
        assertTrue(ok is SashOpenOutcome.HandedOffSystemBrowser)
        assertEquals(listOf("https://mirrorpce.com/pce"), handedOffUrls)
        assertNull(fallback.obtainPlatformWebView(Any()))
        assertNull(fallback.capturePreMaskedViewportPlatformBitmap())
        fallback.close()
    }
}
