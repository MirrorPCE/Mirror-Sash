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

import java.io.File

/**
 * Public host-to-engine contract for **Conversational Surfing (`ChatSurf`)** and **Mirror Sash (`推窗`)**.
 *
 * Architectural boundary:
 * - This package (`com.mirror.sash.api`) defines the open Apache-2.0 protocol, security invariants,
 *   cross-modal slot relay DTOs, and the open-source system-browser fallback stub
 *   ([SystemBrowserFallbackSashController]).
 * - Official Mirror Origin releases bind the proprietary `mirror-sash-release.aar` engine at runtime
 *   via [MirrorSashProvider]; pure open-source builds without the proprietary `.aar` compile and run
 *   cleanly against [SystemBrowserFallbackSashController].
 */
object SashSecurityInvariantSpec {
    const val SPEC_VERSION: String = "1.0.0"
    const val SPEAKER_WEBVIEW_SUMMARY: String = "webview_summary"
    const val ANDROID_FLAG_NOT_FOCUSABLE: Int = 0x00000008
    const val ANDROID_FLAG_SECURE: Int = 0x00002000
    const val MAX_VIEWPORT_INTERACTIVE_ITEMS: Int = 40
    const val DEFAULT_IDLE_EVICT_TIMEOUT_MS: Long = 60_000L

    fun bubbleOverlayWindowFlags(urlInputExpanded: Boolean): Int =
        if (urlInputExpanded) 0 else ANDROID_FLAG_NOT_FOCUSABLE

    fun hostActivitySecureFlagMask(blindfoldActive: Boolean): Int =
        if (blindfoldActive) ANDROID_FLAG_SECURE else 0
}

enum class SashChannelKind {
    STATIC_FAST_FILTER,
    SASH_CLEAN_WINDOW,
    IN_TASK_SYSTEM_AUTH,
    SYSTEM_BROWSER_WITH_BUBBLE,
}

enum class SashNavigationVerdictKind {
    ALLOW_IN_SASH,
    BLOCK_FORBIDDEN_SCHEME,
    BLOCK_ROGUE_APP_JUMP,
    LAUNCH_IN_TASK_PAYMENT_ROUNDTRIP,
    OPEN_IN_TASK_SYSTEM_AUTH,
    HANDOFF_SYSTEM_BROWSER_WITH_BUBBLE,
}

data class SashNavigationVerdict(
    val kind: SashNavigationVerdictKind,
    val targetUri: String,
    val reasonCode: String,
    val userNoticeZh: String? = null,
)

enum class SashSubresourceVerdict {
    ALLOW,
    ALLOW_FIRST_PARTY_PROMO_OR_ASSET,
    BLOCK_THIRD_PARTY_AD_OR_TRACKER,
}

enum class SashFirstPartyPromoPolicy {
    KEEP_FOR_USER_JUDGMENT,
    AUTO_DISMISS_WITH_SUMMARY,
}

enum class SashSnapEdge {
    LEFT,
    RIGHT,
}

data class SashMicroPillState(
    val xPx: Int = 24,
    val yPx: Int = 96,
    val snappedEdge: SashSnapEdge = SashSnapEdge.RIGHT,
    val urlInputExpanded: Boolean = false,
)

enum class SashVoiceRouteKind {
    ASK_MIRROR_COMPANION,
    FILL_WEBPAGE_INPUT,
    BLINDFOLD_SYSTEM_KEYBOARD_ONLY,
}

data class SashVoiceRouteDecision(
    val kind: SashVoiceRouteKind,
    val targetDomSelectorToken: String? = null,
    val showSwitchToAskMirrorPill: Boolean = false,
    val showSystemSoftKeyboard: Boolean = false,
    val micMuted: Boolean = false,
    val statusHintZh: String,
)

data class SashRect(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
) {
    fun toBoundsString(): String = "[$left,$top,$right,$bottom]"
}

data class SashInteractiveNode(
    val elementId: String,
    val domSelectorToken: String,
    val tagOrRole: String,
    val inputType: String,
    val label: String,
    val text: String,
    val placeholder: String,
    val checked: Boolean,
    val checkable: Boolean,
    val editable: Boolean,
    val disabled: Boolean,
    val userTouchFocused: Boolean,
    val isPromoCloseCandidate: Boolean,
    val viewportBoundsPx: SashRect,
)

data class SashViewportSnapshot(
    val observationId: String,
    val cleanStorageUrl: String,
    val pageTitle: String,
    val blindfoldTripped: Boolean,
    val blindfoldReason: String? = null,
    val requireFlagSecure: Boolean,
    val items: List<SashInteractiveNode>,
    val sensitiveMaskRects: List<SashRect> = emptyList(),
    val allInputMaskRects: List<SashRect> = emptyList(),
    val antiAdblockWallDetected: Boolean = false,
)

data class SashExtractedParagraph(
    val anchorId: String,
    val text: String,
)

