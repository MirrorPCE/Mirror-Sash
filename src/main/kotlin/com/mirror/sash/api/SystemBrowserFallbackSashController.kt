/*
 * Copyright 2026 JadeAurum (MirrorPCE)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.mirror.sash.api

import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Clean open-source system-browser fallback implementation of [MirrorSashController] (~150 LOC).
 *
 * Used automatically when building from open-source repositories without bundling the proprietary
 * `mirror-sash-release.aar`. Enforces `PORT_4` egress control, `http/https` scheme validation,
 * and localhost SSRF protection before handing valid URLs off to the device's default browser.
 */
class SystemBrowserFallbackSashController(
    private val config: SashHostConfig = SashHostConfig(),
) : MirrorSashController {

    private val port4Enabled = AtomicBoolean(config.initialPort4Enabled)
    private var pillState = SashMicroPillState()
    private var customSearchBuilder: ((String) -> String)? = null
    private var secureFlagUpdater: ((Boolean) -> Unit)? = null

    override val backendKind: String = "OPEN_SYSTEM_BROWSER_FALLBACK"

    @Volatile
    override var sessionState: SashSessionState = SashSessionState()
        private set

    override val latestFormSnapshot: SashViewportSnapshot? = null
    override val latestRelaySlots: SashRelaySlots? = null
    override var allowLocalSearchFallback: Boolean = false

    override fun isPort4Enabled(): Boolean = port4Enabled.get()
    override fun setPort4Enabled(enabled: Boolean) {
        port4Enabled.set(enabled)
    }

    override fun setCustomSearchUrlBuilder(builder: ((String) -> String)?) {
        customSearchBuilder = builder
    }

    override fun bindHostWindowSecureFlagUpdater(updater: (blindfoldSecure: Boolean) -> Unit) {
        secureFlagUpdater = updater
        updater(false)
    }

    override fun detectDirectUrlOrIpInput(rawUtterance: String): String? {
        val trimmed = rawUtterance.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return null
        return if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            validateSafeHttpUrl(trimmed, allowLocal = true)
        } else null
    }

    override fun extractEmbeddedHttpUrl(text: String): String? {
        val m = HTTP_URL_RE.find(text)?.value?.trimEnd('.', ',', ';', ')', ']', '，', '。', '！', '？') ?: return null
        return validateSafeHttpUrl(m, allowLocal = true)
    }

    override fun evaluatePublicWebFallback(request: SashFallbackRequest): SashFallbackEligibility {
        if (request.isUserPaused) return SashFallbackEligibility.NotEligible("USER_PAUSED_RESPECTED")
        if (request.overlayStatusName == "UNRELEASED") return SashFallbackEligibility.NotEligible("UNRELEASED_FEATURE")
        extractEmbeddedHttpUrl(request.utterance)?.let { url ->
            return SashFallbackEligibility.Eligible(
                targetUrlOrNull = url,
                cleanSearchQuery = request.utterance.trim(),
                preferSashWindowDirectly = true,
                hasReadSummaryIntent = false,
                isMissingAppFallback = false,
                reasonCode = "EXPLICIT_URL_OPEN_FALLBACK",
            )
        }
        return SashFallbackEligibility.NotEligible("PROPRIETARY_SASH_ENGINE_NOT_BUNDLED")
    }

    override fun openCleanWindow(
        turnId: String,
        rawUrl: String,
        allowExplicitLocalAddress: Boolean,
        incognito: Boolean,
    ): SashOpenOutcome {
        if (!port4Enabled.get()) {
            config.auditSink.record(turnId, SashChannelKind.SYSTEM_BROWSER_WITH_BUBBLE, "", "port_4_closed")
            return SashOpenOutcome.Blocked(
                reasonCode = "PORT_4_CLOSED",
                userMessageZh = "「推窗」网页访问开关当前处于关闭状态，请先在隐私设置中开启。",
            )
        }
        val safeUrl = validateSafeHttpUrl(rawUrl, allowLocal = allowExplicitLocalAddress)
            ?: return SashOpenOutcome.Blocked(
                reasonCode = "FORBIDDEN_OR_UNSAFE_URL",
                userMessageZh = "已拦截非标准或未授权的本地/伪协议链接。",
            )
        config.externalLauncher.launch(SashNavigationVerdictKind.HANDOFF_SYSTEM_BROWSER_WITH_BUBBLE, safeUrl)
        config.auditSink.record(turnId, SashChannelKind.SYSTEM_BROWSER_WITH_BUBBLE, safeUrl, "handed_off_system_browser")
        val notice = "当前为开源基础构建（未内置闭源 Sash 推窗引擎），已交由手机系统默认浏览器安全打开。"
        sessionState = sessionState.copy(visible = false, activeUrl = safeUrl, cleanStorageUrl = safeUrl, statusNoticeZh = notice)
        return SashOpenOutcome.HandedOffSystemBrowser(safeUrl, notice)
    }

    override fun consultOrPushWindow(
        turnId: String,
        targetUrlOrNull: String?,
        searchQuery: String,
        preferWebViewDirectly: Boolean,
        allowExplicitLocalAddress: Boolean,
        hasReadSummaryIntent: Boolean,
        isMissingAppFallback: Boolean,
    ): SashOpenOutcome {
        val builder = customSearchBuilder ?: config.defaultSearchUrlBuilder ?: { q ->
            "https://cn.bing.com/search?q=${URLEncoder.encode(q, StandardCharsets.UTF_8.name())}"
        }
        val url = targetUrlOrNull?.takeIf { it.isNotBlank() } ?: builder(searchQuery)
        return openCleanWindow(turnId, url, allowExplicitLocalAddress)
    }

    override fun tryHandleCompanionVoiceCommand(turnId: String, utterance: String, currentSummaryText: String): String? = null
    override fun askAboutCurrentPageWithOcrFallback(turnId: String, userQuestion: String): SashCompanionPageContext? = null
    override fun awaitDynamicRenderedSummary(timeoutMs: Long): String? = null
    override fun resolveCrossModalRelaySlots(nextTurnUtterance: String): Map<String, String> = emptyMap()

    override fun onFormSnapshotEvaluated(rawEvalJson: String?): SashViewportSnapshot = SashViewportSnapshot(
        observationId = "fallback-empty",
        cleanStorageUrl = "",
        pageTitle = "",
        blindfoldTripped = true,
        blindfoldReason = "FALLBACK_NO_DOM_BRIDGE",
        requireFlagSecure = true,
        items = emptyList(),
    )

    override fun onNavigationRequested(targetUrl: String, hasUserGesture: Boolean, userApprovedExternalJump: Boolean): SashNavigationVerdict {
        val safe = validateSafeHttpUrl(targetUrl, allowLocal = false)
        return if (safe != null) {
            SashNavigationVerdict(SashNavigationVerdictKind.HANDOFF_SYSTEM_BROWSER_WITH_BUBBLE, safe, "SYSTEM_BROWSER_FALLBACK")
        } else {
            SashNavigationVerdict(SashNavigationVerdictKind.BLOCK_FORBIDDEN_SCHEME, targetUrl, "UNSAFE_SCHEME_BLOCKED")
        }
    }

    override fun onSubresourceIntercepted(mainPageUrl: String, requestUrl: String): SashSubresourceVerdict =
        SashSubresourceVerdict.ALLOW

    override fun obtainPlatformWebView(platformContext: Any): Any? = null
    override fun capturePreMaskedViewportPlatformBitmap(): Any? = null
    override fun allowTemporarySiteAdblockBypass(hostOrUrl: String) = Unit
    override fun handoffCurrentToSystemBrowser(): SashOpenOutcome =
        openCleanWindow("handoff", sessionState.activeUrl, allowExplicitLocalAddress = false)

    override fun microPillPosition(): SashMicroPillState = pillState
    override fun dragMicroPillBy(deltaXPx: Int, deltaYPx: Int, viewportWidthPx: Int, viewportHeightPx: Int): SashMicroPillState = pillState
    override fun snapMicroPillToEdge(viewportWidthPx: Int): SashMicroPillState = pillState
    override fun setUrlInputExpanded(expanded: Boolean): SashMicroPillState {
        pillState = pillState.copy(urlInputExpanded = expanded)
        return pillState
    }

    override fun resolveVoiceInputRoute(
        snapshot: SashViewportSnapshot,
        tappedSameFocusedInputSecondTime: Boolean,
        userSwitchedToAskMirrorOverride: Boolean,
    ): SashVoiceRouteDecision = SashVoiceRouteDecision(
        kind = SashVoiceRouteKind.ASK_MIRROR_COMPANION,
        statusHintZh = "系统浏览器模式下可直接向镜提问。",
    )

    override fun goBackOrCollapse(onCollapsed: () -> Unit): Boolean {
        collapseToChatHome()
        onCollapsed()
        return true
    }

    override fun collapseToChatHome() {
        sessionState = sessionState.copy(visible = false)
    }

    override fun evictIdleWebViewIfDue(): Boolean = false
    override fun destroyPooledWebViewNow() {
        sessionState = SashSessionState()
    }

    override fun activeBookmarksCount(): Int = 0
    override fun resetSessionAndPreferencesForTest() {
        sessionState = SashSessionState()
    }

    override fun close() {
        destroyPooledWebViewNow()
    }

    private fun validateSafeHttpUrl(raw: String, allowLocal: Boolean): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isISOControl() || it.isWhitespace() }) return null
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return null
        if (scheme != "http" && scheme != "https") return null
        if (!uri.userInfo.isNullOrBlank()) return null
        val host = uri.host?.lowercase(Locale.ROOT)?.trim('.') ?: return null
        if (host.isBlank()) return null
        val isLocal = host == "localhost" || host == "::1" || host.startsWith("127.") ||
            host.startsWith("10.") || host.startsWith("192.168.") || host.endsWith(".local")
        if (isLocal && !allowLocal) return null
        return trimmed
    }

    companion object {
        private val HTTP_URL_RE = Regex("""https?://[^\s<>"]+""", RegexOption.IGNORE_CASE)
    }
}
