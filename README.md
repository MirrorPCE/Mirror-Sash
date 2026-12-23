# Mirror-Sash (推窗) · ChatSurf

> **Open interface contract & safety invariants (`Apache License 2.0`)** for **Mirror-Sash (`推窗`)** and the **ChatSurf (`Conversational Surfing` / `对话式上网`)** mobile paradigm in **Mirror Origin (`镜·始`)**.  
> Official site: **[mirrorpce.com/en](https://mirrorpce.com/en)** · Developer Docs: **[mirrorpce.com/en/developers](https://mirrorpce.com/en/developers)** · Trust & Audit Status: **[mirrorpce.com/en/trust](https://mirrorpce.com/en/trust)**

### At a Glance (15-Second Summary)

- **What this repo is**: Pure Kotlin (JVM 17) interface contract, Draft 2020-12 JSON Schema (`sash_session_v1`), and Apache 2.0 fallback stub (`SystemBrowserFallbackSashController`) defining mechanical safety invariants for on-device Android WebView sessions (`Mirror-Sash` / `ChatSurf`) in **Mirror Origin**.
- **Verify locally in one command** (JDK 17+, Gradle Wrapper 8.13 included, zero proprietary binaries or API keys required):
  ```bash
  ./gradlew test
  ```
- **Current status & honest boundaries (as of 2026-12)**:
  - The **Mirror Origin** Android 12+ host application is still in pre-launch real-device stabilization; **no public APK download is open yet** (join the release notice waitlist at [mirrorpce.com/en/download](https://mirrorpce.com/en/download)).
  - All dual-device benchmark figures published in our docs come from **internal controlled team tests**; **no independent third-party security audit has been completed yet**.
  - This repository holds **only** the Apache 2.0 open contract and fallback stub—not the closed-source core engine binary.
- **English links**: Interactive WebView safety state-machine lab: **[mirrorpce.com/en/labs/webview-safety](https://mirrorpce.com/en/labs/webview-safety)** · Developer docs: **[mirrorpce.com/en/developers](https://mirrorpce.com/en/developers)** · Pre-launch waitlist: **[mirrorpce.com/en/download](https://mirrorpce.com/en/download)**

---

## 1. Why `Mirror-Sash` & `ChatSurf`?

When over two-thirds of everyday lookups end directly in a conversational answer, forcing mobile users through bloated browser shells, tab grids, persistent address bars, and aggressive popup/app-jump traps no longer makes sense. Conversely, cloud-controlled "agentic browsers" that stream full DOM trees and form values to remote servers expose users to hidden-text prompt injection and credential leakage.

**ChatSurf (`Conversational Surfing` / `对话式上网`)** inverts the mobile web relationship:
1. **`Chat Home` (`对话主页`)** is the single clean entry point; static factual reads finish silently in the background without waking a browser renderer.
2. **`Mirror-Sash` (`推窗`)**—named after the 17th-century counter-balanced *sash window* (a clear pane of glass sliding open on demand, without heavy *UI chrome*)—renders the real webpage when visual verification, on-page store promotions, forms, or checkout are needed.
3. **`Bubble Sidecar` (`气泡随行`)** recedes to the screen edge with `FLAG_NOT_FOCUSABLE` so it never steals input focus, while **in-place password blindfolding** severs DOM/OCR reads, halts local logging, and raises Android OS-enforced `FLAG_SECURE` (`0x00002000`) the millisecond a password, OTP, or payment field appears—keeping normal website login cookies alive in-window.

---

## 2. Open Contract vs. Proprietary Engine Boundary

| Layer | Scope | License / Stewardship | Public Availability |
| :--- | :--- | :--- | :--- |
| **Layer 1 · Host Application** | **Mirror Origin（镜·始）** Android host shell, deterministic safety gates, and UI | **`PolyForm Noncommercial 1.0.0`** (user data export format specs: **`CC BY 4.0`**) | Source available, free for personal use; commercial use requires written permission (`contact@mirrorpce.com`). |
| **Layer 2 · Open Sash Contract (This Repo)** | `com.mirror.sash.api` (`MirrorSashController`, `SashSecurityInvariantSpec`), `schemas/sash_session_v1.schema.json`, and `SystemBrowserFallbackSashController` | **`Apache License 2.0`** (`specs/CHATSURF_AND_SASH_SPEC_v1_0.md`: `CC BY-NC 4.0`) | **Open source** — establishes a verifiable industry safety baseline and guarantees 100% standalone compilation without vendor lock-in. |
| **Layer 3 · Mirror-Sash Core Engine** | **`mirror-sash-release.aar`** (dual-channel distillation, smart popup filtering, hidden-CSS sanitizer, and offline visual/slot relay) | **Permanently Closed-Source Proprietary** — owned & maintained by **JadeAurum (玉可金)** | Bundled exclusively inside official **Mirror Origin** builds. **Not distributed as a standalone free binary SDK.** |

> **Note on `CC BY-NC 4.0` vs. `Apache License 2.0`**: `CC BY-NC 4.0` restricts commercial reuse and distribution of the specification prose itself (`specs/`) only. Implementing `com.mirror.sash.api` and `schemas/sash_session_v1.schema.json` in commercial or non-commercial software under **Apache License 2.0** is unrestricted and welcomed.

---

## 3. Repository Contents

- [`src/main/kotlin/com/mirror/sash/api/MirrorSashContract.kt`](./src/main/kotlin/com/mirror/sash/api/MirrorSashContract.kt) — Pure Kotlin JVM 17 interface contract (`MirrorSashController`, `MirrorSashProvider`, `SashSecurityInvariantSpec`, cross-modal `SashRelaySlots`, and `<= 40` read-only viewport descriptors with zero `.value` export).
- [`src/main/kotlin/com/mirror/sash/api/SystemBrowserFallbackSashController.kt`](./src/main/kotlin/com/mirror/sash/api/SystemBrowserFallbackSashController.kt) — Clean Apache 2.0 fallback controller enforcing `PORT_4` egress control and localhost SSRF blocking before handing valid URLs to the device's default browser.
- [`schemas/sash_session_v1.schema.json`](./schemas/sash_session_v1.schema.json) — JSON Schema (Draft 2020-12, `$id`: `https://mirrorpce.com/schemas/sash_session_v1.schema.json`).
- [`specs/CHATSURF_AND_SASH_SPEC_v1_0.md`](./specs/CHATSURF_AND_SASH_SPEC_v1_0.md) & [`specs/CHATSURF_AND_SASH_SPEC_v1_0.zh-CN.md`](./specs/CHATSURF_AND_SASH_SPEC_v1_0.zh-CN.md) — Five mandatory safety & human-sovereignty invariants for Conversational Surfing (`ChatSurf`).
- [`src/test/kotlin/com/mirror/sash/api/SashContractTest.kt`](./src/test/kotlin/com/mirror/sash/api/SashContractTest.kt) — JUnit 5 verification of security invariants, schema `$id`, `PORT_4` fail-closed behavior, and SSRF protection.

---

## 4. 中文简述

本仓库公开 **Mirror-Sash（推窗）** 与 **对话式上网（`ChatSurf` / `Conversational Surfing`）** 的纯接口契约与安全标准（**`Apache License 2.0`**）：
- 锁定五项机械安全不变量：`PORT_4` 独立出境开关与双进程物理隔离、`speaker = "webview_summary"` `<data_fence>` 网页文本零指令权、`<= 40` 项只读控件快照（物理禁读 `.value`）、遇密码/验证码/收银台毫秒级**原地闭眼 + 系统级强制 `FLAG_SECURE` 防截屏**（同时保住站内 `Cookie`），以及约 150 行的开源系统浏览器降级桩 `SystemBrowserFallbackSashController`。
- **`Mirror-Sash` 闭源核心引擎（`mirror-sash-release.aar`）** 与 `Mirror-Router`、`Mirror-Stepper（选步引擎）` 同属 **JadeAurum（玉可金）** 独立持有的永久闭源专有资产，仅内置于官方 **镜·始（Mirror Origin）** 发行版中；企业与 OEM 合作请联系 `contact@mirrorpce.com`。
- 配套端侧路由与选步契约仓：[`MirrorPCE/router-api`](https://github.com/MirrorPCE/router-api) · 架构标准仓：[`MirrorPCE/pce-spec`](https://github.com/MirrorPCE/pce-spec)。
