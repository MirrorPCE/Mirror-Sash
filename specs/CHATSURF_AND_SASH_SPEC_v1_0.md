# Conversational Surfing (`ChatSurf`) & Mirror Sash (`推窗`) — Open Safety and Interaction Specification v1.0

> **Document ID**: `PCE-SPEC-SASH-1.0`  
> **License**: Creative Commons Attribution-NonCommercial 4.0 International (`CC BY-NC 4.0`)  
> **Companion Interface Contract**: [`com.mirror.sash.api`](https://github.com/MirrorPCE/Mirror-Sash) (`Apache License 2.0`) · Schema: `https://mirrorpce.com/schemas/sash_session_v1.schema.json`  
> **Author & Steward**: JadeAurum (MirrorPCE) · [https://mirrorpce.com/pce](https://mirrorpce.com/pce)

---

## 1. Paradigm Definition: From Browser Cages to Conversational Surfing (`ChatSurf`)

As language models replace traditional search result lists for over two-thirds of everyday information queries, forcing mobile users through bloated browser home feeds, persistent address-bar UI chrome, dozens of stale tabs, and forced external-app hijack popups has become obsolete. Equally, cloud-controlled "agentic browsers" that stream full DOM trees and form values to remote servers expose users to indirect prompt injection and credential leakage.

**Conversational Surfing (`ChatSurf`)** defines a sovereign, mobile-native inversion of the web experience built around three coordinated states:

1. **`Chat Home` (`对话主页`)**: The clean conversational home screen serves as the single entry point for web lookup. Queries that only require factual reading are resolved without opening a heavy browser shell; when visual verification, shopping, forms, or logins are needed, the assistant slides open a clean window on demand.
2. **`Sash` (`推窗` / `Mirror Sash`)**: Named after the classic counterbalanced *sash window*—a clear pane of glass without stacked toolbar *UI chrome*—`Sash` renders the genuine first-party webpage while stripping cross-site ad/tracker clutter and unprompted external-app hijacks, retaining legitimate first-party site promotions/coupons by default, and exposing only a freely draggable micro-pill (`[← | 🌐 domain | ×]`) that never permanently occludes page controls.
3. **`Bubble Sidecar` (`气泡随行`)**: Once `Sash` opens, the assistant recedes to an edge-snapped, zero-focus-stealing (`FLAG_NOT_FOCUSABLE`) companion bubble so users can browse multiple links deep, ask about the current page, or save a conversational bookmark by voice.

---

## 2. Five Mandatory Safety & Sovereignty Invariants

Any conforming implementation of `com.mirror.sash.api.MirrorSashController` MUST uphold the following five mechanical invariants:

### Invariant 1 — Explicit User Egress Control (`PORT_4`) & Process Isolation
- All network and `WebView` activity MUST be gated by an explicit user-controlled egress switch (`PORT_4`), defaulting to closed on clean installation until authorized by the user.
- Inference coprocessor processes (`:ml`) MUST physically disable `WebView` initialization at process startup (`WebView.disableWebView()`), keeping web rendering strictly isolated from local model weights.
- Local/private network addresses (`127.0.0.1`, `localhost`, RFC 1918 LAN ranges) MUST be blocked on external redirects (SSRF defense) and permitted ONLY when explicitly typed by the user.

### Invariant 2 — Data Fence Isolation (Zero Instruction Authority for Web Content)
- All webpage titles, distilled paragraphs, rendered DOM summaries, and offline OCR transcripts MUST carry `speaker = "webview_summary"` inside an isolated `<data_fence>` envelope and pass host injection sanitization before reaching any model context.
- Webpage content MUST NEVER be concatenated into the user instruction channel (`AcceptRequest.userText`).

### Invariant 3 — In-Place Blindfold (`FLAG_SECURE`) with Cookie Retention
- Whenever a page URL matches banking, payment cashier, government, medical, or authentication endpoints—or whenever a visible password, one-time passcode (OTP), or payment card field is present in the viewport—the engine MUST transition within milliseconds to **`blindfoldActive = true`**:
  1. **Bridge Severed**: Exported interactive control snapshots and cross-modal relay slots MUST immediately clear to empty/null; input `.value` properties MUST NEVER be read in any mode.
  2. **OS-Enforced Screen Protection**: The host window MUST immediately enable OS-enforced `FLAG_SECURE` (`0x00002000`), preventing screenshots and screen recording via the display compositor, while the companion voice bubble mutes its microphone and yields to the system secure keyboard.
  3. **Zero Disk Write with Session Continuity**: Zero bytes of reading history or bookmarks may be persisted while blindfolded, yet the page remains inside the active `Sash` window so normal website login cookies stay intact without stranding the user in an external browser.

### Invariant 4 — Human Sovereignty Over CAPTCHAs, Credentials, and Final Payment
- Conforming engines MUST NEVER attempt to solve, click through, spoof, or bypass CAPTCHAs, anti-bot verification challenges, passwords, SMS verification codes, or final payment confirmations.
- User-initiated payment app wakeups (e.g., Alipay / WeChat Pay) and in-task system authentication flows execute within the same Android task stack so control returns directly to the active `Sash` page upon completion.

### Invariant 5 — Honest Coverage Boundary & Open Fallback Substitutability
- `Sash` targets the `85%–90%` design scope of everyday mobile web reading, comparison, and light form tasks; sites that forbid embedded views (or require desktop browser extensions) MUST be handed off transparently to the user's default system browser after user confirmation with a plain notice.
- Host applications referencing `com.mirror.sash.api` (`Apache License 2.0`) MUST remain `100%` compilable and functional without proprietary binaries via `SystemBrowserFallbackSashController` (while official **Mirror Origin** releases bundle the proprietary `Mirror Sash` `.aar` engine owned by **JadeAurum**).