data class SashFastExtractResult(
    val ok: Boolean,
    val finalUrl: String,
    val cleanStorageUrl: String,
    val hostDomain: String,
    val title: String,
    val paragraphs: List<SashExtractedParagraph>,
    val cleanBodyText: String,
    val summarySnippet: String,
    val preservedImageUrls: List<String>,
    val requiresSashWindowUpgrade: Boolean,
    val upgradeReason: String? = null,
    val strippedInjectionCount: Int = 0,
    val speakerTag: String = SashSecurityInvariantSpec.SPEAKER_WEBVIEW_SUMMARY,
    val errorCode: String? = null,
)

/**
 * Cross-modal entity slots extracted from a non-sensitive webpage in `Sash` so follow-up commands
 * like *"导航去这里"*, *"打这个电话"*, or *"把营业时间发给老王"* can relay verified page facts into native operator tasks.
 * Always cleared immediately on blindfold, incognito, or session exit.
 */
data class SashRelaySlots(
    val sourceCleanUrl: String,
    val entityTitle: String = "",
    val address: String? = null,
    val phoneNumber: String? = null,
    val businessHours: String? = null,
    val summarySnippet: String = "",
)

enum class SashDownloadDisposition {
    SAVE_TO_SYSTEM_DOWNLOADS,
    SAVE_TO_MIRROR_MEMORY,
}

data class SashPendingDownload(
    val cleanDownloadUrl: String,
    val suggestedFileName: String,
    val mimeType: String,
    val contentLengthBytes: Long,
)

data class SashCompanionPageContext(
    val cleanUrl: String,
    val pageTitle: String,
    val sanitizedDataFenceText: String,
    val strippedInjectionCount: Int = 0,
    val usedPreMaskedOcr: Boolean = false,
    val speakerTag: String = SashSecurityInvariantSpec.SPEAKER_WEBVIEW_SUMMARY,
)

data class SashSessionState(
    val visible: Boolean = false,
    val activeUrl: String = "",
    val cleanStorageUrl: String = "",
    val hostDomain: String = "",
    val pageTitle: String = "",
    val canGoBackInSash: Boolean = false,
    val blindfoldActive: Boolean = false,
    val blindfoldReason: String? = null,
    val incognitoEnabled: Boolean = false,
    val blockedThirdPartyAdsCount: Int = 0,
    val blockedPopupCount: Int = 0,
    val blockedRogueJumpUri: String? = null,
    val autoDismissedPromoNote: String? = null,
    val antiAdblockWallDetected: Boolean = false,
    val renderedPageSummary: String? = null,
    val pendingDownload: SashPendingDownload? = null,
    val statusNoticeZh: String? = null,
    val webViewAlive: Boolean = false,
    val returnedToHomeAtElapsedMs: Long? = null,
)

sealed class SashOpenOutcome {
    data class FastExtracted(val result: SashFastExtractResult) : SashOpenOutcome()
    data class WindowPushed(
        val state: SashSessionState,
        val immediateSummaryOrNull: String? = null,
        val missingAppFallbackNoteZh: String? = null,
    ) : SashOpenOutcome()
    data class OpenedInTaskSystemAuth(val targetUrl: String, val noticeZh: String) : SashOpenOutcome()
    data class LaunchedPaymentRoundTrip(val paymentUri: String, val noticeZh: String) : SashOpenOutcome()
    data class HandedOffSystemBrowser(val targetUrl: String, val noticeZh: String) : SashOpenOutcome()
    data class Blocked(val reasonCode: String, val userMessageZh: String) : SashOpenOutcome()
}

data class SashFallbackRequest(
    val utterance: String,
    val segmentText: String? = null,
    val overlayStatusName: String? = null,
    val executionDomainName: String? = null,
    val resolvedPkg: String? = null,
    val knownPackages: List<String> = emptyList(),
    val requireUserConfirm: Boolean = false,
    val confirmReason: String? = null,
    val isUserPaused: Boolean = false,
    val a11yReady: Boolean = true,
)

sealed class SashFallbackEligibility {
    data class Eligible(
        val targetUrlOrNull: String?,
        val cleanSearchQuery: String,
        val preferSashWindowDirectly: Boolean,
        val hasReadSummaryIntent: Boolean,
        val isMissingAppFallback: Boolean,
        val reasonCode: String,
    ) : SashFallbackEligibility()

    data class NotEligible(
        val reasonCode: String,
    ) : SashFallbackEligibility()
}

data class SashSanitizedText(
    val cleanText: String,
    val strippedInjectionCount: Int = 0,
    val intact: Boolean = true,
)

fun interface SashTextSanitizer {
    fun sanitize(rawExternalText: String): SashSanitizedText
}

fun interface SashAuditSink {
    fun record(turnId: String, channel: SashChannelKind, cleanStorageUrl: String, outcome: String)
}

fun interface SashExternalIntentLauncher {
    fun launch(kind: SashNavigationVerdictKind, targetUri: String): Boolean
}

fun interface SashOcrRecognizer {
    /** Accepts a pre-masked platform bitmap (e.g. `android.graphics.Bitmap`) and returns offline OCR text. */
    fun recognizePreMaskedBitmap(preMaskedPlatformBitmap: Any): String?
}

