# Contributing to `MirrorPCE/router-api`

Thank you for helping keep the **MirrorPCE** interface contract clean, auditable, and vendor-neutral.

## Scope of Accepted Pull Requests

PRs to this repository are welcome for:
- Interface documentation, KDoc clarifications, and schema validation fixes (`schemas/*.json`)
- Improvements or unit tests for `SystemBrowserFallbackSashController` (and companion `FallbackRouter` / `FallbackStepper` contracts)
- Typo fixes, build hygiene, and safety-tier documentation (`docs/SAFETY_TIERS.md`)

**Out of scope for PRs**:
- Proprietary `Mirror-Sash`, `Mirror-Router`, or `Mirror-Stepper` closed-source engine changes (maintained closed-source by JadeAurum; please open a GitHub Issue for bug reports or contract proposals).
- Any binary artifacts (`.aar`, `.so`, `.mrpack`, `.gguf`, `.mnn`, `.bin`), model weights, API keys, or non-Apache-2.0-compatible dependencies (e.g., GPL/LGPL/AGPL).

## Licensing & Sign-Off (DCO)

1. All contributions to `MirrorPCE/router-api` are licensed under **Apache License 2.0** (inbound = outbound, Apache 2.0 §5).
2. Every commit must include a Developer Certificate of Origin sign-off (`git commit -s`):
   ```text
   Signed-off-by: Your Name <your.email@example.com>
   ```
3. Before opening a PR, verify the project compiles cleanly and check that no real personal data, credentials, or local machine paths appear in diffs or test fixtures.