fun interface SashHostFilePickerLauncher {
    /** Launches system safe file/photo picker and invokes [onResult] with platform URI strings (or null on cancel). */
    fun launchSafePicker(
        acceptMimeTypes: List<String>,
        allowMultiple: Boolean,
        onResult: (List<String>?) -> Unit,
    ): Boolean
}

data class SashHostConfig(
    val storageDir: File? = null,
    val initialPort4Enabled: Boolean = false,
    val textSanitizer: SashTextSanitizer = SashTextSanitizer { raw -> SashSanitizedText(raw.trim(), 0, true) },
    val auditSink: SashAuditSink = SashAuditSink { _, _, _, _ -> },
    val externalLauncher: SashExternalIntentLauncher = SashExternalIntentLauncher { _, _ -> false },
    val ocrRecognizer: SashOcrRecognizer? = null,
    val filePickerLauncher: SashHostFilePickerLauncher? = null,
    val exifStripper: ((ByteArray) -> ByteArray)? = null,
    val incompatibleEmbedDomains: Set<String> = emptySet(),
    val clockElapsedMs: () -> Long = { System.nanoTime() / 1_000_000L },
    val clockWallUtcMs: () -> Long = { System.currentTimeMillis() },
    val idleDestroyTimeoutMs: Long = SashSecurityInvariantSpec.DEFAULT_IDLE_EVICT_TIMEOUT_MS,
    val defaultSearchUrlBuilder: ((String) -> String)? = null,
)

interface MirrorSashProvider {
    fun create(config: SashHostConfig): MirrorSashController
}

interface MirrorSashController : AutoCloseable {
    val backendKind: String
    val sessionState: SashSessionState
    val latestFormSnapshot: SashViewportSnapshot?
    val latestRelaySlots: SashRelaySlots?
    var allowLocalSearchFallback: Boolean

    fun isPort4Enabled(): Boolean
    fun setPort4Enabled(enabled: Boolean)
    fun setCustomSearchUrlBuilder(builder: ((String) -> String)?)
    fun bindHostWindowSecureFlagUpdater(updater: (blindfoldSecure: Boolean) -> Unit)

    fun detectDirectUrlOrIpInput(rawUtterance: String): String?
    fun extractEmbeddedHttpUrl(text: String): String?
    fun evaluatePublicWebFallback(request: SashFallbackRequest): SashFallbackEligibility

    fun openCleanWindow(
        turnId: String,
        rawUrl: String,
        allowExplicitLocalAddress: Boolean = false,
        incognito: Boolean = sessionState.incognitoEnabled,
    ): SashOpenOutcome

    fun consultOrPushWindow(
        turnId: String,
        targetUrlOrNull: String?,
        searchQuery: String,
        preferWebViewDirectly: Boolean = false,
        allowExplicitLocalAddress: Boolean = false,
        hasReadSummaryIntent: Boolean = false,
        isMissingAppFallback: Boolean = false,
    ): SashOpenOutcome

    fun tryHandleCompanionVoiceCommand(
        turnId: String,
        utterance: String,
        currentSummaryText: String = "",
    ): String?

    fun askAboutCurrentPageWithOcrFallback(
        turnId: String,
        userQuestion: String,
    ): SashCompanionPageContext?

    fun awaitDynamicRenderedSummary(timeoutMs: Long = 1_200L): String?
    fun resolveCrossModalRelaySlots(nextTurnUtterance: String): Map<String, String>

    fun onFormSnapshotEvaluated(rawEvalJson: String?): SashViewportSnapshot
    fun onNavigationRequested(
        targetUrl: String,
        hasUserGesture: Boolean,
        userApprovedExternalJump: Boolean = false,
    ): SashNavigationVerdict
    fun onSubresourceIntercepted(mainPageUrl: String, requestUrl: String): SashSubresourceVerdict

    fun obtainPlatformWebView(platformContext: Any): Any?
    fun capturePreMaskedViewportPlatformBitmap(): Any?

    fun allowTemporarySiteAdblockBypass(hostOrUrl: String)
    fun handoffCurrentToSystemBrowser(): SashOpenOutcome

    fun microPillPosition(): SashMicroPillState
    fun dragMicroPillBy(deltaXPx: Int, deltaYPx: Int, viewportWidthPx: Int, viewportHeightPx: Int): SashMicroPillState
    fun snapMicroPillToEdge(viewportWidthPx: Int): SashMicroPillState
    fun setUrlInputExpanded(expanded: Boolean): SashMicroPillState
    fun resolveVoiceInputRoute(
        snapshot: SashViewportSnapshot,
        tappedSameFocusedInputSecondTime: Boolean = false,
        userSwitchedToAskMirrorOverride: Boolean = false,
    ): SashVoiceRouteDecision

    fun goBackOrCollapse(onCollapsed: () -> Unit = {}): Boolean
    fun collapseToChatHome()
    fun evictIdleWebViewIfDue(): Boolean
    fun destroyPooledWebViewNow()

    fun activeBookmarksCount(): Int
    fun resetSessionAndPreferencesForTest()
}
